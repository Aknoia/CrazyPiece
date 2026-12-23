package crazypiece.dev;

import crazypiece.bounty.Arrest;
import crazypiece.bounty.Claims;
import crazypiece.bounty.Issuer;
import crazypiece.faction.Faction;
import crazypiece.faction.Factions;
import crazypiece.faction.Membership;
import crazypiece.faction.PublicFace;
import crazypiece.faction.Rank;
import crazypiece.faction.Relations;
import crazypiece.faction.Stance;
import crazypiece.level.Levels;
import crazypiece.fruit.DevilFruit;
import crazypiece.money.Wallet;
import crazypiece.people.Fighter;
import crazypiece.people.Fighter.Kind;
import crazypiece.people.Job;
import crazypiece.people.Patrols;
import crazypiece.people.People;
import crazypiece.people.Resident;
import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Prove dei combattenti, delle relazioni e di che cosa cambia con la taglia, con {@code gradlew runCheckFighters}. */
final class FighterChecks extends Checks {
    /** Mezzo lato del prato dove arrivano le pattuglie. */
    private static final int FIELD = 48;

    private Fighter fighter;
    private Villager villager;

    @Override
    void planFirstRun() {
        then(1, () -> {
            prepare("wallet", "membership", "public_face", "own_bounty", "experience");
            level.getGameRules().getRule(GameRules.RULE_KEEPINVENTORY).set(true, level.getServer());
            level.getServer().setDifficulty(Difficulty.NORMAL, true);
            command("taglia Dev1 0");
            command("fazione Dev1 nessuna");
            clear();
            fill(FLOOR.offset(-FIELD, 0, -FIELD), FLOOR.offset(FIELD, 0, FIELD), Blocks.STONE.defaultBlockState());
        });
        planTable();
        planTargets();
        planPrey();
        planPatrols();
        planConsequences();
        planPhotos();
        then(2, () -> {
            clear();
            command("taglia Dev1 0");
            command("fazione Dev1 nessuna");
        });
        then(5, this::finish);
    }

    /** Copiata dal progetto a mano: qui sta come la legge una persona, là come la calcola il codice. */
    private void planTable() {
        then(1, () -> {
            var sides = new Faction[]{null, Faction.PIRATES, Faction.MARINES, Faction.REVOLUTIONARIES, Faction.BOUNTY_HUNTERS, Faction.CELESTIAL_DRAGONS};
            String[] table = {"nnnnnn", "nnenee", "neaena", "nneane", "nennnn", "neaena"};
            var wrong = new ArrayList<String>();
            for (int i = 0; i < sides.length; i++) {
                for (int j = 0; j < sides.length; j++) {
                    // La metà sotto si legge dall'altra parte.
                    char sign = table[Math.min(i, j)].charAt(Math.max(i, j));
                    Stance expected = sign == 'a' ? Stance.ALLY : sign == 'e' ? Stance.ENEMY : Stance.NEUTRAL;
                    if (Relations.between(sides[i], sides[j]) != expected) wrong.add(sides[i] + "-" + sides[j]);
                }
            }
            check("the 21 pairs, both ways: " + wrong, wrong.isEmpty());
        });
    }

    private void planTargets() {
        target("a marine ignores a civilian", () -> {}, false);
        target("and a hidden revolutionary", () -> Factions.setRank(player, Rank.SYMPATHIZER), false);
        then(1, () -> Factions.expose(player));
        then(45, () -> check("but attacks him as soon as he is found out", fighter.getTarget() == player));
        target("a marine attacks a pirate", () -> Factions.setRank(player, Rank.ROOKIE), true);
        target("and not a marine", () -> Factions.setRank(player, Rank.RECRUIT), false);
        target("a wanted civilian is attacked", () -> command("taglia Dev1 1000000"), true);
        then(1, () -> {
            clear();
            command("taglia Dev1 0");
            fighter = place(Kind.PIRATE, 4);
            var marine = place(Kind.MARINE_SOLDIER, 7);
            marine.setNoAi(true);
        });
        until(200, () -> fighter.getTarget() != null);
        then(1, () -> check("a pirate of the game fights the marines of the game", fighter.getTarget() instanceof Fighter marine && marine.kind() == Kind.MARINE_SOLDIER));
        // Con il fucile: si aspetta che un colpo arrivi.
        then(1, () -> {
            clear();
            Factions.setRank(player, Rank.ROOKIE);
            // Un corpo di fuoco lascerebbe passare la palla.
            DevilFruit.removeFrom(player);
            fighter = place(Kind.MARINE_SOLDIER, 9);
            fighter.setItemSlot(EquipmentSlot.MAINHAND, People.RIFLE.toStack());
            player.setHealth(player.getMaxHealth());
        });
        until(400, () -> player.getHealth() < player.getMaxHealth());
        then(1, () -> check("a rifle hits from afar: " + player.getHealth(), player.getHealth() < player.getMaxHealth() && fighter.distanceTo(player) > 4));
        then(1, () -> {
            clear();
            player.setHealth(player.getMaxHealth());
        });
    }

    private void target(String what, Runnable become, boolean attacks) {
        then(1, () -> {
            clear();
            command("fazione Dev1 nessuna");
            command("taglia Dev1 0");
            become.run();
            fighter = place(Kind.MARINE_SOLDIER, 8);
        });
        then(45, () -> check(what, (fighter.getTarget() == player) == attacks));
    }

    private void planPrey() {
        then(1, () -> {
            clear();
            command("fazione Dev1 nessuna");
            command("taglia Dev1 0");
            command("soldi Dev1 0");
            Claims.collect(player, Issuer.WORLD_GOVERNMENT);
            command("soldi Dev1 0");
            check("a soldier is worth 10, an officer 40", Levels.worth(place(Kind.MARINE_SOLDIER, 5)) == 10 && Levels.worth(place(Kind.MARINE_OFFICER, 5)) == 40);
            clear();
            fell(200_000);
            check("a wanted pirate, dead: 70% waits at the office: " + Claims.waiting(player, Issuer.WORLD_GOVERNMENT), Claims.waiting(player, Issuer.WORLD_GOVERNMENT) == 140_000);
            player.setItemInHand(InteractionHand.OFF_HAND, Arrest.HANDCUFFS.toStack());
            Fighter caught = fell(300_000);
            check("alive: all of it, and he is gone", Claims.waiting(player, Issuer.WORLD_GOVERNMENT) == 440_000 && caught.isRemoved());
            player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            fell(0);
            check("a pirate nobody wants pays no bounty", Claims.waiting(player, Issuer.WORLD_GOVERNMENT) == 440_000);
            command("soldi Dev1 0");
            Claims.collect(player, Issuer.WORLD_GOVERNMENT);
            check("and the office pays: " + Wallet.of(player), Wallet.of(player) == 440_000 && Claims.waiting(player, Issuer.WORLD_GOVERNMENT) == 0);
            var bullet = People.BULLET.get().create(level);
            check("what they shoot is a projectile", bullet != null);
        });
    }

    private Fighter fell(long bounty) {
        Fighter prey = place(Kind.PIRATE, 3);
        prey.setBounty(bounty);
        prey.hurt(level.damageSources().playerAttack(player), 1000);
        return prey;
    }

    private void planPatrols() {
        then(1, () -> {
            clear();
            int sent = 0;
            double nearest = Double.MAX_VALUE;
            for (int i = 0; i < 25; i++) {
                sent += Patrols.send(level, player, Faction.MARINES);
                for (Fighter each : Patrols.around(level, player)) nearest = Math.min(nearest, each.distanceTo(player));
                if (i < 24) clear();
            }
            check("twenty-five patrols came: " + sent, sent >= 60);
            check("never closer than 24 blocks: " + nearest, nearest >= Patrols.NEAREST);
            for (int i = 0; i < 5; i++) Patrols.send(level, player, Faction.PIRATES);
            check("never more than eight: " + Patrols.around(level, player).size(), Patrols.around(level, player).size() == Patrols.MOST);
            clear();
            level.getServer().setDifficulty(Difficulty.PEACEFUL, true);
            check("nobody comes in peaceful", Patrols.send(level, player, Faction.MARINES) == 0);
            level.getServer().setDifficulty(Difficulty.NORMAL, true);
        });
    }

    private void planConsequences() {
        then(1, () -> {
            check("below ten million there is no officer", patrols(9_999_999).stream().noneMatch(patrol -> patrol.contains(Kind.MARINE_OFFICER)));
            check("from ten million there is one", patrols(10_000_000).stream().allMatch(patrol -> patrol.stream().filter(Kind.MARINE_OFFICER::equals).count() == 1));
            check("three to five below a hundred million", patrols(99_999_999).stream().allMatch(patrol -> patrol.size() >= 3 && patrol.size() <= 5));
            check("twice as many above", patrols(100_000_000).stream().allMatch(patrol -> patrol.size() >= 6 && patrol.size() <= 8));
            command("taglia Dev1 49999999");
            check("no hunters below fifty million", !chosen().contains(Faction.BOUNTY_HUNTERS) && chosen().equals(List.of(Faction.MARINES)));
            command("taglia Dev1 50000000");
            check("they come from fifty million", chosen().contains(Faction.BOUNTY_HUNTERS));
        });
        then(1, () -> {
            var merchant = Resident.place(level, Job.MERCHANT, player.position().add(1.5, 0, 0), 0);
            long dear = cheapest(merchant);
            command("taglia Dev1 49999999");
            long below = cheapest(merchant);
            command("taglia Dev1 0");
            long fair = cheapest(merchant);
            check("a merchant asks a quarter more: " + fair + ", " + below + ", " + dear, below == fair && dear == fair + fair / 4);
            merchant.discard();
            var office = Resident.place(level, Job.MARINE_OFFICE, player.position().add(1.5, 0, 0), 0);
            Factions.setRank(player, Rank.ROOKIE);
            check("the office does not serve a pirate", Relations.isMarineEnemy(player));
            command("fazione Dev1 nessuna");
            check("but serves a civilian", !Relations.isMarineEnemy(player));
            office.discard();
        });
        fear("nobody runs from a civilian", 0, false);
        fear("nor from ninety-nine million", 99_999_999, false);
        fear("they run home from a hundred million", 100_000_000, true);
    }

    private static List<List<Kind>> patrols(long bounty) {
        var all = new ArrayList<List<Kind>>();
        for (int i = 0; i < 200; i++) all.add(Patrols.composition(Faction.MARINES, bounty, RandomSource.create(i)));
        return all;
    }

    private List<Faction> chosen() {
        var all = new ArrayList<Faction>();
        for (int i = 0; i < 200; i++) all.add(Patrols.choose(PublicFace.of(player), RandomSource.create(i)));
        return all.stream().distinct().sorted().toList();
    }

    private long cheapest(Resident merchant) {
        return People.goods(player, merchant).stream().filter(good -> good.price() > 0).mapToLong(good -> good.price()).min().orElseThrow();
    }

    private void fear(String what, long bounty, boolean runs) {
        then(1, () -> {
            command("taglia Dev1 " + bounty);
            villager = (Villager) spawn(EntityType.VILLAGER, 6);
        });
        then(45, () -> {
            check(what, villager.getBrain().hasMemoryValue(MemoryModuleType.HEARD_BELL_TIME) == runs);
            villager.discard();
        });
    }

    private void planPhotos() {
        then(2, () -> {
            clear();
            command("taglia Dev1 0");
            Kind[] kinds = {Kind.MARINE_SOLDIER, Kind.MARINE_SOLDIER, Kind.MARINE_OFFICER, Kind.PIRATE, Kind.PIRATE, Kind.BOUNTY_HUNTER};
            for (int i = 0; i < kinds.length; i++) {
                Fighter posed = Patrols.place(level, kinds[i], player.position().add(-3.5 + i * 1.4, 0, 4));
                posed.setNoAi(true);
                posed.setYRot(180);
                posed.yBodyRot = posed.yHeadRot = 180;
                posed.setItemSlot(EquipmentSlot.MAINHAND, i % 2 == 1 ? People.RIFLE.toStack() : new ItemStack(Items.IRON_SWORD));
                posed.setAggressive(i == 1);
            }
            camera(CameraType.FIRST_PERSON);
            player.connection.teleport(player.getX(), player.getY(), player.getZ(), 0, 5);
        });
        then(15, () -> record("combattenti"));
        then(4, () -> file("record", false));
        then(2, () -> Patrols.around(level, player).forEach(each -> {
            each.setYRot(0);
            each.yBodyRot = each.yHeadRot = 0;
        }));
        then(15, () -> record("combattenti_dietro"));
        then(4, () -> file("record", false));
    }

    @Override
    void planSecondRun() {
        then(5, () -> check("nothing is left over", Membership.of(player).rank().isEmpty() && PublicFace.of(player).bounty() == 0));
        then(5, this::finish);
    }

    private Fighter place(Kind kind, int distance) {
        Fighter placed = Patrols.place(level, kind, new Vec3(FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() + 0.5 + distance));
        placed.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        placed.setBounty(0);
        return placed;
    }

    private void clear() {
        BlockPos at = player.blockPosition();
        level.getEntitiesOfClass(LivingEntity.class, new AABB(at).inflate(100), each -> each instanceof Fighter || each instanceof Resident)
                .forEach(LivingEntity::discard);
    }
}
