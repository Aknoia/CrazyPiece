package crazypiece.money;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

/**
 * Due giocatori che scambiano oggetti e Belly. Ciò che offrono resta nelle loro tasche: qui c'è solo quali caselle hanno scelto e che
 * cosa c'era dentro. Se una casella o il saldo cambiano, la proposta cambia e i sì già detti cadono. Così chi se ne va non ha nulla
 * da riavere, e nessuno riceve altro da ciò che ha accettato.
 */
public final class Exchange {
    /** Le caselle dell'inventario senza armatura e mano secondaria. */
    static final int SLOTS = 36;
    private static final double REACH = 6;
    private static final int INVITE_TICKS = 30 * 20;

    private static final class Side {
        private final ServerPlayer player;
        /** Che cosa c'era in ogni casella quando l'ha offerta. */
        private final Map<Integer, ItemStack> offered = new TreeMap<>();
        private long belly;
        private boolean agreed;

        private Side(ServerPlayer player) {
            this.player = player;
        }

        /** Toglie ciò che non è più come quando l'ha offerto. */
        private boolean lost() {
            boolean changed = offered.entrySet().removeIf(each -> !ItemStack.matches(player.getInventory().getItem(each.getKey()), each.getValue()));
            if (belly > Wallet.of(player)) {
                belly = 0;
                changed = true;
            }
            return changed;
        }

        private ExchangeView.Half half() {
            return new ExchangeView.Half(List.copyOf(offered.values()), belly, agreed);
        }
    }

    private record Invite(UUID to, int until) {}

    private static final List<Exchange> OPEN = new ArrayList<>();
    private static final Map<UUID, Invite> INVITES = new HashMap<>();

    private final Side first;
    private final Side second;
    private int version;

    private Exchange(ServerPlayer first, ServerPlayer second) {
        this.first = new Side(first);
        this.second = new Side(second);
    }

    static void register(IEventBus gameBus) {
        // Accovacciato e a mani vuote: così non toglie nulla a chi clicca un altro giocatore per un motivo qualunque.
        gameBus.addListener((PlayerInteractEvent.EntityInteract event) -> {
            if (event.getHand() != InteractionHand.MAIN_HAND || !(event.getTarget() instanceof ServerPlayer other) || !(event.getEntity() instanceof ServerPlayer player)
                    || !player.isShiftKeyDown() || !player.getMainHandItem().isEmpty()) return;
            invite(player, other);
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        });
        gameBus.addListener((ServerTickEvent.Post event) -> List.copyOf(OPEN).forEach(Exchange::refresh));
        gameBus.addListener((ServerStoppedEvent event) -> {
            OPEN.clear();
            INVITES.clear();
        });
    }

    /** Il primo invito aspetta; se anche l'altro invita, lo scambio si apre. */
    public static void invite(ServerPlayer player, ServerPlayer other) {
        if (player == other || find(player) != null || !near(player, other)) return;
        if (find(other) != null) {
            player.displayClientMessage(text("busy", other.getName()), true);
            return;
        }
        int now = player.server.getTickCount();
        Invite theirs = INVITES.get(other.getUUID());
        if (theirs == null || !theirs.to.equals(player.getUUID()) || theirs.until < now) {
            INVITES.put(player.getUUID(), new Invite(other.getUUID(), now + INVITE_TICKS));
            player.displayClientMessage(text("asked", other.getName()), true);
            other.displayClientMessage(text("invited", player.getName()), false);
            return;
        }
        INVITES.remove(player.getUUID());
        INVITES.remove(other.getUUID());
        var opened = new Exchange(player, other);
        OPEN.add(opened);
        opened.changed();
    }

    private static Exchange find(ServerPlayer player) {
        return OPEN.stream().filter(each -> each.first.player == player || each.second.player == player).findFirst().orElse(null);
    }

    public static boolean isOpen(ServerPlayer player) {
        return find(player) != null;
    }

    /** Il numero della proposta sul tavolo, 0 se non scambia. */
    public static int version(ServerPlayer player) {
        Exchange exchange = find(player);
        return exchange == null ? 0 : exchange.version;
    }

    public static void act(ServerPlayer player, ExchangeAction action) {
        Exchange exchange = find(player);
        // Prima si guarda com'è adesso: fra una richiesta e l'altra può essere cambiato tutto.
        if (exchange == null || !exchange.refresh()) return;
        Side mine = exchange.first.player == player ? exchange.first : exchange.second;
        switch (action.kind()) {
            case OFFER -> exchange.offer(mine, action.slots(), action.belly());
            case AGREE -> exchange.agree(mine, action.version());
            case LEAVE -> exchange.close("left");
        }
    }

    private void offer(Side mine, List<Integer> slots, long belly) {
        if (belly < 0 || belly > Wallet.of(mine.player) || new HashSet<>(slots).size() < slots.size()) return;
        var inventory = mine.player.getInventory();
        if (slots.stream().anyMatch(slot -> slot < 0 || slot >= SLOTS || inventory.getItem(slot).isEmpty())) return;
        mine.offered.clear();
        slots.forEach(slot -> mine.offered.put(slot, inventory.getItem(slot).copy()));
        mine.belly = belly;
        changed();
    }

    private void agree(Side mine, int seen) {
        if (seen != version) return;
        mine.agreed = true;
        if (first.agreed && second.agreed) trade();
        else show();
    }

    private void trade() {
        if (overflows(first, second) || overflows(second, first)) {
            changed();
            return;
        }
        var fromFirst = take(first);
        var fromSecond = take(second);
        give(second, fromFirst, first.belly);
        give(first, fromSecond, second.belly);
        close("done");
        // Due giocatori sono due file: scritti insieme e subito, un crash non ne trova uno vecchio e uno nuovo.
        first.player.server.getPlayerList().saveAll();
    }

    private static boolean overflows(Side receiver, Side giver) {
        return giver.belly > Long.MAX_VALUE - (Wallet.of(receiver.player) - receiver.belly);
    }

    private static List<ItemStack> take(Side side) {
        var taken = side.offered.keySet().stream().map(slot -> side.player.getInventory().removeItemNoUpdate(slot)).toList();
        Wallet.pay(side.player, side.belly);
        return taken;
    }

    private static void give(Side side, List<ItemStack> stacks, long belly) {
        stacks.forEach(stack -> ItemHandlerHelper.giveItemToPlayer(side.player, stack));
        Wallet.earn(side.player, belly);
    }

    /** @return falso se non può più continuare, e allora è già chiuso */
    private boolean refresh() {
        if (!near(first.player, second.player)) {
            close("ended");
            return false;
        }
        // Tutti e due, sempre: non basta sapere che uno è cambiato.
        if (first.lost() | second.lost()) changed();
        return true;
    }

    private static boolean near(ServerPlayer one, ServerPlayer other) {
        return one.isAlive() && other.isAlive() && !one.isRemoved() && !other.isRemoved() && !one.hasDisconnected() && !other.hasDisconnected()
                && one.level() == other.level() && one.distanceTo(other) <= REACH;
    }

    /** Una proposta diversa vuole due sì nuovi. */
    private void changed() {
        version++;
        first.agreed = false;
        second.agreed = false;
        show();
    }

    private void show() {
        show(first, second);
        show(second, first);
    }

    private void show(Side to, Side other) {
        PacketDistributor.sendToPlayer(to.player, new ExchangeView(true, other.player.getId(), version, List.copyOf(to.offered.keySet()), to.half(), other.half()));
    }

    private void close(String how) {
        OPEN.remove(this);
        for (Side side : List.of(first, second)) {
            if (side.player.hasDisconnected()) continue;
            PacketDistributor.sendToPlayer(side.player, ExchangeView.closed());
            side.player.displayClientMessage(text(how), true);
        }
    }

    private static Component text(String name, Object... arguments) {
        return Component.translatable("message.crazypiece.exchange." + name, arguments);
    }
}
