package crazypiece.bounty;

import crazypiece.CrazyPiece;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.Consumer;

/** Il giornale: porta le notizie del giorno in cui è stato comprato, e quelle vecchie restano vecchie. */
public final class Newspaper extends Item {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CrazyPiece.ID);
    private static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, CrazyPiece.ID);
    private static final DeferredHolder<DataComponentType<?>, DataComponentType<List<News>>> NEWS = COMPONENTS.registerComponentType("news",
            type -> type.persistent(News.CODEC.listOf()).networkSynchronized(ByteBufCodecs.fromCodec(News.CODEC.listOf())));
    public static final DeferredItem<Newspaper> ITEM = ITEMS.register("newspaper", () -> new Newspaper(new Properties()));
    private static Consumer<List<News>> reader = news -> {};

    private Newspaper(Properties properties) {
        super(properties);
    }

    public static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        COMPONENTS.register(modBus);
        modBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) event.accept(ITEM.get());
        });
    }

    /** La parte che si vede sta nel client, che qui non si può nominare. */
    public static void setReader(Consumer<List<News>> shown) {
        reader = shown;
    }

    /** Stampa le notizie di adesso, se quello è un giornale. */
    public static ItemStack print(MinecraftServer server, ItemStack stack) {
        if (stack.is(ITEM.get())) stack.set(NEWS, News.latest(server));
        return stack;
    }

    public static List<News> news(ItemStack stack) {
        return stack.getOrDefault(NEWS, List.of());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) reader.accept(news(stack));
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
