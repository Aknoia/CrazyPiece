package crazypiece.money;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import crazypiece.CrazyPiece;
import crazypiece.data.WorldConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;

/** I Belly che si tengono in mano: nove tagli e una borsa che contiene una cifra qualunque. Clic destro per depositarli. */
public final class Cash extends Item {
    private static final long[] CUTS = {1, 5, 10, 50, 100, 500, 1_000, 5_000, 10_000};
    private static final long FIRST_NOTE = 1_000;

    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CrazyPiece.ID);
    private static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, CrazyPiece.ID);
    private static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> INSIDE = COMPONENTS.registerComponentType("belly", builder ->
            builder.persistent(Codec.LONG.validate(amount -> amount > 0 ? DataResult.success(amount) : DataResult.error(() -> "An empty pouch")))
                    .networkSynchronized(ByteBufCodecs.VAR_LONG));
    private static final List<DeferredItem<Cash>> PIECES = new ArrayList<>();
    public static final DeferredItem<Cash> POUCH = ITEMS.register("belly_pouch", () -> new Cash(0, new Properties().stacksTo(1)));
    private static ModConfigSpec.DoubleValue deathLoss;

    static {
        for (long cut : CUTS) PIECES.add(ITEMS.register((cut < FIRST_NOTE ? "belly_coin_" : "belly_note_") + cut, () -> new Cash(cut, new Properties())));
    }

    /** Quanto vale un pezzo; 0 per la borsa, che lo porta scritto dentro. */
    private final long value;

    private Cash(long value, Properties properties) {
        super(properties);
        this.value = value;
    }

    public static void register(IEventBus modBus, IEventBus gameBus) {
        ITEMS.register(modBus);
        COMPONENTS.register(modBus);
        modBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) PIECES.forEach(event::accept);
        });
        WorldConfig.section("money", builder -> deathLoss = builder.comment("The part of the balance that falls to the ground when a player dies. 0 turns it off.")
                .defineInRange("deathLoss", 0.1, 0, 1));
        // Ultimo: se un'altra mod annulla ciò che cade, il saldo non si tocca.
        gameBus.addListener(EventPriority.LOWEST, Cash::onDrops);
    }

    /** Le monete e le banconote, dalla più piccola. */
    public static List<ItemStack> pieces() {
        return PIECES.stream().map(DeferredItem::toStack).toList();
    }

    /** Una borsa con questa cifra. */
    public static ItemStack pouch(long amount) {
        ItemStack stack = POUCH.toStack();
        stack.set(INSIDE, amount);
        return stack;
    }

    /** Quanti Belly vale tutta la pila, 0 se non è denaro. */
    public static long worth(ItemStack stack) {
        if (!(stack.getItem() instanceof Cash cash)) return 0;
        return (cash.value > 0 ? cash.value : stack.getOrDefault(INSIDE, 0L)) * stack.getCount();
    }

    /** Un pezzo solo, o la pila intera da accovacciati. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        int count = player.isSecondaryUseActive() ? stack.getCount() : 1;
        long amount = worth(stack.copyWithCount(count));
        // Un saldo già pieno perderebbe la differenza.
        if (amount == 0 || amount > Long.MAX_VALUE - Wallet.of(player)) return InteractionResultHolder.fail(stack);
        if (player instanceof ServerPlayer owner) {
            stack.shrink(count);
            Wallet.earn(owner, amount);
            owner.displayClientMessage(Component.translatable("message.crazypiece.deposit", Belly.text(amount)), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    /**
     * Dal saldo alle mani. Se non c'è posto cade a terra.
     *
     * @param amount in Belly. Per un taglio deve farne un numero intero di pezzi, non più di una pila
     * @return falso se non si può: in quel caso non tocca nulla
     */
    public static boolean withdraw(ServerPlayer player, Item item, long amount) {
        if (!(item instanceof Cash cash) || amount <= 0) return false;
        ItemStack stack;
        if (cash.value == 0) {
            stack = pouch(amount);
        } else {
            long count = amount / cash.value;
            if (amount % cash.value != 0 || count > item.getDefaultMaxStackSize()) return false;
            stack = new ItemStack(item, (int) count);
        }
        if (!Wallet.pay(player, amount)) return false;
        ItemHandlerHelper.giveItemToPlayer(player, stack);
        return true;
    }

    private static void onDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.serverLevel().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) return;
        long lost = (long) (Wallet.of(player) * WorldConfig.read(deathLoss));
        if (lost <= 0 || !Wallet.pay(player, lost)) return;
        var dropped = new ItemEntity(player.level(), player.getX(), player.getY(), player.getZ(), pouch(lost));
        dropped.setDefaultPickUpDelay();
        event.getDrops().add(dropped);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        if (value == 0) lines.add(Belly.text(worth(stack)).withStyle(ChatFormatting.GOLD));
        lines.add(Component.translatable(value == 0 ? "item.crazypiece.belly_pouch.use" : "item.crazypiece.belly_cash.use").withStyle(ChatFormatting.GRAY));
    }
}
