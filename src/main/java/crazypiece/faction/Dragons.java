package crazypiece.faction;

import crazypiece.data.GameDay;
import crazypiece.data.WorldConfig;
import crazypiece.money.Belly;
import crazypiece.money.Wallet;
import crazypiece.people.Fighter;
import crazypiece.people.Fighter.Kind;
import crazypiece.people.Patrols;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** I privilegi di un Drago Celeste, mai di forza: rendita, scorta e la Marina che accorre per lui. */
final class Dragons {
    private static final int ESCORT = 2;
    private static final int ESCORT_WAIT = 6000;
    private static final int ANSWER_WAIT = 1200;
    // Nel manga arriva un ammiraglio (capitolo 502): qui è un ufficiale, finché la fase 10 non porta gli ammiragli.
    private static final List<Kind> ANSWER = List.of(Kind.MARINE_OFFICER, Kind.MARINE_SOLDIER, Kind.MARINE_SOLDIER, Kind.MARINE_SOLDIER);

    private static ModConfigSpec.LongValue income;
    /** Quando si è chiamata la scorta e quando la Marina ha già risposto a qualcuno: tempi brevi, non si salvano. */
    private static final Map<UUID, Long> CALLED = new HashMap<>(), ANSWERED = new HashMap<>();

    private Dragons() {}

    static void register(IEventBus gameBus) {
        WorldConfig.section("dragons", builder -> income = builder.comment("Belly a Celestial Dragon can collect each game day.")
                .defineInRange("dailyIncome", 1_000_000L, 0, 1_000_000_000_000L));
        gameBus.addListener((LivingDamageEvent.Post event) -> {
            if (event.getEntity() instanceof ServerPlayer victim && Membership.of(victim).isIn(Faction.CELESTIAL_DRAGONS)
                    && event.getSource().getEntity() instanceof ServerPlayer attacker && attacker != victim) answer(attacker);
        });
        gameBus.addListener((ServerStoppedEvent event) -> {
            CALLED.clear();
            ANSWERED.clear();
        });
    }

    private static void answer(ServerPlayer attacker) {
        if (!hasWaited(ANSWERED, attacker, ANSWER_WAIT)) return;
        if (Patrols.hunt(attacker.serverLevel(), attacker, ANSWER) > 0) tell(attacker, "coming");
    }

    private static boolean hasWaited(Map<UUID, Long> last, ServerPlayer player, int wait) {
        long now = player.serverLevel().getGameTime();
        Long before = last.get(player.getUUID());
        if (before != null && now - before < wait) return false;
        last.put(player.getUUID(), now);
        return true;
    }

    /** I giorni persi non si sommano. */
    static void collect(ServerPlayer player) {
        Membership member = Membership.of(player);
        long day = GameDay.of(player.server);
        if (!member.isIn(Faction.CELESTIAL_DRAGONS) || member.paidOn() == day) return;
        Membership.update(player, it -> it.paidOn(day));
        Wallet.earn(player, WorldConfig.read(income));
    }

    /** Versa un tributo alla Terra Santa: è ciò che fa salire di rango. */
    static void pay(ServerPlayer player, long amount) {
        if (!Membership.of(player).isIn(Faction.CELESTIAL_DRAGONS) || amount <= 0 || !Wallet.pay(player, amount)) return;
        Factions.addMerit(player, amount);
        player.displayClientMessage(Component.translatable("message.crazypiece.dragon.tribute", Belly.text(amount)), false);
    }

    /** Fa arrivare i marine che mancano. */
    static void callEscort(ServerPlayer player) {
        if (!Membership.of(player).isIn(Faction.CELESTIAL_DRAGONS) || player.serverLevel().getDifficulty() == Difficulty.PEACEFUL) return;
        long here = escort(player);
        if (here >= ESCORT) return;
        if (!hasWaited(CALLED, player, ESCORT_WAIT)) {
            tell(player, "escort_wait");
            return;
        }
        for (long i = here; i < ESCORT; i++) {
            Fighter guard = Patrols.place(player.serverLevel(), Kind.MARINE_SOLDIER, player.position().add(player.getLookAngle().multiply(-1.5, 0, -1.5)));
            guard.guard(player);
        }
        tell(player, "escort");
    }

    private static long escort(ServerPlayer player) {
        return player.serverLevel().getEntitiesOfClass(Fighter.class, player.getBoundingBox().inflate(48), LivingEntity::isAlive).stream().filter(each -> each.guards(player)).count();
    }

    private static void tell(ServerPlayer player, String name) {
        player.displayClientMessage(Component.translatable("message.crazypiece.dragon." + name), false);
    }
}
