package crazypiece.dev;

import com.mojang.authlib.GameProfile;
import crazypiece.bounty.Arrest;
import crazypiece.bounty.Bounties;
import crazypiece.bounty.Claims;
import crazypiece.bounty.Issuer;
import crazypiece.data.WorldData;
import crazypiece.faction.Factions;
import crazypiece.faction.Membership;
import crazypiece.faction.Rank;
import crazypiece.fruit.DevilFruit;
import crazypiece.money.Wallet;
import crazypiece.people.Job;
import crazypiece.people.Resident;
import crazypiece.people.Speak;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.network.PacketDistributor;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Random;
import java.util.UUID;

/** Prove di riscossione e arresto, con {@code gradlew runCheckClaims}. Il primo giro finisce con un crash voluto. */
final class ClaimChecks extends Checks {
    private static final long MILLION = 1_000_000;

    private FakePlayer rival;
    private FakePlayer third;
    private Resident office;

    @Override
    void planFirstRun() {
        then(1, () -> {
            prepare("wallet", "membership", "public_face", "own_bounty", "experience");
            player.getInventory().clearContent();
            level.getGameRules().getRule(GameRules.RULE_KEEPINVENTORY).set(false, level.getServer());
            for (String name : new String[]{"Dev1", "Rival", "Third"}) command("taglia " + name + " 0");
            rival = rival("Rival", 3);
            third = rival("Third", -3);
            // Le catture restano nel mondo, e due giocatori finti non rientrano mai: quelle di un giro prima si riscuotono subito.
            collect(rival);
            collect(third);
        });
        planPayment();
        planArrest();
        planOthers();
        planRandom();
        planFlush();
        planCrash();
    }

    private void planPayment() {
        then(5, () -> {
            wanted(rival, 30);
            down(rival, player);
            check("dead pays 70%: " + Claims.waiting(player, Issuer.WORLD_GOVERNMENT), Claims.waiting(player, Issuer.WORLD_GOVERNMENT) == 21 * MILLION && Wallet.of(player) == 0);
            check("the bounty stays", Bounties.posted(level.getServer(), rival.getUUID()) == 30 * MILLION);
            down(rival, player);
            check("caught twice in a row pays nothing more", Claims.waiting(player, Issuer.WORLD_GOVERNMENT) == 21 * MILLION);
            office = Resident.place(level, Job.MARINE_OFFICE, player.position().add(2, 0, 1), 180);
        });
        collect();
        then(5, () -> {
            check("the office pays", Wallet.of(player) == 21 * MILLION && Claims.waiting(player, Issuer.WORLD_GOVERNMENT) == 0);
            check("and now a hunter's life is open", Wallet.hasCollected(player));
        });
        collect();
        then(5, () -> {
            check("once", Wallet.of(player) == 21 * MILLION);
            Bounties.raise(rival, 5 * MILLION);
            hold(true);
            down(rival, player);
            check("alive pays all that is new: 5 million, got " + Claims.waiting(player, Issuer.WORLD_GOVERNMENT), Claims.waiting(player, Issuer.WORLD_GOVERNMENT) == 5 * MILLION);
            check("an arrest does not kill", rival.isAlive() && rival.getHealth() == 1);
            hold(false);
            collect(player);
            wanted(rival, 10);
            // Metà per uno: i colpi non superano la vita rimasta.
            rival.hurt(level.damageSources().playerAttack(third), rival.getMaxHealth() / 2);
            rival.invulnerableTime = 0;
            rival.hurt(level.damageSources().playerAttack(player), 1000);
            check("two hunters share: " + Claims.waiting(player, Issuer.WORLD_GOVERNMENT) + " and " + Claims.waiting(third, Issuer.WORLD_GOVERNMENT),
                    Claims.waiting(player, Issuer.WORLD_GOVERNMENT) == 3_500_000 && Claims.waiting(third, Issuer.WORLD_GOVERNMENT) == 3_500_000);
            collect(player);
            collect(third);
        });
    }

    private void planArrest() {
        then(5, () -> {
            var goro = rival(DevilFruit.GORO, 5);
            wantedAs(goro, 20);
            hold(true);
            down(goro, player);
            check("the heart of the Goro Goro restarts first", goro.isAlive() && Claims.waiting(player, Issuer.WORLD_GOVERNMENT) == 0);
            leave(goro);
            hold(false);
            // Adesso tocca al giocatore vero. Senza frutto: il corpo di fuoco lascerebbe passare il colpo.
            DevilFruit.removeFrom(player);
            command("taglia Dev1 40000000");
            player.getInventory().add(new ItemStack(Items.DIAMOND, 3));
            player.teleportTo(level, FLOOR.getX() + 10.5, FLOOR.getY() + 1, FLOOR.getZ() + 0.5, 0, 0);
        });
        then(70, () -> {
            rival = rival("Rival", 3);
            rival.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Arrest.HANDCUFFS.get()));
            down(player, rival);
        });
        then(5, () -> {
            check("arrested: alive, half a heart, nothing lost", player.isAlive() && player.getHealth() <= 2 && player.getInventory().countItem(Items.DIAMOND) == 3);
            check("and back at the respawn point: " + player.position(), player.position().distanceTo(FLOOR.above().getBottomCenter()) < 3);
            check("the handcuffs are not used up", rival.getOffhandItem().is(Arrest.HANDCUFFS.get()));
            command("taglia Dev1 0");
            command("taglia Rival 0");
            Factions.setRank(rival, Rank.ROOKIE);
            stand();
        });
    }

    private void planOthers() {
        then(5, () -> {
            command("fazione Dev1 pirates");
            wanted(third, 10);
            down(third, player);
            check("a pirate gets no Belly", Claims.waiting(player, Issuer.WORLD_GOVERNMENT) == 0);
            command("fazione Dev1 marines");
            wanted(third, 10);
            long before = Membership.of(player).merit();
            down(third, player);
            check("a marine gets merit, not Belly: " + Membership.of(player).merit(), Claims.waiting(player, Issuer.WORLD_GOVERNMENT) == 0 && Membership.of(player).merit() == before + 70);
            command("fazione Dev1 bounty_hunters");
            wanted(third, 50);
            hold(true);
            down(third, player);
            hold(false);
            check("a hunter rises only when paid", Membership.of(player).merit() == 0);
            collect(player);
            check("by what was collected, and remembers the biggest prey", Membership.of(player).merit() == 50 * MILLION && Membership.of(player).prize() == 50 * MILLION);
            command("fazione Dev1 nessuna");
            command("taglia Dev1 1000000");
            wanted(third, 10);
            down(third, player);
            check("the office does not serve the wanted", Claims.waiting(player, Issuer.WORLD_GOVERNMENT) == 0);
            command("taglia Dev1 0");
        });
    }

    /** Tre amici che si sconfiggono a caso non devono creare soldi. */
    private void planRandom() {
        then(5, () -> {
            var random = new Random(7);
            List<ServerPlayer> all = List.of(player, rival, third);
            for (ServerPlayer each : all) {
                command("taglia " + each.getGameProfile().getName() + " 0");
                Factions.setRank(each, Rank.NOVICE);
            }
            all.forEach(each -> Claims.collect(each, Issuer.WORLD_GOVERNMENT));
            long start = total(all);
            long raised = 0;
            for (int i = 0; i < 100; i++) {
                ServerPlayer loser = all.get(random.nextInt(3));
                ServerPlayer winner = all.get(random.nextInt(3));
                ServerPlayer helper = all.get(random.nextInt(3));
                if (loser == winner) continue;
                if (random.nextInt(3) == 0) {
                    long by = random.nextLong(9 * MILLION) + 1;
                    Bounties.raise(loser, by);
                    raised += by;
                }
                boolean cuffs = random.nextBoolean();
                winner.setItemInHand(InteractionHand.OFF_HAND, cuffs ? new ItemStack(Arrest.HANDCUFFS.get()) : ItemStack.EMPTY);
                heal(loser);
                if (helper != loser) loser.hurt(level.damageSources().playerAttack(helper), 1 + random.nextInt(15));
                down(loser, winner);
                if (loser == player) loser.setHealth(loser.getMaxHealth());
                if (random.nextInt(4) == 0) collect(winner);
            }
            all.forEach(each -> Claims.collect(each, Issuer.WORLD_GOVERNMENT));
            long made = total(all) - start;
            long bounties = all.stream().mapToLong(each -> Bounties.threat(level.getServer(), each.getUUID())).sum();
            check("100 random defeats made " + made + " Belly out of bounties for " + bounties, made > 0 && made <= bounties && bounties == raised);
            all.forEach(each -> each.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY));
        });
        then(5, () -> onClient(() -> {
            // Qualche volta ha perso anche lui: è già in piedi, resta da chiudere la schermata della morte.
            Minecraft.getInstance().setScreen(null);
        }));
        then(20, this::stand);
    }

    private static long total(List<ServerPlayer> all) {
        return all.stream().mapToLong(Wallet::of).sum();
    }

    private void planFlush() {
        then(5, () -> {
            for (int i = 0; i < 1000; i++) {
                var someone = new FakePlayer(level, new GameProfile(UUID.nameUUIDFromBytes(("wanted" + i).getBytes()), "Wanted" + i));
                Bounties.raise(someone, MILLION);
            }
            // Il primo giro scrive anche tutto il resto che aspettava: si misura quello dopo.
            WorldData.flush(level.getServer());
            double worst = 0;
            for (int i = 0; i < 10; i++) {
                Bounties.raise(third, 1);
                long from = System.nanoTime();
                WorldData.flush(level.getServer());
                worst = Math.max(worst, (System.nanoTime() - from) / 1e6);
            }
            check("writing 1000 wanted takes at most %.1f ms".formatted(worst), worst < 50);
        });
    }

    private void planCrash() {
        then(5, () -> {
            command("fazione Dev1 nessuna");
            command("soldi Dev1 0");
            command("taglia Dev1 0");
            command("taglia Rival 0");
            level.getServer().saveEverything(true, true, true);
        });
        then(5, () -> {
            wanted(rival, 30);
            hold(true);
            down(rival, player);
            hold(false);
            collect(player);
            check("paid: " + Wallet.of(player), Wallet.of(player) == 30 * MILLION);
            try {
                var file = level.getServer().getWorldPath(LevelResource.ROOT).resolve("data/crazypiece_wanted.dat");
                var saved = NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap()).getCompound("data").getCompound("value");
                boolean known = saved.getList("wanted", 10).stream().map(CompoundTag.class::cast)
                        .anyMatch(each -> each.getCompound("profile").getString("name").equals("Rival") && each.getLong("paid") == 30 * MILLION);
                var claim = saved.getList("claims", 10).getCompound(saved.getList("claims", 10).size() - 1);
                check("the disk already knows it is paid", known && claim.getLong("amount") == 30 * MILLION);
                check("the same number is refused", !Wallet.collect(player, claim.getLong("number"), claim.getLong("amount")) && Wallet.of(player) == 30 * MILLION);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            crash();
        });
    }

    /** Dopo il crash: il mondo sa della cattura, il giocatore è quello di prima del pagamento. */
    @Override
    void planSecondRun() {
        then(5, () -> {
            check("the player is older than the world", Wallet.of(player) == 0 && Claims.waiting(player, Issuer.WORLD_GOVERNMENT) == 30 * MILLION);
            collect(player);
            check("so the bounty can still be collected", Wallet.of(player) == 30 * MILLION);
            collect(player);
            check("once", Wallet.of(player) == 30 * MILLION);
            rival = rival("Rival", 3);
            down(rival, player);
            check("and that bounty stays paid", Claims.waiting(player, Issuer.WORLD_GOVERNMENT) == 0);
            leave(rival);
        });
        then(5, this::finish);
    }

    // ---- aiuti

    private void collect() {
        then(3, () -> onClient(() -> PacketDistributor.sendToServer(new Speak(office.getId(), "collect"))));
        then(3, () -> onClient(() -> Minecraft.getInstance().setScreen(null)));
    }

    private static void collect(ServerPlayer hunter) {
        Claims.collect(hunter, Issuer.WORLD_GOVERNMENT);
    }

    /** Ricomincia da capo la sua taglia. */
    private void wanted(FakePlayer who, long millions) {
        command("taglia " + who.getGameProfile().getName() + " 0");
        wantedAs(who, millions);
    }

    private void wantedAs(FakePlayer who, long millions) {
        Bounties.raise(who, millions * MILLION);
        heal(who);
    }

    private void hold(boolean cuffs) {
        player.setItemInHand(InteractionHand.OFF_HAND, cuffs ? new ItemStack(Arrest.HANDCUFFS.get()) : ItemStack.EMPTY);
    }

    private static void heal(ServerPlayer who) {
        who.setHealth(who.getMaxHealth());
        who.invulnerableTime = 0;
    }

    private void down(ServerPlayer loser, ServerPlayer winner) {
        loser.invulnerableTime = 0;
        loser.hurt(level.damageSources().playerAttack(winner), 10_000);
        if (loser instanceof FakePlayer && loser.getHealth() <= 0) heal(loser);
    }
}
