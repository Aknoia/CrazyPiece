package crazypiece.dev;

import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.level.block.Blocks;
import crazypiece.combat.Blows;
import net.minecraft.client.CameraType;
import crazypiece.fruit.DevilFruit;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.neoforge.common.util.FakePlayer;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.effect.MobEffects;
import crazypiece.move.MoveUse;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.phys.Vec3;

/** Prove del Sube Sube no Mi, con {@code gradlew runCheckSube}. Quelle uguali per ogni frutto sono in {@link FruitChecks}. */
final class SubeChecks extends BodyChecks {
    private Arrow arrow;
    private FakePlayer rival;

    SubeChecks() {
        super(DevilFruit.SUBE);
    }

    @Override
    void planMoves() {
        clearGround();
        part(this::planSkin, "skin");
        part(this::planArrow, "arrow");
        part(this::planGrip, "grip", "tail_grip");
        part(this::planSlide, "slide", "sube_spur");
        part(this::planSlope, "slope", "sube_spur");
        view("scivola_dietro", CameraType.THIRD_PERSON_BACK, 12, () -> {
            fresh();
            use("sube_spur");
        });
        then(1, this::fresh);
    }

    private void planSkin() {
        then(25, () -> {
            fresh();
            target = tough(2);
            check("a sword slides off", !hit(blow(target, Items.IRON_SWORD)));
            check("a punch slides off", !hit(blow(target, Items.AIR)));
            check("an arrow does nothing", !hit(arrow(target)));
            check("a rubber fist slides off", !hit(source("gomu_blow", target)));
            check("fire burns", hit(fire()));
            check("lightning hurts", hit(source("goro_lightning", target)));
            check("an explosion hurts", hit(level.damageSources().explosion(target, target)));
            check("Armament passes whole: " + taken(hakiPunch(target), 4), near(taken(hakiPunch(target), 4), 4));
        });
    }

    private void planArrow() {
        then(5, () -> {
            fresh();
            target = tough(-3);
            target.moveTo(target.getX() + 2.5, target.getY(), target.getZ());
        });
        sideCamera(5, 0);
        shot("freccia_devia", 5, () -> arrow = shoot(EntityType.ARROW, new Vec3(0.1, 2.2, 6), new Vec3(0, 0, -1.5)), 10);
        then(1, () -> {
            Vec3 speed = arrow.getDeltaMovement();
            check("the arrow goes on, turned: " + speed + " at " + arrow.position().subtract(player.position()),
                    arrow.isAlive() && Math.abs(arrow.getX() - player.getX()) > 0.8 && arrow.getZ() < player.getZ());
            check("she is not hurt", player.getHealth() == player.getMaxHealth());
            arrow.discard();
        });
    }

    private void planGrip() {
        then(5, () -> {
            fresh();
            rival = rival(DevilFruit.LEOPARD, 2);
            Forms.set(rival, Form.LEOPARD_HYBRID);
            rival.moveTo(player.getX(), player.getY(), player.getZ() + 2, 180, 0);
            rival.setYHeadRot(180);
            check("a tail cannot hold her", !Blows.canHold(rival, player));
            MoveUse.press(rival, move("tail_grip"));
        });
        then(12, () -> {
            check("so she is not pinned", !player.hasEffect(MobEffects.MOVEMENT_SLOWDOWN));
            MoveUse.release(rival);
            leave(rival);
        });
    }

    private void planSlide() {
        sideCamera(8, 4);
        then(5, () -> {
            fresh();
            player.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
            use("sube_spur");
            check("not with boots on", Forms.of(player) == Form.NONE);
            player.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
            forgetCooldowns();
            target = loose(6);
        });
        shot("scivolata", 5, () -> use("sube_spur"), 24);
        then(1, () -> {
            check("she runs the enemy over: " + lost(), lost() >= 5);
            check("and goes past it: " + (player.getZ() - FLOOR.getZ()), player.getZ() > FLOOR.getZ() + 6);
            player.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
        });
        then(4, () -> {
            check("boots stop her", Forms.of(player) == Form.NONE);
            player.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
            fresh();
            use("sube_spur");
        });
        then(8, () -> use("sube_spur"));
        then(4, () -> check("no brakes: she still coasts", Forms.of(player) == Form.SUBE_COAST && player.getKnownMovement().horizontalDistance() > 0.15));
        then(34, () -> check("after a second the ground holds her again: " + player.getKnownMovement().horizontalDistance(),
                Forms.of(player) == Form.NONE && player.getKnownMovement().horizontalDistance() < 0.05));
    }

    /** Una discesa di sedici gradini verso Z che cresce, poi la stessa in salita. */
    private void planSlope() {
        sideCamera(10, 8);
        then(1, this::fresh);
        then(5, () -> {
            for (int i = 0; i < 9; i++) fill(FLOOR.offset(-2, 1, i * 2 - 1), FLOOR.offset(2, 9 - i, i * 2), Blocks.STONE.defaultBlockState());
        });
        then(1, () -> player.teleportTo(level, FLOOR.getX() + 0.5, FLOOR.getY() + 10, FLOOR.getZ(), 0, 0));
        shot("discesa", 5, () -> use("sube_spur"), 18);
        then(1, () -> {
            remember((float) player.getKnownMovement().horizontalDistance());
            check("downhill she gains speed: " + remembered(), remembered() > 0.5);
            check("but not without end", remembered() < 1.4);
        });
        then(10, () -> {
            fresh();
            // Con le scale davanti a ogni gradino si può salire anche senza saltare.
            var stairs = Blocks.STONE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH);
            for (int i = 0; i < 9; i++) fill(FLOOR.offset(-2, 9 - i, i * 2 + 1), FLOOR.offset(2, 9 - i, i * 2 + 1), stairs);
            player.teleportTo(level, FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() + 22.5, 180, 0);
        });
        then(5, () -> use("sube_spur"));
        then(20, () -> remember((float) player.getKnownMovement().horizontalDistance()));
        then(20, () -> {
            check("uphill she loses it: " + player.getKnownMovement().horizontalDistance() + " at " + player.position() + " " + Forms.of(player) + ", was " + remembered(),
                    player.getY() > FLOOR.getY() + 1.4 && player.getKnownMovement().horizontalDistance() < remembered() * 0.8);
            fresh();
            noWall();
        });
    }
}
