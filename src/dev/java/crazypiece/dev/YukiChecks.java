package crazypiece.dev;

import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.client.CameraType;
import crazypiece.fruit.DevilFruit;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.util.FakePlayer;
import crazypiece.combat.Grip;
import crazypiece.combat.Haze;
import crazypiece.combat.Heat;
import crazypiece.combat.Helpless;
import net.minecraft.world.effect.MobEffectInstance;
import crazypiece.move.Move;
import crazypiece.move.MoveUse;
import net.minecraft.world.entity.projectile.Projectile;
import crazypiece.fruit.yuki.Snow;
import crazypiece.combat.Unconscious;
import net.minecraft.world.phys.Vec3;
import crazypiece.combat.Zone;

/** Prove del Yuki Yuki no Mi, con {@code gradlew runCheckYuki}. Quelle uguali per ogni frutto sono in {@link FruitChecks}. */
final class YukiChecks extends BodyChecks {
    private static final BlockPos LEFT = FLOOR.offset(0, 1, 20);
    private FakePlayer rival;

    YukiChecks() {
        super(DevilFruit.YUKI, true);
    }

    @Override
    void beforeShot(Move move) {
        noWall();
        fresh();
        target = move.name().equals("snow_embrace") ? tough(2) : tough(6);
        if (move.name().equals("tabira_yuki")) target.moveTo(FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() + 3.5);
    }

    @Override
    void planMoves() {
        clearGround();
        against(DevilFruit.SUBE, 2, "snow_embrace", 20, 1, other -> rival = other, "no embrace holds who slides", lost -> !Grip.isHeld(rival));
        part(this::planHeat, "heat");
        part(this::planBlizzard, "blizzard", "fubuki");
        part(this::planRabbits, "rabbits", "yuki_rabi");
        part(this::planShell, "shell", "kamakura");
        part(this::planIgloo, "igloo", "kamakura_jussoushi");
        part(this::planWall, "wall", "yuki_gaki");
        part(this::planEmbrace, "embrace", "snow_embrace");
        part(this::planBite, "bite", "mannen_yuki", "tabira_yuki");
        view("tormenta_da_dentro", CameraType.FIRST_PERSON, 30, () -> {
            fresh();
            target = tough(5);
            player.addEffect(new MobEffectInstance(Haze.SNOW, 60, 0, false, false));
            use("fubuki");
        });
        view("tormenta_per_lei", CameraType.FIRST_PERSON, 40, () -> {
            fresh();
            target = tough(5);
            use("fubuki");
        });
        // Resta nel mondo salvato: il secondo avvio guarda se si scioglie.
        then(5, () -> {
            noWall();
            fresh();
            Snow.BLOCK.get();
            level.setBlock(LEFT, Snow.BLOCK.get().defaultBlockState(), 2);
            level.scheduleTick(LEFT, Snow.BLOCK.get(), 60);
        });
    }

    @Override
    void planAfterRestart() {
        then(70, () -> check("snow melts even after a restart", level.getBlockState(LEFT).isAir()));
    }

    private int snow() {
        int count = 0;
        for (BlockPos pos : BlockPos.betweenClosed(FLOOR.offset(-10, 0, -10), FLOOR.offset(10, 8, 24))) if (level.getBlockState(pos).is(Snow.BLOCK)) count++;
        return count;
    }

    private void planHeat() {
        then(5, () -> {
            fresh();
            check("heat hurts snow", hit(fire()));
            check("cold does not", !hit(level.damageSources().freeze()));
        });
    }

    private void planBlizzard() {
        then(5, () -> {
            fresh();
            rival = rival(DevilFruit.GOMU, 5);
            target = loose(8);
            target.setTarget(player);
            use("fubuki");
        });
        then(12, () -> {
            check("others see little", rival.hasEffect(Haze.SNOW));
            check("she does not", !player.hasEffect(Haze.SNOW));
            check("and vanishes in it", player.isInvisible());
            check("a mob loses her", target.getTarget() != player);
        });
        then(215, () -> {
            check("the blizzard ends", Zone.touching(Zone.class, level, player.getBoundingBox().inflate(20)).isEmpty() && !player.isInvisible());
            leave(rival);
            fresh();
        });
    }

    private void planRabbits() {
        sideCamera(10, 6);
        then(5, () -> {
            fresh();
            target = tough(12);
        });
        shot("conigli", 5, () -> use("yuki_rabi"), 26);
        then(1, () -> {
            check("the rabbits hit hard: " + lost(), lost() >= 9);
            check("and freeze nobody", !Helpless.is(target));
            fresh();
        });
    }

    private void planShell() {
        sideCamera(8, 2);
        then(5, this::fresh);
        shot("guscio", 5, () -> use("kamakura"), 12);
        then(1, () -> {
            check("a shell of snow: " + snow(), snow() > 12);
            target = spawn(8);
            player.setHealth(player.getMaxHealth());
            shoot(EntityType.ARROW, new Vec3(0, 1.8, 7), new Vec3(0, 0, -1.6));
        });
        then(12, () -> {
            check("it stops arrows", level.getEntitiesOfClass(Projectile.class, player.getBoundingBox().inflate(1.2)).isEmpty());
            Heat.spread(level, player.getBoundingBox().inflate(4));
        });
        then(2, () -> check("fire melts it: " + snow(), snow() == 0));
        then(1, () -> {
            fresh();
            use("kamakura");
        });
        then(115, () -> check("by itself it crumbles: " + snow(), snow() == 0));
    }

    private void planIgloo() {
        sideCamera(12, 7);
        then(5, () -> {
            fresh();
            target = tough(7);
        });
        shot("igloo_carica", 5, () -> MoveUse.press(player, move("kamakura_jussoushi")), 34);
        shot("igloo", 1, () -> MoveUse.release(player), 20);
        then(1, () -> {
            BlockPos in = target.blockPosition();
            boolean closed = true;
            for (Direction way : Direction.Plane.HORIZONTAL) closed &= level.getBlockState(in.relative(way, 3)).is(Snow.BLOCK);
            check("closed on every side", closed && level.getBlockState(in.above(3)).is(Snow.BLOCK));
            check("the floor is as it was", level.getBlockState(in.below()).is(Blocks.STONE));
            check("there is room inside", level.getBlockState(in).isAir() && level.getBlockState(in.above()).isAir());
            noWall();
            fresh();
        });
    }

    private void planWall() {
        sideCamera(13, 6);
        then(5, this::fresh);
        shot("muro", 5, () -> use("yuki_gaki"), 24);
        then(1, () -> {
            check("a wide wall: " + snow(), snow() >= 45);
            rival = rival(DevilFruit.GOMU, 2);
            BlockPos wall = BlockPos.betweenClosedStream(FLOOR.offset(0, 1, 0), FLOOR.offset(0, 1, 16)).filter(pos -> level.getBlockState(pos).is(Snow.BLOCK))
                    .map(BlockPos::immutable).findFirst().orElse(FLOOR);
            AABB inside = new AABB(wall).deflate(0.2);
            check("she walks through it", level.noCollision(player, inside));
            check("others do not", !level.noCollision(rival, inside));
            leave(rival);
            noWall();
            fresh();
        });
    }

    private void planEmbrace() {
        sideCamera(5, 1);
        then(5, () -> {
            fresh();
            target = tough(2);
        });
        shot("abbraccio", 5, () -> MoveUse.press(player, move("snow_embrace")), 44);
        then(1, () -> check("held, not asleep yet", Grip.isHeld(target) && !Unconscious.is(target)));
        then(16, () -> {
            check("then the cold puts it to sleep", Unconscious.is(target));
            MoveUse.release(player);
            fresh();
            target = tough(2);
            MoveUse.press(player, move("snow_embrace"));
        });
        then(20, () -> hit(hakiPunch(target)));
        then(3, () -> {
            check("a blow ends the embrace", !Grip.isHeld(target) && !MoveUse.isUsing(player, move("snow_embrace")));
            fresh();
        });
    }

    private void planBite() {
        sideCamera(8, 4);
        then(5, () -> {
            fresh();
            target = tough(7);
        });
        shot("mostro_carica", 5, () -> MoveUse.press(player, move("mannen_yuki")), 20);
        shot("mostro", 1, () -> MoveUse.release(player), 16);
        then(1, () -> {
            check("the monster bites: " + lost(), lost() > 12);
            check("and does not let go at once", Grip.isHeld(target));
            fresh();
            target = tough(3);
        });
        shot("lama", 5, () -> use("tabira_yuki"), 12);
        then(1, () -> {
            check("the frozen blade cuts: " + lost(), lost() > 6);
            fresh();
        });
    }
}
