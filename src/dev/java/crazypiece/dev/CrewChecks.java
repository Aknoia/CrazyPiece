package crazypiece.dev;

import crazypiece.CrazyPiece;
import crazypiece.bounty.Bounties;
import crazypiece.bounty.Claims;
import crazypiece.bounty.CrossGuild;
import crazypiece.bounty.Issuer;
import crazypiece.combat.Witnesses;
import crazypiece.faction.Crew;
import crazypiece.faction.CrewRequest;
import crazypiece.faction.CrewRequest.Kind;
import crazypiece.faction.CrewView;
import crazypiece.faction.Crews;
import crazypiece.faction.Faction;
import crazypiece.faction.FactionRequest;
import crazypiece.faction.Factions;
import crazypiece.faction.Lottery;
import crazypiece.faction.Membership;
import crazypiece.faction.Rank;
import crazypiece.faction.Relations;
import crazypiece.faction.SeatView;
import crazypiece.faction.Seats;
import crazypiece.faction.Stance;
import crazypiece.fruit.DevilFruit;
import crazypiece.money.Wallet;
import crazypiece.people.Fighter;
import crazypiece.people.Patrols;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/** Prove di ciurme, Draghi Celesti e Cross Guild, con {@code gradlew runCheckCrews}. */
final class CrewChecks extends Checks {
    private static final long MILLION = 1_000_000;

    private final List<FakePlayer> others = new ArrayList<>();
    private FakePlayer rival;
    private FakePlayer third;
    private long now;

    @Override
    void planFirstRun() {
        then(1, () -> {
            prepare("wallet", "membership", "public_face", "own_bounty", "experience");
            level.getGameRules().getRule(GameRules.RULE_KEEPINVENTORY).set(true, level.getServer());
            level.getServer().setDifficulty(Difficulty.NORMAL, true);
            now = System.currentTimeMillis();
            Seats.release(level.getServer(), seat -> true);
            for (int i = 0; i < 10; i++) {
                // Fuori dall'elenco dei presenti nessuno li troverebbe per nome.
                FakePlayer each = rival("Mate" + i, 3 + i);
                present(each, true);
                Lottery.answer(each, false, now);
                command("taglia Mate" + i + " 0");
                command("fazione Mate" + i + " nessuna");
                Claims.collect(each, Issuer.CROSS_GUILD);
                others.add(each);
            }
            rival = others.get(0);
            third = others.get(1);
            command("fazione Dev1 nessuna");
            command("taglia Dev1 0");
            player.getInventory().clearContent();
        });
        planCrew();
        planPeace();
        planDragons();
        planCrossGuild();
        then(3, () -> {
            command("fazione Dev1 nessuna");
            command("taglia Dev1 0");
            command("fazione Dev1 pirates");
            player.getInventory().clearContent();
            player.getInventory().add(new ItemStack(Items.RED_BANNER));
        });
        ask(Kind.FOUND, new UUID(0, 0), "I salvati");
        then(5, () -> {
            check("a crew to find again", crew() != null);
            others.forEach(each -> {
                present(each, false);
                leave(each);
            });
        });
        then(5, this::finish);
    }

    private void ask(Kind kind, UUID who, String text) {
        then(2, () -> onClient(() -> PacketDistributor.sendToServer(new CrewRequest(kind, who, text))));
        then(4, () -> {});
    }

    private Crew crew() {
        return Crews.of(level.getServer(), player.getUUID());
    }

    private int size() {
        return crew() == null ? 0 : crew().members().size();
    }

    // ---- passo 10

    private void planCrew() {
        ask(Kind.FOUND, new UUID(0, 0), "Civili");
        then(1, () -> {
            check("a civilian founds no crew", crew() == null);
            command("fazione Dev1 pirates");
        });
        ask(Kind.FOUND, new UUID(0, 0), "Senza bandiera");
        then(1, () -> {
            check("without a flag neither does a pirate", crew() == null);
            player.getInventory().add(new ItemStack(Items.BLACK_BANNER));
        });
        ask(Kind.FOUND, new UUID(0, 0), "Provetta");
        then(1, () -> {
            check("with a flag he does, and keeps it", size() == 1 && crew().name().equals("Provetta") && crew().flag().is(Items.BLACK_BANNER)
                    && player.getInventory().countItem(Items.BLACK_BANNER) == 1);
            onClient(() -> check("the client knows it", CrewView.of(Minecraft.getInstance().player).crew().filter(it -> it.name().equals("Provetta")).isPresent()));
        });
        then(1, () -> {
            answer(rival, true);
            check("nobody joins without an invitation", size() == 1);
        });
        ask(Kind.INVITE, rivalId(0), "");
        then(1, () -> {
            answer(rival, true);
            check("a civilian cannot be invited", size() == 1);
            others.forEach(each -> command("fazione " + each.getGameProfile().getName() + " pirates"));
        });
        ask(Kind.INVITE, rivalId(0), "");
        then(1, () -> {
            check("the invited one sees it", CrewView.of(rival).invite().equals(Optional.of("Provetta")));
            answer(rival, false);
            check("and may refuse", size() == 1 && CrewView.of(rival).invite().isEmpty());
        });
        for (int i = 0; i < 9; i++) {
            int index = i;
            ask(Kind.INVITE, rivalId(i), "");
            then(1, () -> answer(others.get(index), true));
        }
        then(1, () -> check("ten of us: " + size(), size() == Crew.MOST));
        ask(Kind.INVITE, rivalId(9), "");
        then(1, () -> {
            answer(others.get(9), true);
            check("the eleventh is refused", size() == Crew.MOST && Crews.of(level.getServer(), others.get(9).getUUID()) == null);
        });
        ask(Kind.ROLE, rivalId(0), "Cuoco");
        ask(Kind.EXPEL, rivalId(8), "");
        then(1, () -> {
            check("the captain gives roles", crew().members().get(1).role().equals("Cuoco"));
            check("and may expel", size() == 9 && Crews.of(level.getServer(), others.get(8).getUUID()) == null);
        });
    }

    /** I giocatori finti nascono quando la prova comincia: qui si conosce solo il loro nome. */
    private static UUID rivalId(int index) {
        return UUID.nameUUIDFromBytes(("mate" + index).getBytes());
    }

    private static void answer(ServerPlayer who, boolean accepted) {
        Crews.answer(who, accepted);
    }

    private void planPeace() {
        then(1, () -> {
            check("crewmates are allies", Relations.between(player, rival) == Stance.ALLY && Relations.between(player, others.get(9)) == Stance.NEUTRAL);
            check("no blow between them", !hit(rival) && !hit(player, rival));
            check("nor a move of a fruit", !rival.hurt(level.damageSources().source(ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("goro_lightning")), player), 5));
            check("but others can be hurt", hit(others.get(9)));
            seen("a crewmate does not tell", rival, false);
        });
        then(1, () -> seen("a stranger does", others.get(9), true));
        ask(Kind.FIGHT, new UUID(0, 0), "");
        then(1, () -> check("the captain may allow it", hit(rival)));
        ask(Kind.PEACE, new UUID(0, 0), "");
        then(1, () -> check("and forbid it again", !hit(rival)));
        ask(Kind.LEAVE, new UUID(0, 0), "");
        then(1, () -> {
            Crew left = Crews.of(level.getServer(), rival.getUUID());
            check("the captain left: the oldest member takes over", crew() == null && left != null && left.isCaptain(rival.getUUID()) && left.members().size() == 8);
            command("fazione Mate0 nessuna");
            check("whoever is no longer a pirate leaves the crew", Crews.of(level.getServer(), rival.getUUID()) == null);
            for (int i = 1; i < 8; i++) Crews.leave(others.get(i));
            check("an empty crew is gone", others.stream().allMatch(each -> Crews.of(level.getServer(), each.getUUID()) == null));
        });
    }

    /** Solo uno resta abbastanza vicino da vedere. */
    private void seen(String what, FakePlayer witness, boolean tells) {
        for (FakePlayer each : others) each.setPos(each == witness ? player.getX() + 3 : player.getX() + 500, player.getY(), player.getZ());
        var victim = spawn(EntityType.HUSK, 2);
        boolean[] closed = {false};
        Witnesses.judge(player, victim, (who, saw) -> closed[0] = true);
        // Senza testimoni la sentenza è immediata.
        check(what, closed[0] != tells);
        victim.discard();
        for (int i = 0; i < others.size(); i++) others.get(i).setPos(player.getX(), player.getY(), player.getZ() + 3 + i);
    }

    private boolean hit(ServerPlayer victim) {
        return hit(victim, player);
    }

    private boolean hit(ServerPlayer victim, ServerPlayer attacker) {
        victim.setHealth(victim.getMaxHealth());
        victim.invulnerableTime = 0;
        return victim.hurt(level.damageSources().playerAttack(attacker), 2);
    }

    // ---- passo 11

    private void planDragons() {
        then(2, () -> {
            command("fazione Dev1 nessuna");
            others.forEach(each -> command("fazione " + each.getGameProfile().getName() + " nessuna"));
            check("with nobody enrolled nobody is drawn", Lottery.draw(level.getServer(), now) == null);
            for (int i = 0; i < 5; i++) Lottery.enroll(others.get(i), true);
            Lottery.enroll(others.get(3), false);
            command("taglia Mate2 5000000");
            present(others.get(4), false);
            var drawn = new ArrayList<String>();
            for (int i = 0; i < 1000; i++) {
                ServerPlayer one = Lottery.draw(level.getServer(), now);
                drawn.add(one == null ? "nobody" : one.getGameProfile().getName());
                if (one != null) Lottery.answer(one, false, now);
            }
            var names = drawn.stream().distinct().sorted().toList();
            check("a thousand draws, only those enrolled, present and not wanted: " + names, names.equals(List.of("Mate0", "Mate1")));
            check("refusing changes nothing", Membership.of(rival).rank().isEmpty() && Seats.of(level.getServer(), Rank.WORLD_NOBLE).isEmpty());
            present(others.get(4), true);
            Lottery.enroll(rival, false);
            Lottery.enroll(others.get(4), false);
            command("fazione Mate1 marines");
            Lottery.draw(level.getServer(), now);
            check("the drawn one has a question", SeatView.of(third).offered());
            Lottery.expire(level.getServer(), now + TimeUnit.SECONDS.toMillis(50));
            check("still after fifty seconds", SeatView.of(third).offered());
            Lottery.expire(level.getServer(), now + TimeUnit.SECONDS.toMillis(61));
            Lottery.answer(third, true, now);
            check("after a minute it is too late, and all is as before", !SeatView.of(third).offered() && Membership.of(third).isIn(Faction.MARINES));
            Lottery.draw(level.getServer(), now);
            Lottery.answer(third, true, now);
            check("accepting makes a World Noble", Membership.rankOf(third).equals(Optional.of(Rank.WORLD_NOBLE)) && Seats.of(level.getServer(), Rank.WORLD_NOBLE).size() == 1);
            check("a marine who rises is no deserter", Bounties.posted(level.getServer(), third.getUUID()) == 0);
            Lottery.enroll(others.get(2), false);
        });
        then(2, () -> {
            command("fazione Dev1 celestial_dragons");
            command("soldi Dev1 0");
            days(1);
        });
        request(new FactionRequest(FactionRequest.Kind.INCOME));
        request(new FactionRequest(FactionRequest.Kind.INCOME));
        then(1, () -> check("a million a day, once: " + Wallet.of(player), Wallet.of(player) == MILLION));
        request(new FactionRequest(FactionRequest.Kind.TRIBUTE, Optional.empty(), 400_000));
        request(new FactionRequest(FactionRequest.Kind.TRIBUTE, Optional.empty(), 5 * MILLION));
        request(new FactionRequest(FactionRequest.Kind.TRIBUTE, Optional.empty(), -MILLION));
        then(1, () -> check("tributes are paid with what one has: " + Membership.of(player).merit(), Wallet.of(player) == 600_000 && Membership.of(player).merit() == 400_000));
        then(1, () -> {
            fill(FLOOR.offset(-44, 0, -44), FLOOR.offset(44, 0, 44), Blocks.STONE.defaultBlockState());
            // Gli altri via: una pattuglia non nasce vicino a nessuno.
            for (int i = 1; i < others.size(); i++) {
                present(others.get(i), false);
                leave(others.get(i));
            }
        });
        request(new FactionRequest(FactionRequest.Kind.ESCORT));
        request(new FactionRequest(FactionRequest.Kind.ESCORT));
        then(1, () -> {
            check("the escort is two marines: " + guards(), guards() == 2);
            // Un corpo di fuoco lascerebbe passare il colpo.
            DevilFruit.removeFrom(player);
            player.invulnerableTime = 0;
            check("he can be hit", player.hurt(level.damageSources().playerAttack(rival), 1));
        });
        then(25, () -> {
            var fighters = Patrols.around(level, player);
            check("the escort defends him", fighters.stream().filter(each -> each.guards(player)).allMatch(each -> each.getTarget() == rival));
            check("and a patrol with an officer comes: " + fighters.size(), fighters.size() == 6
                    && fighters.stream().filter(each -> each.kind() == Fighter.Kind.MARINE_OFFICER).count() == 1);
            fighters.forEach(Fighter::discard);
            command("fazione Dev1 nessuna");
        });
    }

    private long guards() {
        return Patrols.around(level, player).stream().filter(each -> each.guards(player)).count();
    }

    private void request(FactionRequest request) {
        then(2, () -> onClient(() -> PacketDistributor.sendToServer(request)));
        then(4, () -> {});
    }

    // ---- passo 16

    private void planCrossGuild() {
        then(3, () -> {
            var marine = rival("Mate1", 3);
            command("soldi Dev1 0");
            Claims.collect(player, Issuer.CROSS_GUILD);
            command("soldi Dev1 0");
            Factions.setRank(marine, Rank.COMMODORE);
            Factions.setRank(marine, Rank.CAPTAIN);
            check("five stars for a captain, a crown is ten", Issuer.CROSS_GUILD.price(CrossGuild.worth(Rank.CAPTAIN)).getString().equals("\u2605".repeat(5))
                    && Issuer.CROSS_GUILD.price(CrossGuild.worth(Rank.ADMIRAL)).getString().equals("\u265B".repeat(3)));
            check("no Belly bounty for him", Bounties.posted(level.getServer(), marine.getUUID()) == 0);
            leave(marine);
            // Un nome mai visto: la taglia della Cross Guild non scende mai, quindi serve un marine nuovo a ogni giro.
            var fresh = rival("M" + now % 1_000_000_000, 3);
            Factions.setRank(fresh, Rank.LIEUTENANT);
            check("below captain nobody cares", cross(fresh) == 0);
            Factions.setRank(fresh, Rank.CAPTAIN);
            check("a new captain gets five stars", cross(fresh) == 500 * MILLION);
            Factions.setRank(player, Rank.NOVICE);
            fall(fresh);
            check("a bounty hunter gets nothing", Claims.waiting(player, Issuer.CROSS_GUILD) == 0 && Claims.waiting(player, Issuer.WORLD_GOVERNMENT) == 0);
            Factions.setRank(player, Rank.ROOKIE);
            fall(fresh);
            check("a pirate gets a hundredth, dead or not: " + Claims.waiting(player, Issuer.CROSS_GUILD), Claims.waiting(player, Issuer.CROSS_GUILD) == 5 * MILLION);
            fall(fresh);
            check("once", Claims.waiting(player, Issuer.CROSS_GUILD) == 5 * MILLION);
            Factions.setRank(fresh, Rank.COMMODORE);
            fall(fresh);
            check("after a promotion only the difference", Claims.waiting(player, Issuer.CROSS_GUILD) == 7 * MILLION);
            Claims.collect(player, Issuer.CROSS_GUILD);
            check("and the contact pays", Wallet.of(player) == 7 * MILLION && Claims.waiting(player, Issuer.CROSS_GUILD) == 0);
            leave(fresh);
        });
    }

    private long cross(ServerPlayer who) {
        return Bounties.stars(level.getServer(), who.getUUID());
    }

    private void fall(ServerPlayer who) {
        who.setHealth(who.getMaxHealth());
        who.invulnerableTime = 0;
        who.hurt(level.damageSources().playerAttack(player), 10_000);
        who.setHealth(who.getMaxHealth());
    }

    @Override
    void planSecondRun() {
        then(5, () -> {
            check("the crew is saved", crew() != null && crew().name().equals("I salvati") && crew().flag().is(Items.RED_BANNER) && crew().isCaptain(player.getUUID()));
            onClient(() -> check("and the client knows it at login", CrewView.of(Minecraft.getInstance().player).crew().isPresent()));
            Crews.leave(player);
        });
        then(5, this::finish);
    }
}
