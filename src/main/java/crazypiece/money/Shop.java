package crazypiece.money;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import crazypiece.bounty.Newspaper;
import crazypiece.people.Good;
import crazypiece.people.Job;
import crazypiece.faction.PublicFace;
import crazypiece.people.People;
import crazypiece.people.Resident;
import crazypiece.people.Talk;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Che cosa vendono e comprano i personaggi: {@code data/<namespace>/shop/<nome>.json}. Paga e consegna nello stesso passo. */
public final class Shop {
    private static final Logger LOGGER = LogUtils.getLogger();
    /** Tanto non basta a far traboccare il conto di una pila. */
    private static final long HIGHEST_PRICE = 1_000_000_000_000L;
    static final int MOST = 64;
    /** Da questa taglia il mercante chiede un quarto in più. */
    private static final long DEAR_FROM = 50_000_000;

    /** @param price a quanto la vende il personaggio, 0 se non la vende  @param sellPrice a quanto la compra, 0 se non la compra */
    record Entry(Holder<Item> item, long price, long sellPrice) {
        private static final Codec<Long> PRICE = Codec.LONG.validate(price -> price >= 1 && price <= HIGHEST_PRICE
                ? DataResult.success(price) : DataResult.error(() -> "Not a price: " + price));
        private static final MapCodec<Entry> MAP_CODEC = RecordCodecBuilder.mapCodec(entry -> entry.group(
                ItemStack.ITEM_NON_AIR_CODEC.fieldOf("item").forGetter(Entry::item),
                PRICE.optionalFieldOf("price", 0L).forGetter(Entry::price),
                PRICE.optionalFieldOf("sell_price", 0L).forGetter(Entry::sellPrice)).apply(entry, Entry::new));
        private static final Codec<Entry> CODEC = MAP_CODEC.codec().validate(entry -> entry.price > 0 || entry.sellPrice > 0
                ? DataResult.success(entry) : DataResult.error(() -> "Neither sold nor bought"));

        private Good shownTo(ServerPlayer player) {
            return new Good(Newspaper.print(player.server, new ItemStack(item)), price, sellPrice, MOST, Optional.empty());
        }
    }

    /** Un acquisto riuscito. */
    public interface Buyer {
        void bought(ServerPlayer player, Resident from, Item item, int count);
    }

    private static final List<Buyer> BUYERS = new ArrayList<>();
    private static volatile Map<Job, List<Entry>> shops = Map.of();

    private Shop() {}

    static void register(IEventBus gameBus) {
        gameBus.addListener((AddReloadListenerEvent event) -> event.addListener(new Loader()));
        for (Job job : Job.values()) {
            People.addTalk(job, new Talk() {
                @Override
                public List<Good> goods(ServerPlayer player, Resident resident) {
                    var goods = new ArrayList<Good>();
                    if (job.shown() == Job.MERCHANT) goods.addAll(FruitOfTheDay.goods(player.server));
                    shops.getOrDefault(job.shown(), List.of()).forEach(entry -> goods.add(entry.shownTo(player)));
                    return isDearFor(player, job) ? goods.stream().map(good -> good.withPrice(good.price() + good.price() / 4)).toList() : goods;
                }

                @Override
                public Optional<Component> greeting(ServerPlayer player, Resident resident) {
                    return isDearFor(player, job) ? Optional.of(Component.translatable("message.crazypiece.wanted_price")) : Optional.empty();
                }
            });
        }
    }

    /** Chi rischia a servire un ricercato grosso si fa pagare. Il contatto dei rivoluzionari no: sembra un mercante, ma sta con lui. */
    private static boolean isDearFor(ServerPlayer player, Job job) {
        return job == Job.MERCHANT && PublicFace.of(player).bounty() >= DEAR_FROM;
    }

    public static void addBuyer(Buyer buyer) {
        BUYERS.add(buyer);
    }

    private static Optional<Good> find(ServerPlayer player, Resident resident, Item item) {
        return People.goods(player, resident).stream().filter(good -> good.item().is(item) && good.locked().isEmpty()).findFirst();
    }

    /** @return falso se non si può: in quel caso non tocca nulla */
    public static boolean buy(ServerPlayer player, Resident resident, Item item, int count) {
        var good = find(player, resident, item).filter(each -> each.price() > 0 && count >= 1 && count <= each.most());
        if (good.isEmpty() || !Wallet.pay(player, good.get().price() * count)) return false;
        FruitOfTheDay.bought(player.server, item);
        for (int left = count; left > 0; left -= item.getDefaultMaxStackSize()) {
            ItemHandlerHelper.giveItemToPlayer(player, good.get().item().copyWithCount(Math.min(left, item.getDefaultMaxStackSize())));
        }
        BUYERS.forEach(buyer -> buyer.bought(player, resident, item, count));
        return true;
    }

    /** Compra solo oggetti come nuovi: uno rovinato o incantato non è la merce del listino. */
    static boolean sell(ServerPlayer player, Resident resident, Item item, int count) {
        var good = find(player, resident, item).filter(each -> each.sellPrice() > 0 && count >= 1 && count <= MOST);
        if (good.isEmpty()) return false;
        var matching = player.getInventory().items.stream().filter(stack -> ItemStack.isSameItemSameComponents(stack, good.get().item())).toList();
        if (matching.stream().mapToInt(ItemStack::getCount).sum() < count) return false;
        int left = count;
        for (ItemStack stack : matching) {
            int taken = Math.min(left, stack.getCount());
            stack.shrink(taken);
            left -= taken;
        }
        Wallet.earn(player, good.get().sellPrice() * count);
        return true;
    }

    /** Che cosa resterebbe di questi file, per ogni lavoro. */
    public static String describe(Map<ResourceLocation, JsonElement> files) {
        var kept = new TreeMap<Job, List<String>>();
        read(files).forEach((job, entries) -> kept.put(job, entries.stream().map(entry -> entry.item.getRegisteredName()).toList()));
        return kept.toString();
    }

    private static final class Loader extends SimpleJsonResourceReloadListener {
        private Loader() {
            super(new Gson(), "shop");
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager resources, ProfilerFiller profiler) {
            shops = read(files);
        }
    }

    /** Una voce sbagliata si scarta da sola, e il log dice quale. */
    private static Map<Job, List<Entry>> read(Map<ResourceLocation, JsonElement> files) {
        record Source(ResourceLocation file, Job job, int index, Entry entry) {}
        var all = new ArrayList<Source>();
        files.forEach((file, json) -> {
            var object = json.getAsJsonObject();
            var job = Job.CODEC.parse(JsonOps.INSTANCE, object.get("job")).resultOrPartial(problem -> LOGGER.error("Shop {}: {}", file, problem));
            var goods = object.getAsJsonArray("goods");
            if (job.isEmpty() || goods == null) return;
            for (int i = 0; i < goods.size(); i++) {
                int index = i;
                Entry.CODEC.parse(JsonOps.INSTANCE, goods.get(i)).resultOrPartial(problem -> LOGGER.error("Shop {}, entry {}: {}", file, index, problem))
                        .ifPresent(entry -> all.add(new Source(file, job.get(), index, entry)));
            }
        });
        // Chi compra a più di quanto un altro vende regala soldi, anche se sono due personaggi diversi.
        var cheapest = new HashMap<Item, Long>();
        for (Source each : all) {
            if (each.entry.price > 0) cheapest.merge(each.entry.item.value(), each.entry.price, Math::min);
        }
        var shops = new EnumMap<Job, List<Entry>>(Job.class);
        for (Source each : all) {
            Long price = cheapest.get(each.entry.item.value());
            if (price != null && each.entry.sellPrice > price) {
                LOGGER.error("Shop {}, entry {}: {} is bought for {} but sold for {}, discarded", each.file, each.index,
                        each.entry.item.getRegisteredName(), each.entry.sellPrice, price);
                continue;
            }
            shops.computeIfAbsent(each.job, job -> new ArrayList<>()).add(each.entry);
        }
        return shops;
    }
}
