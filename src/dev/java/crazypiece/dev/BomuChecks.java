package crazypiece.dev;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.client.CameraType;
import crazypiece.fruit.DevilFruit;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.util.FakePlayer;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.effect.MobEffects;
import crazypiece.move.Move;
import crazypiece.move.MoveUse;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.phys.Vec3;

import java.util.function.Predicate;

/** Prove del Bomu Bomu no Mi, con {@code gradlew runCheckBomu}. Quelle uguali per ogni frutto sono in {@link FruitChecks}. */
final class BomuChecks extends BodyChecks {
    private Entity food;
    private long blocks;

    BomuChecks() {
        super(DevilFruit.BOMU);
    }

    @Override
    void beforeShot(Move move) {
        fresh();
        switch (move.name()) {
            case "kicky_bomb", "zenshin_kibaku", "blast_fists" -> target = tough(2);
            case "swallow_blast" -> tnt(3);
            default -> target = tough(9);
        }
    }

    private void tnt(int distance) {
        food = new PrimedTnt(level, FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() + 0.5 + distance, null);
        level.addFreshEntity(food);
    }

    private long countBlocks() {
        long[] sum = {0};
        BlockPos.betweenClosed(FLOOR.offset(-12, 0, -8), FLOOR.offset(12, 6, 30)).forEach(pos -> sum[0] = sum[0] * 31 + level.getBlockState(pos).hashCode());
        return sum[0];
    }

    @Override
    void planMoves() {
        clearGround();
        against(DevilFruit.BOMU, 6, "nose_fancy_cannon", 1, 14, rival -> {}, "a bomb does not hurt a bomb", lost -> lost == 0);
        against(DevilFruit.KIRO, 6, "nose_fancy_cannon", 1, 14, rival -> {}, "but it hurts the others", lost -> lost > 2);
        against(DevilFruit.SUBE, 2, "zenshin_kibaku", 1, 30, rival -> {}, "nobody hugs who slides", lost -> lost == 0);
        part(this::planOthersShell, "others_shell", "swallow_blast");
        then(1, () -> {
            wall(Blocks.GLASS, 20, 1);
            blocks = countBlocks();
        });
        part(this::planBody, "body");
        part(this::planCannon, "cannon", "nose_fancy_cannon", "nose_fancy_double");
        part(this::planKick, "kick", "kicky_bomb");
        part(this::planBreath, "breath", "breeze_breath_bomb");
        part(this::planHug, "hug", "zenshin_kibaku");
        part(this::planSwallow, "swallow", "swallow_blast");
        part(this::planFists, "fists", "blast_fists");
        then(5, () -> {
            check("no block has changed", countBlocks() == blocks);
            noWall();
        });
        view("rivoltella_prima_persona", CameraType.FIRST_PERSON, 14, () -> {
            fresh();
            MoveUse.press(player, move("breeze_breath_bomb"));
        });
        then(1, () -> {
            MoveUse.release(player);
            fresh();
        });
    }

    private void othersShell(boolean swallow, String what, Predicate<Float> right) {
        FakePlayer[] rival = {null};
        then(25, () -> {
            fresh();
            target = tough(-2);
            rival[0] = facing(rival(DevilFruit.BOMU, 4));
            MoveUse.press(rival[0], move("nose_fancy_cannon"));
            if (swallow) use("swallow_blast");
        });
        then(14, () -> {
            check(what + ": " + lost(), right.test(lost()));
            leave(rival[0]);
        });
    }

    private void planOthersShell() {
        // Chi sta alle spalle dice se il colpo di un altro è scoppiato davvero.
        othersShell(false, "his shell bursts on a bomb and hurts who is near", lost -> lost > 1);
        othersShell(true, "swallowed, it hurts nobody", lost -> lost == 0);
    }

    private void planBody() {
        then(25, () -> {
            fresh();
            target = tough(2);
            check("an explosion does nothing", !hit(level.damageSources().explosion(target, target)));
            check("fire burns", hit(fire()));
            level.explode(null, player.getX(), player.getY(), player.getZ() + 1, 3, Level.ExplosionInteraction.NONE);
            check("nor does it move him: " + player.getDeltaMovement() + ", " + player.getHealth() + " of " + player.getMaxHealth(), player.getDeltaMovement().horizontalDistance() < 0.01 && player.getHealth() == player.getMaxHealth() - 4);
            fresh();
            target = tough(2);
            player.attack(target);
        });
        then(4, () -> {
            check("his fist explodes: " + lost(), lost() >= 3.5);
            remember(lost());
            player.attack(target);
        });
        then(4, () -> check("not twice in a second: " + (lost() - remembered()), lost() - remembered() < 2));
    }

    private void planFists() {
        sideCamera(5, 2);
        then(5, () -> {
            fresh();
            target = tough(2);
            hold(player, Items.IRON_SWORD);
        });
        then(20, () -> player.attack(target));
        then(6, () -> {
            remember(lost());
            target.setHealth(TOUGH);
        });
        shot("pugni_accesi", 1, () -> use("blast_fists"), 14);
        shot("spada_esplosiva", 6, () -> player.attack(target), 18);
        then(1, () -> {
            check("the sword explodes and hurts more: " + lost() + " instead of " + remembered(), lost() >= remembered() + 6);
            target.setHealth(TOUGH);
            hold(player, Items.AIR);
        });
        shot("pugno_esplosivo", 12, () -> player.attack(target), 14);
        then(1, () -> {
            check("so does the fist: " + lost(), lost() >= 7);
            target.setHealth(TOUGH);
            hold(player, Items.IRON_SHOVEL);
        });
        then(24, () -> player.attack(target));
        then(6, () -> check("a shovel does not: " + lost(), lost() < 8 && Forms.of(player) == Form.BOMU_FISTS));
        then(180, () -> {
            check("after twelve seconds it is over", Forms.of(player) == Form.NONE);
            fresh();
        });
    }

    private void planCannon() {
        sideCamera(9, 5);
        then(5, () -> {
            fresh();
            target = tough(9);
        });
        shot("cannone", 5, () -> use("nose_fancy_cannon"), 20);
        then(1, () -> {
            check("the cannon hurts: " + lost(), lost() >= 5);
            fresh();
            target = loose(9);
        });
        shot("doppio", 5, () -> use("nose_fancy_double"), 28);
        then(1, () -> check("both blasts land: " + lost(), lost() >= 11));
    }

    private void planKick() {
        sideCamera(6, 3);
        then(5, () -> {
            fresh();
            target = loose(2);
        });
        shot("calcio", 5, () -> use("kicky_bomb"), 18);
        then(1, () -> {
            check("the kick hurts: " + lost(), lost() >= 5);
            check("and throws far: " + target.distanceTo(player), target.distanceTo(player) > 6);
        });
    }

    private void planBreath() {
        sideCamera(9, 5);
        then(5, () -> {
            fresh();
            target = tough(10);
        });
        shot("rivoltella", 5, () -> MoveUse.press(player, move("breeze_breath_bomb")), 40);
        then(40, () -> {
            check("six shots: " + lost(), lost() >= 18);
            MoveUse.release(player);
        });
    }

    private void planHug() {
        sideCamera(8, 1);
        then(5, () -> {
            fresh();
            target = tough(2);
        });
        shot("abbraccio", 5, () -> use("zenshin_kibaku"), 40);
        then(1, () -> {
            check("the biggest blast: " + lost(), lost() >= 18);
            check("he feels nothing", player.getHealth() == player.getMaxHealth());
            fresh();
            target = tough(2);
            use("zenshin_kibaku");
        });
        then(8, () -> {
            check("held while the fuse burns", target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN));
            hit(blow(target, Items.IRON_SWORD));
        });
        then(24, () -> check("a blow frees it and there is no blast: " + lost(), lost() == 0));
    }

    private void planSwallow() {
        then(5, () -> {
            fresh();
            use("swallow_blast");
            forgetCooldowns();
            target = tough(4);
            tnt(3);
        });
        then(3, () -> {
            use("swallow_blast");
            check("the TNT is gone", food.isRemoved());
        });
        then(24, () -> {
            check("nobody is hurt", lost() == 0 && player.getHealth() == player.getMaxHealth());
            fresh();
            food = shoot(EntityType.SMALL_FIREBALL, new Vec3(0, 1.5, 3), Vec3.ZERO);
            use("swallow_blast");
            check("a blaze's fire is a trap: " + player.getHealth(), food.isRemoved() && player.getHealth() < player.getMaxHealth() && player.isOnFire());
            player.clearFire();
        });
    }
}
