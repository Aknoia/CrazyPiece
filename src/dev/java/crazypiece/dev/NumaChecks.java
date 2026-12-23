package crazypiece.dev;

import net.neoforged.neoforge.attachment.AttachmentType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import crazypiece.fruit.numa.Belly;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.client.CameraType;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import crazypiece.combat.Clinging;
import crazypiece.move.Cooldowns;
import crazypiece.CrazyPiece;
import crazypiece.fruit.DevilFruit;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.minecraft.world.level.GameType;
import crazypiece.combat.Haze;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import crazypiece.fruit.hie.MeltingIce;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Mob;
import crazypiece.move.Move;
import crazypiece.move.MoveUse;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import crazypiece.combat.Zone;

import java.util.List;

/** Prove del Numa Numa no Mi, con {@code gradlew runCheckNuma}. Quelle uguali per ogni frutto sono in {@link FruitChecks}. */
final class NumaChecks extends BodyChecks {
    private FakePlayer rival;

    NumaChecks() {
        super(DevilFruit.NUMA, true, "numa_store");
    }

    @Override
    void beforeShot(Move move) {
        clean();
        target = tough(EntityType.PILLAGER, move.name().equals("swamp_swallow") ? 2 : 6);
        if (move.name().equals("numa_gatling")) store(new ItemStack(Items.ARROW, 64));
    }

    private void clean() {
        onClient(() -> Minecraft.getInstance().setScreen(null));
        player.closeContainer();
        noWall();
        fill(FLOOR.offset(-8, 0, -8), FLOOR.offset(8, 0, 20), Blocks.STONE.defaultBlockState());
        for (Zone zone : Zone.touching(Zone.class, level, player.getBoundingBox().inflate(40))) zone.close();
        fresh();
    }

    @SuppressWarnings("unchecked")
    private AttachmentType<ItemContainerContents> data() {
        return (AttachmentType<ItemContainerContents>) NeoForgeRegistries.ATTACHMENT_TYPES.get(CrazyPiece.id("numa_store"));
    }

    private void store(ItemStack... items) {
        player.setData(data(), ItemContainerContents.fromItems(List.of(items)));
    }

    private int stored(Item item) {
        return player.getExistingData(data()).stream().flatMap(ItemContainerContents::nonEmptyStream).filter(stack -> stack.is(item)).mapToInt(ItemStack::getCount).sum();
    }

    private int carried(Item item) {
        return player.getInventory().countItem(item);
    }

    @Override
    void planMoves() {
        clearGround();
        part(this::planMeetings, "meetings");
        against(DevilFruit.SUBE, 2, "swamp_swallow", 10, 1, other -> rival = other, "who slides is not swallowed", lost -> !Belly.isInside(rival));
        part(this::planSwamp, "swamp", "bottomless_swamp");
        part(this::planBelly, "belly", "swamp_swallow");
        part(this::planSafe, "safe");
        part(this::planStore, "store", "swamp_store");
        part(this::planGatling, "gatling", "numa_gatling");
        part(this::planMask, "mask", "mud_mask");
        part(this::planBarrel, "barrel");
        view("deposito", CameraType.FIRST_PERSON, 12, () -> {
            clean();
            store(new ItemStack(Items.COOKED_BEEF, 32), new ItemStack(Items.ARROW, 64), new ItemStack(Items.IRON_NUGGET, 40));
            use("swamp_store");
        });
    }

    @Override
    void planBeforeLeaving() {
        then(5, () -> store(new ItemStack(Items.DIAMOND, 7)));
    }

    @Override
    void planAfterRestart() {
        then(1, () -> check("the store is saved: " + stored(Items.DIAMOND), stored(Items.DIAMOND) == 7));
    }

    private void planSwamp() {
        sideCamera(10, 6);
        Mob[] still = {null};
        then(5, () -> {
            clean();
            still[0] = tough(EntityType.PILLAGER, 8);
            target = tough(EntityType.PILLAGER, 6);
            MoveUse.press(player, move("bottomless_swamp"));
        });
        shot("palude", 34, () -> MoveUse.release(player), 20);
        for (int i = 0; i < 40; i++) {
            int step = i;
            then(1, () -> {
                if (!Belly.isInside(target)) target.moveTo(target.getX() + (step % 2 == 0 ? 0.1 : -0.1), target.getY(), target.getZ());
            });
        }
        then(1, () -> {
            check("who struggles ends inside", Belly.isInside(target));
            check("who stays still barely sinks: " + Clinging.SUNK.of(still[0]), !Belly.isInside(still[0]) && Clinging.SUNK.of(still[0]) < 50);
            still[0].discard();
            clean();
        });
        then(5, () -> {});
    }

    private void planBelly() {
        sideCamera(7, 3);
        then(5, () -> {
            clean();
            target = tough(EntityType.PILLAGER, 2);
        });
        shot("inghiotte", 5, () -> MoveUse.press(player, move("swamp_swallow")), 16);
        then(1, () -> {
            check("he is inside and cannot be seen", Belly.isInside(target) && target.isInvisible());
            float before = target.getHealth();
            target.invulnerableTime = 0;
            check("nobody reaches him there", !target.hurt(level.damageSources().generic(), 5) && target.getHealth() == before);
            player.moveTo(player.getX(), player.getY(), player.getZ() + 6);
        });
        then(5, () -> check("he goes where Caribou goes: " + target.distanceTo(player), target.distanceTo(player) < 1));
        shot("sputa", 1, () -> MoveUse.release(player), 14);
        then(1, () -> {
            check("then he is spat out: " + target.distanceTo(player), !Belly.isInside(target) && !target.isInvisible() && target.distanceTo(player) > 1.2);
            clean();
            rival = rival(DevilFruit.GOMU, 2);
            MoveUse.press(player, move("swamp_swallow"));
        });
        then(8, () -> check("a player too", Belly.isInside(rival)));
        then(60, () -> {
            check("but for three seconds at most", !Belly.isInside(rival));
            MoveUse.release(player);
            leave(rival);
            clean();
            var boss = tough(EntityType.WITHER, 2);
            target = boss;
            MoveUse.press(player, move("swamp_swallow"));
        });
        then(6, () -> {
            check("not a boss", !Belly.isInside(target));
            MoveUse.release(player);
            clean();
        });
    }

    /** Vicino a muri, lava e vuoto chi esce sta sempre in un posto buono. */
    private void planSafe() {
        swallowThen("next to walls", () -> {
            fill(FLOOR.offset(-1, 1, 1), FLOOR.offset(1, 3, 1), Blocks.STONE.defaultBlockState());
            fill(FLOOR.offset(-1, 1, -1), FLOOR.offset(-1, 3, 1), Blocks.STONE.defaultBlockState());
        }, () -> MoveUse.release(player));
        swallowThen("next to lava", () -> {
            fill(FLOOR.offset(-4, 0, 1), FLOOR.offset(4, 0, 6), Blocks.LAVA.defaultBlockState());
        }, () -> MoveUse.release(player));
        swallowThen("on a pillar over the void", () -> {
            fill(FLOOR.offset(-8, 0, -8), FLOOR.offset(8, 0, 20), Blocks.AIR.defaultBlockState());
            fill(FLOOR, FLOOR, Blocks.STONE.defaultBlockState());
        }, () -> MoveUse.release(player));
        swallowThen("when Caribou dies", () -> {}, () -> player.kill());
        then(30, this::respawn);
        then(60, this::clean);
    }

    private void swallowThen(String where, Runnable place, Runnable letGo) {
        then(5, () -> {
            clean();
            target = tough(EntityType.PILLAGER, 2);
            target.setNoAi(false);
            target.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);
            MoveUse.press(player, move("swamp_swallow"));
        });
        then(8, () -> {
            check("swallowed " + where, Belly.isInside(target));
            place.run();
        });
        then(3, letGo);
        then(20, () -> {
            BlockPos below = BlockPos.containing(target.getX(), target.getY() - 0.3, target.getZ());
            check("safe " + where + ": " + target.blockPosition().subtract(FLOOR), !Belly.isInside(target) && target.isAlive() && !target.isInWall()
                    && !target.isInLava() && !target.isOnFire() && target.getY() > FLOOR.getY() - 1 && (target.onGround() || !level.getBlockState(below).isAir()));
        });
    }

    private void planStore() {
        then(5, () -> {
            clean();
            player.getInventory().clearContent();
            store(new ItemStack(Items.COOKED_BEEF, 32));
            use("swamp_store");
        });
        then(5, () -> {
            check("the store opens", player.containerMenu instanceof ChestMenu);
            player.containerMenu.clicked(0, 0, ClickType.QUICK_MOVE, player);
            check("what goes out is no longer in: " + stored(Items.COOKED_BEEF) + ", " + carried(Items.COOKED_BEEF),
                    stored(Items.COOKED_BEEF) == 0 && carried(Items.COOKED_BEEF) == 32);
            player.getInventory().clearContent();
            player.getInventory().setItem(9, new ItemStack(Items.EMERALD, 5));
            player.containerMenu.clicked(27, 0, ClickType.QUICK_MOVE, player);
            check("what goes in is no longer out: " + stored(Items.EMERALD), stored(Items.EMERALD) == 5 && carried(Items.EMERALD) == 0);
            player.closeContainer();
            check("closing changes nothing", stored(Items.EMERALD) == 5);
            player.kill();
        });
        then(30, this::respawn);
        then(60, () -> {
            check("it survives death", stored(Items.EMERALD) == 5);
            DevilFruit.removeFrom(player);
        });
        then(5, () -> {
            check("without the fruit everything comes back: " + carried(Items.EMERALD), carried(Items.EMERALD) == 5 && stored(Items.EMERALD) == 0);
            player.getInventory().clearContent();
            eat(DevilFruit.NUMA);
        });
        then(60, this::clean);
    }

    private void planGatling() {
        sideCamera(14, 8);
        then(5, () -> {
            clean();
            player.setGameMode(GameType.SURVIVAL);
            store();
            target = tough(16);
            MoveUse.press(player, move("numa_gatling"));
        });
        then(14, () -> {
            check("without rounds it does not fire", !MoveUse.isUsing(player, move("numa_gatling")) && lost() == 0);
            MoveUse.release(player);
            forgetCooldowns();
            store(new ItemStack(Items.ARROW, 3));
        });
        shot("mitragliatrice", 1, () -> MoveUse.press(player, move("numa_gatling")), 30);
        then(20, () -> {
            check("three arrows, twelve shots: " + lost(), lost() > 10 && lost() < 22);
            check("and the store is empty", stored(Items.ARROW) == 0);
            MoveUse.release(player);
            clean();
        });
    }

    private void planMask() {
        sideCamera(7, 3);
        then(5, () -> {
            clean();
            target = tough(EntityType.PILLAGER, 5);
        });
        shot("maschera", 5, () -> use("mud_mask"), 40);
        then(1, () -> {
            check("no air: " + target.getAirSupply(), target.getAirSupply() < 50);
            check("and it chokes: " + lost(), lost() > 2);
            check("he cannot see", target.hasEffect(Haze.MUD));
            clean();
        });
    }

    private void planBarrel() {
        then(5, () -> {
            clean();
            fill(FLOOR.offset(-1, 1, -1), FLOOR.offset(1, 3, 1), Blocks.STONE.defaultBlockState());
            fill(FLOOR.offset(0, 1, 0), FLOOR.offset(0, 2, 0), Blocks.AIR.defaultBlockState());
            use("mud_mask");
            check("shut in a barrel he can do nothing", Cooldowns.left(player, move("mud_mask")) == 0);
            fill(FLOOR.offset(0, 1, 1), FLOOR.offset(0, 2, 1), Blocks.AIR.defaultBlockState());
            use("mud_mask");
            check("one way out is enough", Cooldowns.left(player, move("mud_mask")) > 0);
            clean();
        });
    }

    /** Gli incontri con gli altri frutti, con le loro mosse vere. */
    private void planMeetings() {
        then(5, () -> {
            clean();
            target = tough(EntityType.PILLAGER, 6);
            MoveUse.press(player, move("bottomless_swamp"));
        });
        then(34, () -> MoveUse.release(player));
        then(3, () -> {
            check("the swamp is open", !Zone.touching(Zone.class, level, player.getBoundingBox().inflate(40)).isEmpty());
            level.setBlockAndUpdate(FLOOR.offset(0, 1, 6), MeltingIce.BLOCK.get().defaultBlockState());
        });
        then(3, () -> {
            check("ice stops the swamp", Zone.touching(Zone.class, level, player.getBoundingBox().inflate(40)).isEmpty());
            level.setBlockAndUpdate(FLOOR.offset(0, 1, 6), Blocks.AIR.defaultBlockState());
            clean();
        });
    }
}
