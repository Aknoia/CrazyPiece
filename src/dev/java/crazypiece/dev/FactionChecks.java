package crazypiece.dev;

import crazypiece.combat.Witnesses;
import crazypiece.faction.Faction;
import crazypiece.faction.FactionRequest;
import crazypiece.faction.Factions;
import crazypiece.faction.Membership;
import crazypiece.faction.Promotions;
import crazypiece.faction.PublicFace;
import crazypiece.faction.Rank;
import crazypiece.money.Wallet;
import crazypiece.people.Job;
import crazypiece.people.Resident;
import crazypiece.people.Speak;
import crazypiece.money.Trade;
import crazypiece.bounty.Newspaper;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/** Prove di fazioni, ranghi e incarichi, con {@code gradlew runCheckFactions}. */
final class FactionChecks extends Checks {
    private Resident resident;
    private FakePlayer spy;
    private LivingEntity witness;
    private final AtomicReference<Boolean> verdict = new AtomicReference<>();

    @Override
    void planFirstRun() {
        then(1, () -> {
            prepare("wallet", "membership", "public_face", "experience");
            player.getInventory().clearContent();
            command("taglia Dev1 0");
            level.getGameRules().getRule(GameRules.RULE_KEEPINVENTORY).set(true, level.getServer());
        });
        planPirates();
        planMarines();
        planRevolutionaries();
        planHunters();
        planRanks();
        planDuties();
        planWitnesses();
        planTrial();
        // Ciò che il secondo avvio deve ritrovare: un incarico a metà.
        then(5, () -> {
            command("fazione Dev1 marines");
            command("rango Dev1 lieutenant");
            command("merito Dev1 321");
            days(2);
        });
        meet(Job.MARINE_OFFICE);
        speak("duty/crazypiece:marines/coast");
        then(5, () -> kill(EntityType.DROWNED, 2));
        then(5, () -> check("the assignment is halfway: " + duty(), duty().equals("coast 2/6")));
        then(5, this::finish);
    }

    @Override
    void planSecondRun() {
        then(5, () -> {
            Membership member = Membership.of(player);
            check("rank, merit and assignment are still there: " + member.rank() + ", " + member.merit() + ", " + duty(),
                    member.rank().orElse(null) == Rank.LIEUTENANT && member.merit() == 321 && duty().equals("coast 2/6"));
            check("and so is the public face", PublicFace.of(player).rank().orElse(null) == Rank.LIEUTENANT);
            kill(EntityType.DROWNED, 4);
        });
        then(5, () -> check("and the assignment goes on", duty().isEmpty() && Membership.of(player).merit() == 329));
        then(5, this::finish);
    }

    // ---- entrare e uscire

    private void planPirates() {
        meet(Job.PIRATE_RECRUITER);
        speak("join");
        then(5, () -> {
            check("without a flag nobody becomes a pirate", faction() == null);
            player.getInventory().add(new ItemStack(Items.BLACK_BANNER));
        });
        speak("join");
        then(5, () -> {
            check("with a flag they do", faction() == Faction.PIRATES && Membership.of(player).rank().orElseThrow() == Rank.ROOKIE);
            check("the rank is next to the name: " + player.getDisplayName().getString(), player.getDisplayName().getString().contains(Rank.ROOKIE.title().getString()));
            command("merito Dev1 50");
            player.hurt(level.damageSources().genericKill(), Float.MAX_VALUE);
        });
        then(5, () -> onClient(() -> Minecraft.getInstance().player.respawn()));
        then(20, () -> {
            check("death takes nothing away", faction() == Faction.PIRATES && Membership.of(player).merit() == 50 && PublicFace.of(player).faction() == Faction.PIRATES);
            stand();
        });
        ask(FactionRequest.Kind.LEAVE);
        then(5, () -> check("leaving loses rank and merit", faction() == null && Membership.of(player).merit() == 0 && PublicFace.of(player).rank().isEmpty()
                && !player.getDisplayName().getString().contains(Rank.ROOKIE.title().getString())));
        speak("join");
        then(5, () -> {
            check("another change must wait", faction() == null);
            days(6);
        });
        speak("join");
        then(5, () -> {
            check("six days are not enough", faction() == null);
            days(1);
        });
        speak("join");
        then(5, () -> check("seven are", faction() == Faction.PIRATES));
        ask(FactionRequest.Kind.LEAVE);
        then(2, () -> days(7));
    }

    private void planMarines() {
        meet(Job.MARINE_OFFICE);
        speak("join");
        then(5, () -> {
            check("the office takes a civilian", faction() == Faction.MARINES);
            command("soldi Dev1 0");
        });
        speak("pay");
        speak("pay");
        then(5, () -> {
            check("pay comes once a day", Wallet.of(player) == 10_000);
            days(3);
        });
        speak("pay");
        then(5, () -> check("and missed days do not add up", Wallet.of(player) == 20_000));
        ask(FactionRequest.Kind.LEAVE);
        then(2, () -> days(7));
    }

    private void planRevolutionaries() {
        meet(Job.REVOLUTIONARY_CONTACT);
        speak("join");
        then(5, () -> {
            check("a contact does not trust a stranger", faction() == null);
            command("soldi Dev1 1000");
        });
        for (int i = 0; i < 3; i++) {
            then(3, () -> onClient(() -> PacketDistributor.sendToServer(new Trade(resident.getId(), Newspaper.ITEM.get(), 1, false))));
        }
        speak("join");
        then(5, () -> {
            check("after three newspapers they do", faction() == Faction.REVOLUTIONARIES);
            check("everyone else sees a civilian", PublicFace.of(player).rank().isEmpty() && !player.getDisplayName().getString().contains(Rank.SYMPATHIZER.title().getString()));
            spy = seenRival("Spy", 4);
        });
        then(10, () -> {
            Factions.setRank(spy, Rank.OFFICER);
        });
        then(10, () -> seenByClient("a hidden revolutionary reaches the other client as a civilian", null));
        then(5, () -> Factions.setRank(spy, Rank.CAPTAIN));
        then(10, () -> {
            seenByClient("a marine reaches it as a marine", Rank.CAPTAIN);
            leaveSeen(spy);
        });
        then(5, () -> command("fazione Dev1 nessuna"));
    }

    private void seenByClient(String what, @Nullable Rank expected) {
        int id = spy.getId();
        onClient(() -> {
            var body = Minecraft.getInstance().level.getEntity(id);
            boolean there = body instanceof Player;
            boolean same = there && PublicFace.of((Player) body).rank().orElse(null) == expected && Membership.of((Player) body).rank().isEmpty();
            check(what + (there ? "" : " (no body)"), same);
        });
    }

    private void planHunters() {
        meet(Job.HUNTER_RECRUITER);
        speak("join");
        then(5, () -> {
            check("a hunter needs a first catch", faction() == null);
            Wallet.collect(player, 1, 700_000);
        });
        speak("join");
        then(5, () -> {
            check("then they are in", faction() == Faction.BOUNTY_HUNTERS);
            command("fazione Dev1 nessuna");
        });
    }

    // ---- salire

    private void planRanks() {
        then(5, () -> {
            command("fazione Dev1 marines");
            command("merito Dev1 19");
            check("19 merit is a recruit", rank() == Rank.RECRUIT);
            command("merito Dev1 20");
            check("20 is a seaman", rank() == Rank.SEAMAN);
            command("livello Dev1 9");
            command("merito Dev1 100000");
            check("merit without the level stops at petty officer: " + rank(), rank() == Rank.PETTY_OFFICER);
            check("and the lock says which level", Promotions.missing(player, Rank.ENSIGN).orElseThrow().getString().contains("10"));
            command("livello Dev1 10");
            check("the level alone brings the promotion", rank() == Rank.ENSIGN);
            command("livello Dev1 30");
            check("several steps at once", rank() == Rank.REAR_ADMIRAL);
            command("livello Dev1 50");
            check("but never past a trial", rank() == Rank.REAR_ADMIRAL && Promotions.missing(player, Rank.VICE_ADMIRAL).isEmpty());
            command("rango Dev1 vice_admiral");
            check("with the merit a seat can be asked for", Promotions.missing(player, Rank.ADMIRAL).isEmpty());
            command("merito Dev1 100");
            check("without it not", Promotions.missing(player, Rank.ADMIRAL).isPresent());
            // Uscendo dalla Marina, prima, ha preso la taglia da disertore.
            command("taglia Dev1 0");
            command("fazione Dev1 pirates");
            command("merito Dev1 1000000000");
            check("a pirate does not rise with merit", rank() == Rank.ROOKIE);
            command("fazione Dev1 nessuna");
        });
    }

    private void planDuties() {
        then(2, () -> {
            command("fazione Dev1 marines");
            command("soldi Dev1 0");
        });
        meet(Job.MARINE_OFFICE);
        speak("duty/crazypiece:pirates/rivals");
        speak("duty/crazypiece:marines/assault");
        then(5, () -> check("nobody gets another faction's assignment, or one above their rank", duty().isEmpty()));
        speak("duty/crazypiece:marines/patrol");
        speak("duty/crazypiece:marines/coast");
        then(5, () -> {
            check("one assignment at a time: " + duty(), duty().equals("patrol 0/5"));
            kill(EntityType.HUSK, 2);
            kill(EntityType.PILLAGER, 4);
            check("only the right enemies count: " + duty(), duty().equals("patrol 4/5"));
            long before = Wallet.of(player);
            kill(EntityType.VINDICATOR, 1);
            long paid = Wallet.of(player) - before;
            boolean over = duty().isEmpty();
            kill(EntityType.VINDICATOR, 1);
            // Anche un saccheggiatore ha le tasche piene: il secondo dice quanto.
            long pocket = Wallet.of(player) - before - paid;
            check("done: merit and Belly, " + paid + " with " + pocket + " of his", over && Membership.of(player).merit() == 10 && paid - pocket == 5000);
        });
        speak("duty/crazypiece:marines/patrol");
        then(5, () -> check("the same one waits for tomorrow", duty().isEmpty()));
        speak("duty/crazypiece:marines/supplies");
        then(3, () -> {
            player.getInventory().clearContent();
            player.getInventory().add(new ItemStack(Items.BREAD, 15));
        });
        speak("deliver");
        then(5, () -> {
            check("fifteen of sixteen are not enough", duty().equals("supplies 0/16") && player.getInventory().countItem(Items.BREAD) == 15);
            player.getInventory().add(new ItemStack(Items.BREAD, 3));
        });
        speak("deliver");
        then(5, () -> {
            check("a delivery takes only what it needs", duty().isEmpty() && player.getInventory().countItem(Items.BREAD) == 2 && Membership.of(player).merit() == 15);
            days(1);
        });
        speak("duty/crazypiece:marines/patrol");
        then(5, () -> check("the next day it is back", duty().equals("patrol 0/5")));
        ask(FactionRequest.Kind.DROP);
        then(5, () -> check("dropping it gives nothing", duty().isEmpty() && Membership.of(player).merit() == 15));
    }

    // ---- testimoni

    private void planWitnesses() {
        then(2, () -> resident.discard());
        judge("nobody around: not seen", () -> null, 1, false);
        judge("a villager who sees", () -> villager(8), 205, true);
        judge("a villager at 33 blocks", () -> villager(-33), 1, false);
        judge("a villager behind a wall", () -> {
            fill(FLOOR.offset(-6, 1, 5), FLOOR.offset(6, 6, 5), Blocks.STONE.defaultBlockState());
            return villager(8);
        }, 1, false);
        then(1, () -> fill(FLOOR.offset(-6, 1, 5), FLOOR.offset(6, 6, 5), Blocks.AIR.defaultBlockState()));
        judge("a marine of the game", () -> spawn(EntityType.ILLUSIONER, 8), 205, true);
        judge("an ordinary mob", () -> spawn(EntityType.HUSK, 8), 1, false);
        then(1, () -> {
            witness = villager(8);
            start();
        });
        later(100, () -> {
            check("for ten seconds nobody knows", verdict.get() == null);
            witness.hurt(level.damageSources().playerAttack(player), 1000);
        });
        then(5, () -> {
            check("a witness beaten after 5 seconds tells nothing", Boolean.FALSE.equals(verdict.get()));
            witness = villager(8);
            start();
        });
        later(300, () -> {
            witness.hurt(level.damageSources().playerAttack(player), 1000);
            check("beaten after 15 seconds, it is too late", Boolean.TRUE.equals(verdict.get()));
        });
        then(2, () -> {
            command("fazione Dev1 revolutionaries");
            days(1);
        });
        meet(Job.REVOLUTIONARY_CONTACT);
        speak("duty/crazypiece:revolutionaries/strike");
        then(5, () -> {
            check("a secret assignment", duty().equals("strike 0/4"));
            resident.discard();
            kill(EntityType.PILLAGER, 3);
            check("unseen, it counts", duty().equals("strike 3/4"));
            witness = villager(8);
            kill(EntityType.PILLAGER, 1);
            check("with a witness it waits", duty().equals("strike 3/4"));
        });
        later(205, () -> {
            check("and then it fails", duty().isEmpty() && Membership.of(player).merit() == 0);
            witness.discard();
            days(1);
        });
        meet(Job.REVOLUTIONARY_CONTACT);
        speak("duty/crazypiece:revolutionaries/strike");
        then(5, () -> {
            resident.discard();
            kill(EntityType.PILLAGER, 4);
            check("nobody saw: the merit is earned", duty().isEmpty() && Membership.of(player).merit() == 10);
        });
    }

    private void judge(String what, Supplier<LivingEntity> who, int ticks, boolean expected) {
        then(2, () -> {
            witness = who.get();
            start();
        });
        later(ticks, () -> {
            check(what + ": " + verdict.get(), verdict.get() != null && verdict.get() == expected);
            if (witness != null) witness.discard();
        });
    }

    private void start() {
        verdict.set(null);
        Witnesses.judge(player, player, (who, seen) -> verdict.set(seen));
    }

    // ---- prova

    private void planTrial() {
        then(5, () -> {
            command("fazione Dev1 marines");
            command("rango Dev1 rear_admiral");
            command("merito Dev1 2499");
            command("livello Dev1 35");
        });
        ask(FactionRequest.Kind.TRIAL);
        then(5, () -> {
            check("no trial below the threshold", duty().isEmpty());
            command("merito Dev1 2500");
        });
        ask(FactionRequest.Kind.TRIAL);
        then(5, () -> {
            check("the trial begins: " + duty(), duty().equals("vice_admiral 0/3"));
            player.hurt(level.damageSources().genericKill(), Float.MAX_VALUE);
        });
        then(5, () -> onClient(() -> Minecraft.getInstance().player.respawn()));
        then(20, () -> {
            stand();
            check("falling loses it", duty().isEmpty() && rank() == Rank.REAR_ADMIRAL);
        });
        ask(FactionRequest.Kind.TRIAL);
        then(5, () -> {
            check("one attempt a day", duty().isEmpty());
            days(1);
        });
        ask(FactionRequest.Kind.TRIAL);
        then(5, () -> {
            kill(EntityType.EVOKER, 3);
            check("winning it brings the rank", duty().isEmpty() && rank() == Rank.VICE_ADMIRAL);
        });
    }

    // ---- aiuti

    private @Nullable Faction faction() {
        return Membership.of(player).faction();
    }

    private Rank rank() {
        return Membership.of(player).rank().orElseThrow();
    }

    /** {@code nome fatti/chiesti}, o niente. */
    private String duty() {
        return Membership.of(player).duty().map(duty -> duty.assignment().getPath().substring(duty.assignment().getPath().lastIndexOf('/') + 1)
                + " " + duty.done() + "/" + duty.count()).orElse("");
    }

    private void meet(Job job) {
        then(2, () -> {
            if (resident != null) resident.discard();
            stand();
            resident = Resident.place(level, job, player.position().add(0, 0, 3), 180);
        });
        then(5, () -> {});
    }

    private void speak(String choice) {
        then(3, () -> onClient(() -> PacketDistributor.sendToServer(new Speak(resident.getId(), choice))));
        then(3, () -> onClient(() -> Minecraft.getInstance().setScreen(null)));
    }

    private void ask(FactionRequest.Kind kind) {
        then(3, () -> onClient(() -> PacketDistributor.sendToServer(new FactionRequest(kind))));
        then(3, () -> {});
    }

    private LivingEntity villager(int distance) {
        var villager = EntityType.VILLAGER.create(level);
        villager.setNoAi(true);
        villager.setNoGravity(true);
        villager.setPos(FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() + 0.5 + distance);
        level.addFreshEntity(villager);
        return villager;
    }

    private void kill(EntityType<? extends Mob> type, int count) {
        for (int i = 0; i < count; i++) spawn(type, 3).hurt(level.damageSources().playerAttack(player), 10_000);
    }
}
