package crazypiece.dev;

import crazypiece.faction.Challenge;
import crazypiece.faction.FactionRequest;
import crazypiece.faction.Factions;
import crazypiece.faction.Membership;
import crazypiece.faction.PublicFace;
import crazypiece.faction.Rank;
import crazypiece.faction.SeatView;
import crazypiece.faction.Seats;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.GameRules;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

/** Prove dei ranghi a posti limitati, con {@code gradlew runCheckSeats}. Le date si passano da fuori, così nessuno aspetta due settimane. */
final class SeatChecks extends Checks {
    private static final long DAY = TimeUnit.DAYS.toMillis(1);

    private FakePlayer rival;
    private FakePlayer third;
    private long now;

    @Override
    void planFirstRun() {
        then(1, () -> {
            prepare("wallet", "membership", "public_face", "own_bounty", "experience");
            level.getGameRules().getRule(GameRules.RULE_KEEPINVENTORY).set(true, level.getServer());
            Seats.release(level.getServer(), seat -> true);
            command("taglia Dev1 0");
            command("livello Dev1 50");
            now = System.currentTimeMillis();
            rival = rival("Rival", 3);
            third = rival("Third", -3);
            present(rival, true);
            present(third, true);
        });
        planRace();
        planTrial();
        planChallenges();
        planRefusals();
        planAbsence();
        then(2, () -> {
            present(rival, false);
            present(third, false);
            leave(rival);
            leave(third);
            Factions.setRank(player, Rank.FLEET_ADMIRAL);
        });
        then(5, this::finish);
    }

    private void planRace() {
        then(2, () -> {
            Factions.setRank(rival, Rank.VICE_ADMIRAL);
            Factions.setRank(third, Rank.VICE_ADMIRAL);
            boolean first = Seats.take(rival, Rank.FLEET_ADMIRAL, now);
            boolean second = Seats.take(third, Rank.FLEET_ADMIRAL, now);
            check("two ask for the last seat in the same tick: one gets it", first && !second && holder(Rank.FLEET_ADMIRAL).equals("Rival") && rank(third) == Rank.VICE_ADMIRAL);
            check("the seat is not written as a step of the ladder", Membership.of(rival).rank().orElseThrow() == Rank.VICE_ADMIRAL && rank(rival) == Rank.FLEET_ADMIRAL);
            check("everybody sees the new rank", face(rival) == Rank.FLEET_ADMIRAL);
            Seats.take(rival, Rank.ADMIRAL, now);
            check("whoever changes seat leaves the other", holder(Rank.FLEET_ADMIRAL).isEmpty() && holder(Rank.ADMIRAL).equals("Rival"));
            Factions.setRank(rival, Rank.CAPTAIN);
            check("a lost seat is gone from the public face too", face(rival) == Rank.CAPTAIN && holder(Rank.ADMIRAL).isEmpty());
        });
    }

    private void planTrial() {
        then(2, () -> {
            Factions.setRank(player, Rank.VICE_ADMIRAL);
            command("merito Dev1 6000");
            ask(new FactionRequest(FactionRequest.Kind.TRIAL));
        });
        then(5, () -> spawn(EntityType.WARDEN, 3).hurt(level.damageSources().playerAttack(player), 100_000));
        then(3, () -> {
            check("the trial gives the free seat: " + rank(player), rank(player) == Rank.ADMIRAL && holder(Rank.ADMIRAL).equals("Dev1") && face(player) == Rank.ADMIRAL);
            onClient(() -> {
                var view = SeatView.of(Minecraft.getInstance().player);
                check("and the client knows", view.held().equals(Optional.of(Rank.ADMIRAL)) && view.holders(Rank.ADMIRAL).size() == 1);
            });
            // Il posto di sopra è occupato.
            Factions.setRank(rival, Rank.FLEET_ADMIRAL);
            days(1);
            ask(new FactionRequest(FactionRequest.Kind.TRIAL));
        });
        then(5, () -> check("no trial for a taken seat", Membership.of(player).duty().isEmpty() && rank(player) == Rank.ADMIRAL));
    }

    private void planChallenges() {
        then(2, () -> ask(new FactionRequest(FactionRequest.Kind.DARE, Optional.of(rival.getUUID()), 0)));
        then(5, () -> {
            check("both know of the challenge", SeatView.of(player).dare().isPresent() && SeatView.of(rival).dare().filter(SeatView.Dare::mine).isPresent());
            beat(rival, player);
            check("before the answer a victory counts nothing", holder(Rank.FLEET_ADMIRAL).equals("Rival"));
            Challenge.answer(rival, true, now);
            beat(rival, third);
            check("nor does somebody else's", holder(Rank.FLEET_ADMIRAL).equals("Rival"));
            beat(rival, player);
            check("won: the seat changes hands", holder(Rank.FLEET_ADMIRAL).equals("Dev1") && rank(player) == Rank.FLEET_ADMIRAL && face(rival) == Rank.VICE_ADMIRAL);
            check("and it is over", SeatView.of(player).dare().isEmpty() && SeatView.of(rival).dare().isEmpty());
        });
        // Ora il giocatore vero difende, e poi il tempo scade.
        then(2, () -> {
            ready(third);
            Challenge.dare(third, player.getUUID(), now);
            Challenge.answer(player, true, now);
            beat(third, player);
            check("lost: the holder keeps it", holder(Rank.FLEET_ADMIRAL).equals("Dev1") && SeatView.of(player).dare().isEmpty());
            days(1);
            Challenge.dare(third, player.getUUID(), now);
            Challenge.answer(player, true, now);
            Challenge.expire(level.getServer(), now + TimeUnit.MINUTES.toMillis(9));
            check("after nine minutes it goes on", SeatView.of(player).dare().isPresent());
            Challenge.expire(level.getServer(), now + TimeUnit.MINUTES.toMillis(11));
            beat(player, third);
            check("after eleven it is over and nothing changes", SeatView.of(player).dare().isEmpty() && holder(Rank.FLEET_ADMIRAL).equals("Dev1"));
            player.setHealth(player.getMaxHealth());
        });
    }

    private void planRefusals() {
        then(2, () -> {
            for (int i = 0; i < 3; i++) refuse(now + i);
            check("three refusals in one day count as one", holder(Rank.FLEET_ADMIRAL).equals("Dev1"));
            refuse(now + 10 * DAY);
            refuse(now + 11 * DAY);
            check("two in seven days are not enough, old ones do not count", holder(Rank.FLEET_ADMIRAL).equals("Dev1"));
            days(1);
            Challenge.dare(third, player.getUUID(), now + 12 * DAY);
            Challenge.expire(level.getServer(), now + 12 * DAY + TimeUnit.MINUTES.toMillis(2));
            check("no answer is a refusal, and the third loses the seat", holder(Rank.FLEET_ADMIRAL).equals("Third") && rank(player) == Rank.VICE_ADMIRAL);
        });
    }

    private void refuse(long when) {
        days(1);
        Challenge.dare(third, player.getUUID(), when);
        Challenge.answer(player, false, when);
    }

    private void planAbsence() {
        then(2, () -> {
            Factions.setRank(third, Rank.FLEET_ADMIRAL);
            long seen = System.currentTimeMillis();
            check("somebody here never loses it", Seats.free(level.getServer(), Rank.FLEET_ADMIRAL, seen + 100 * DAY) == 0);
            present(third, false);
            check("thirteen days away are fine", Seats.free(level.getServer(), Rank.FLEET_ADMIRAL, seen + 13 * DAY) == 0);
            check("after fifteen the seat is free", Seats.free(level.getServer(), Rank.FLEET_ADMIRAL, seen + 15 * DAY) == 1);
            present(third, true);
            Factions.setRank(player, Rank.ADMIRAL);
            command("fazione Dev1 nessuna");
            check("whoever leaves the faction leaves the seat", holder(Rank.ADMIRAL).isEmpty() && PublicFace.of(player).rank().isEmpty());
        });
    }

    @Override
    void planSecondRun() {
        then(5, () -> {
            check("the seat is saved: " + rank(player), rank(player) == Rank.FLEET_ADMIRAL && face(player) == Rank.FLEET_ADMIRAL && holder(Rank.FLEET_ADMIRAL).equals("Dev1"));
            onClient(() -> check("and the client knows it at login", Membership.rankOf(Minecraft.getInstance().player).equals(Optional.of(Rank.FLEET_ADMIRAL))));
        });
        then(5, this::finish);
    }

    // ---- aiuti

    /** Un ammiraglio che può sfidare: anche i posti da ammiraglio sono contati. */
    private void ready(FakePlayer who) {
        Factions.setRank(who, Rank.ADMIRAL);
        command("livello " + who.getGameProfile().getName() + " 50");
        command("merito " + who.getGameProfile().getName() + " 6000");
    }

    private static void ask(FactionRequest request) {
        onClient(() -> PacketDistributor.sendToServer(request));
    }

    private void beat(ServerPlayer loser, ServerPlayer winner) {
        loser.setHealth(1);
        loser.invulnerableTime = 0;
        loser.hurt(level.damageSources().playerAttack(winner), 10_000);
        loser.setHealth(loser.getMaxHealth());
    }

    private String holder(Rank rank) {
        return String.join(",", Seats.of(level.getServer(), rank).stream().map(Seats.Seat::name).toList());
    }

    private static Rank rank(ServerPlayer who) {
        return Membership.rankOf(who).orElseThrow();
    }

    private static Rank face(ServerPlayer who) {
        return PublicFace.of(who).rank().orElseThrow();
    }
}
