package crazypiece.fruit.numa;

import net.neoforged.neoforge.attachment.AttachmentType;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import crazypiece.CrazyPiece;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import crazypiece.fruit.DevilFruit;
import net.minecraft.world.flag.FeatureFlags;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.minecraft.core.registries.Registries;
import crazypiece.data.SavedData;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.network.codec.StreamCodec;

import java.util.List;

/** Il deposito dentro il corpo di Caribou, capitolo 1021. Si salva con il giocatore e resta dopo la morte. Chi perde il frutto riprende tutto. */
public final class Store {
    private static final int ROWS = 3, SLOTS = ROWS * 9;
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, CrazyPiece.ID);
    public static final DeferredHolder<MenuType<?>, MenuType<ChestMenu>> MENU = MENUS.register("numa_store",
            () -> new MenuType<>((id, inventory) -> menu(id, inventory, new SimpleContainer(SLOTS)), FeatureFlags.DEFAULT_FLAGS));
    /** Sul client non serve: il menu manda già gli oggetti a chi lo apre. */
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<ItemContainerContents>> INSIDE = SavedData.register("numa_store",
            () -> ItemContainerContents.EMPTY, ItemContainerContents.CODEC, StreamCodec.of((buffer, inside) -> {}, buffer -> ItemContainerContents.EMPTY));

    private Store() {}

    public static void register(IEventBus modBus) {
        MENUS.register(modBus);
    }

    static void registerEvents(IEventBus gameBus) {
        gameBus.addListener((PlayerTickEvent.Post event) -> {
            Player player = event.getEntity();
            if (!player.level().isClientSide && player.isAlive() && DevilFruit.of(player) != DevilFruit.NUMA && player.hasData(INSIDE)) giveBack(player);
        });
    }

    private static ChestMenu menu(int id, Inventory inventory, Container inside) {
        return new ChestMenu(MENU.get(), id, inventory, inside, ROWS);
    }

    private static NonNullList<ItemStack> read(Player player) {
        var items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        player.getExistingData(INSIDE).ifPresent(inside -> inside.copyInto(items));
        return items;
    }

    private static void write(Player player, List<ItemStack> items) {
        // I contenuti si copiano: nessuno tiene in mano lo stesso oggetto che è salvato.
        player.setData(INSIDE, ItemContainerContents.fromItems(items));
    }

    static void open(Player player) {
        var inside = new SimpleContainer(read(player).toArray(ItemStack[]::new));
        // Ogni cambiamento si salva subito: se il gioco si ferma con il menu aperto non si perde e non si duplica niente.
        inside.addListener(changed -> {
            if (DevilFruit.of(player) == DevilFruit.NUMA) write(player, inside.getItems());
        });
        player.openMenu(new SimpleMenuProvider((id, inventory, who) -> menu(id, inventory, inside), Component.translatable("gui.crazypiece.numa_store")));
    }

    /** Toglie una munizione. @return falso se non ce ne sono */
    static boolean takeRound(Player player) {
        if (player.getAbilities().instabuild) return true;
        if (player.containerMenu instanceof ChestMenu menu && menu.getType() == MENU.get()) return false;
        var items = read(player);
        for (ItemStack stack : items) {
            if (!isRound(stack)) continue;
            stack.shrink(1);
            write(player, items);
            return true;
        }
        return false;
    }

    private static boolean isRound(ItemStack stack) {
        return stack.is(ItemTags.ARROWS) || stack.is(Items.IRON_NUGGET);
    }

    private static void giveBack(Player player) {
        if (player.containerMenu instanceof ChestMenu menu && menu.getType() == MENU.get()) player.closeContainer();
        var items = read(player);
        player.removeData(INSIDE);
        for (ItemStack stack : items) if (!stack.isEmpty()) player.getInventory().placeItemBackInInventory(stack);
    }
}
