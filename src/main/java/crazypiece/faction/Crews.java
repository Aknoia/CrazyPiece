package crazypiece.faction;

import com.mojang.serialization.Codec;
import crazypiece.data.WorldData;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** Le ciurme del mondo, solo di pirati. Ognuno sta al massimo in una. */
public final class Crews {
    public static final int NAME_LENGTH = 24, ROLE_LENGTH = 20;
    /** Per invitare bisogna essere vicini. */
    public static final double INVITE_RANGE = 16;

    private static final WorldData<List<Crew>> DATA = WorldData.define("crews", List::of, Crew.CODEC.listOf());
    /** Chi è invitato e in quale ciurma. Vale finché resta nel mondo: non si salva. */
    private static final Map<UUID, UUID> INVITED = new HashMap<>();

    private Crews() {}

    static void register(IEventBus gameBus) {
        CrewView.load();
        // Tutti i danni, anche quelli delle mosse, passano di qui. Prima degli altri, così un corpo di fuoco non reagisce a un colpo che non c'è.
        gameBus.addListener(EventPriority.HIGHEST, (LivingIncomingDamageEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer victim && event.getSource().getEntity() instanceof ServerPlayer attacker && attacker != victim
                    && areAtPeace(attacker, victim)) event.setCanceled(true);
        });
        gameBus.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) CrewView.refresh(player);
        });
        gameBus.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> INVITED.remove(event.getEntity().getUUID()));
        gameBus.addListener((ServerStoppedEvent event) -> INVITED.clear());
    }

    public static @Nullable Crew of(MinecraftServer server, UUID who) {
        return find(server, crew -> crew.has(who));
    }

    private static @Nullable Crew find(MinecraftServer server, Predicate<Crew> which) {
        return DATA.get(server).stream().filter(which).findFirst().orElse(null);
    }

    public static boolean areMates(Player one, Player other) {
        if (one.getServer() == null) return false;
        Crew crew = of(one.getServer(), one.getUUID());
        return crew != null && crew.has(other.getUUID());
    }

    private static boolean areAtPeace(ServerPlayer one, ServerPlayer other) {
        Crew crew = of(one.server, one.getUUID());
        // Una sfida per un posto si combatte anche fra compagni, altrimenti non finirebbe mai.
        return crew != null && crew.has(other.getUUID()) && !crew.friendly() && !Challenge.areFighting(one, other);
    }

    static @Nullable Crew inviting(ServerPlayer player) {
        UUID id = INVITED.get(player.getUUID());
        return id == null ? null : find(player.server, crew -> crew.id().equals(id));
    }

    // ---- che cosa si può fare

    /** Fonda una ciurma con lo stendardo che ha con sé. */
    static void found(ServerPlayer player, String wanted) {
        filter(player, wanted, NAME_LENGTH, name -> {
            if (name.isEmpty() || !isFree(player)) return;
            if (find(player.server, crew -> crew.name().equalsIgnoreCase(name)) != null) {
                tell(player, "name_taken", name);
                return;
            }
            var banner = player.getInventory().items.stream().filter(stack -> stack.getItem() instanceof BannerItem).findFirst();
            if (banner.isEmpty() && !(player.getOffhandItem().getItem() instanceof BannerItem)) {
                tell(player, "needs_flag");
                return;
            }
            ItemStack flag = banner.orElseGet(player::getOffhandItem).copyWithCount(1);
            put(player.server, new Crew(UUID.randomUUID(), name, flag, false, List.of(member(player))));
            INVITED.remove(player.getUUID());
            tell(player, "founded", name);
        });
    }

    private static boolean isFree(ServerPlayer player) {
        return Membership.of(player).isIn(Faction.PIRATES) && of(player.server, player.getUUID()) == null;
    }

    private static Crew.Member member(ServerPlayer player) {
        return new Crew.Member(player.getUUID(), player.getGameProfile().getName(), "");
    }

    static void invite(ServerPlayer captain, UUID guestId) {
        Crew crew = of(captain.server, captain.getUUID());
        if (crew == null || !crew.isCaptain(captain.getUUID()) || !(captain.serverLevel().getPlayerByUUID(guestId) instanceof ServerPlayer guest)
                || guest.distanceToSqr(captain) > INVITE_RANGE * INVITE_RANGE) return;
        if (crew.isFull() || !isFree(guest)) {
            tell(captain, crew.isFull() ? "full" : "not_free", guest.getName());
            return;
        }
        INVITED.put(guestId, crew.id());
        CrewView.refresh(guest);
        tell(guest, "invited", captain.getName(), crew.name());
        tell(captain, "invite_sent", guest.getName());
    }

    public static void answer(ServerPlayer player, boolean accepted) {
        Crew crew = inviting(player);
        INVITED.remove(player.getUUID());
        if (accepted && crew != null && isFree(player)) {
            if (crew.isFull()) tell(player, "full");
            else {
                put(player.server, crew.with(member(player)));
                tellAll(player.server, crew.id(), "joined", player.getName());
            }
        }
        CrewView.refresh(player);
    }

    public static void leave(ServerPlayer player) {
        INVITED.remove(player.getUUID());
        Crew crew = of(player.server, player.getUUID());
        if (crew != null) remove(player.server, crew, player.getUUID());
        CrewView.refresh(player);
    }

    static void expel(ServerPlayer captain, UUID who) {
        Crew crew = ledBy(captain);
        if (crew != null && !captain.getUUID().equals(who)) remove(captain.server, crew, who);
    }

    private static void remove(MinecraftServer server, Crew crew, UUID who) {
        var leaving = crew.members().stream().filter(member -> member.who().equals(who)).findFirst();
        if (leaving.isEmpty()) return;
        boolean wasCaptain = crew.isCaptain(who);
        Crew left = crew.without(member -> member.who().equals(who));
        put(server, left);
        ServerPlayer gone = server.getPlayerList().getPlayer(who);
        if (gone != null) tell(gone, "left", crew.name());
        tellAll(server, crew.id(), "gone", leaving.get().name());
        if (wasCaptain && !left.members().isEmpty()) tellAll(server, crew.id(), "captain", left.captain().name());
    }

    /** Un ruolo a testo libero, scritto dal capitano. */
    static void name(ServerPlayer captain, UUID who, String wanted) {
        filter(captain, wanted, ROLE_LENGTH, role -> {
            Crew crew = ledBy(captain);
            if (crew != null) put(captain.server, crew.change(member -> member.who().equals(who) ? new Crew.Member(who, member.name(), role) : member));
        });
    }

    static void allowFriendlyFire(ServerPlayer captain, boolean allowed) {
        Crew crew = ledBy(captain);
        if (crew == null || crew.friendly() == allowed) return;
        put(captain.server, crew.withFriendlyFire(allowed));
        tellAll(captain.server, crew.id(), allowed ? "may_fight" : "may_not_fight");
    }

    private static @Nullable Crew ledBy(ServerPlayer captain) {
        Crew crew = of(captain.server, captain.getUUID());
        return crew != null && crew.isCaptain(captain.getUUID()) ? crew : null;
    }

    private static void filter(ServerPlayer player, String text, int length, Consumer<String> use) {
        String clean = StringUtil.filterText(text).strip();
        if (clean.length() > length) return;
        player.getTextFilter().processStreamMessage(clean).thenAcceptAsync(filtered -> {
            if (filtered.isFiltered()) tell(player, "refused");
            else use.accept(clean);
        }, player.server);
    }

    /** L'unico punto che le cambia. Una ciurma vuota sparisce. */
    private static void put(MinecraftServer server, Crew changed) {
        var crews = new ArrayList<>(DATA.get(server));
        crews.removeIf(crew -> crew.id().equals(changed.id()));
        if (!changed.members().isEmpty()) crews.add(changed);
        DATA.set(server, List.copyOf(crews));
        server.getPlayerList().getPlayers().forEach(CrewView::refresh);
    }

    private static void tellAll(MinecraftServer server, UUID id, String name, Object... arguments) {
        Optional.ofNullable(find(server, crew -> crew.id().equals(id))).ifPresent(crew -> crew.members().forEach(member -> {
            ServerPlayer player = server.getPlayerList().getPlayer(member.who());
            if (player != null) tell(player, name, arguments);
        }));
    }

    private static void tell(ServerPlayer player, String name, Object... arguments) {
        player.displayClientMessage(Component.translatable("message.crazypiece.crew." + name, arguments), false);
    }
}
