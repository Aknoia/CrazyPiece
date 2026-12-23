package crazypiece.dev;

import net.minecraft.core.BlockPos;
import crazypiece.combat.Blows;
import net.minecraft.client.CameraType;
import crazypiece.fruit.DevilFruit;
import net.neoforged.neoforge.common.util.FakePlayer;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.combat.Hits;
import crazypiece.move.Move;
import crazypiece.move.MoveUse;
import net.minecraft.world.phys.Vec3;

/** Prove del Kiro Kiro no Mi, con {@code gradlew runCheckKiro}. Quelle uguali per ogni frutto sono in {@link FruitChecks}. */
final class KiroChecks extends BodyChecks {
    private long ground;

    KiroChecks() {
        super(DevilFruit.KIRO);
    }

    @Override
    void beforeShot(Move move) {
        fresh();
        switch (move.name()) {
            case "kilo_press" -> up(6);
            case "crescendo_stone" -> target = tough(2);
            case "kilo_guillotine" -> {
                target = tough(2);
                Blows.pin(target, 200);
            }
            default -> {}
        }
    }

    private void up(double height) {
        player.setNoGravity(false);
        player.teleportTo(level, FLOOR.getX() + 0.5, FLOOR.getY() + 1 + height, FLOOR.getZ() + 0.5, 0, 0);
    }

    private long countGround() {
        long[] sum = {0};
        BlockPos.betweenClosed(FLOOR.offset(-6, -1, -6), FLOOR.offset(6, 1, 6)).forEach(pos -> sum[0] = sum[0] * 31 + level.getBlockState(pos).hashCode());
        return sum[0];
    }

    @Override
    void planMoves() {
        clearGround();
        against(DevilFruit.GOMU, 1, "kilo_press", 1, 24, rival -> up(8), "weight does not hurt rubber", lost -> lost == 0);
        part(this::planBlast, "blast", "one_kilo");
        then(1, () -> ground = countGround());
        part(this::planLight, "light", "one_kilo");
        part(this::planPress, "press", "kilo_press");
        part(this::planSeat, "seat", "crescendo_stone");
        part(this::planGuillotine, "guillotine", "kilo_guillotine");
        view("ombrello_dietro", CameraType.THIRD_PERSON_BACK, 16, () -> {
            fresh();
            use("one_kilo");
        });
        view("ombrello_davanti", CameraType.THIRD_PERSON_FRONT, 4, () -> {});
        then(1, () -> {
            fresh();
            check("no block has changed", countGround() == ground);
        });
    }

    private void planBlast() {
        float[] rise = new float[3], away = new float[3];
        blasted(Form.NONE, true, rise, away, 0);
        blasted(Form.KIRO_LIGHT, false, rise, away, 1);
        blasted(Form.KIRO_LIGHT, true, rise, away, 2);
        then(1, () -> check("a blast lifts her when light: " + rise[0] + " heavy, " + rise[1] + " light without blast, " + rise[2] + " light",
                rise[2] > rise[0] + 1 && rise[2] > rise[1] + 1));
        then(1, () -> check("and throws her further: " + away[0] + " heavy, " + away[1] + " without blast, " + away[2] + " light",
                away[0] > 0.5 && away[2] > away[0] * 2));
    }

    /** Quanto sale in mezzo secondo con lo scoppio di Mr. 5 addosso, o senza. */
    private void blasted(Form form, boolean blast, float[] rise, float[] away, int slot) {
        FakePlayer[] rival = {null};
        then(25, () -> {
            fresh();
            player.setHealth(player.getMaxHealth());
            Forms.set(player, form);
            rival[0] = facing(rival(DevilFruit.BOMU, 4));
            if (blast) MoveUse.press(rival[0], move("nose_fancy_cannon"));
        });
        for (int tick = 0; tick < 20; tick++) then(1, () -> {
            rise[slot] = Math.max(rise[slot], (float) (player.getY() - FLOOR.getY() - 1));
            away[slot] = (float) Math.abs(player.getZ() - FLOOR.getZ() - 0.5);
        });
        then(1, () -> {
            leave(rival[0]);
            fresh();
        });
    }

    private void planLight() {
        sideCamera(8, 0);
        then(5, this::fresh);
        shot("un_chilo", 5, () -> use("one_kilo"), 24);
        then(1, () -> check("up she goes: " + (player.getY() - FLOOR.getY() - 1), player.getY() > FLOOR.getY() + 5));
        then(40, () -> {
            remember((float) (player.getY() - FLOOR.getY() - 1));
            check("to sixteen blocks and no more: " + remembered(), remembered() > 12 && remembered() < 18.5);
            use("one_kilo");
            check("again to stop", Forms.of(player) == Form.NONE);
        });
        then(60, () -> {
            check("her own falls do not hurt", player.getHealth() == player.getMaxHealth());
            fresh();
            Hits.push(player, new Vec3(0, 0, 0.5));
            remember((float) player.getDeltaMovement().z);
            player.setDeltaMovement(Vec3.ZERO);
            Forms.set(player, Form.KIRO_LIGHT);
            Hits.push(player, new Vec3(0, 0, 0.5));
            check("a push is worth three: " + remembered() + " then " + player.getDeltaMovement().z, player.getDeltaMovement().z > remembered() * 2.5);
            player.setDeltaMovement(Vec3.ZERO);
        });
    }

    private void press(double height, String name) {
        if (name != null) sideCamera(8, 0);
        then(5, () -> {
            fresh();
            up(height);
            target = tough(1);
        });
        if (name != null) shot(name, 0, () -> use("kilo_press"), 18);
        else then(0, () -> use("kilo_press"));
        then(name == null ? 24 : 1, () -> {});
    }

    private void planPress() {
        then(5, () -> {
            fresh();
            target = tough(1);
            use("kilo_press");
        });
        then(8, () -> check("not from the ground", lost() == 0 && Forms.of(player) == Form.NONE));
        press(5, null);
        then(1, () -> {
            remember(lost());
            check("from five blocks: " + remembered(), remembered() >= 8);
        });
        press(18, "press");
        then(1, () -> check("from eighteen it is much worse: " + lost(), lost() > remembered() * 1.8));
        then(5, () -> {
            fresh();
            up(16);
            use("kilo_press");
            walk(true);
        });
        then(18, () -> {
            check("no steering: " + (player.getZ() - FLOOR.getZ() - 0.5), Math.abs(player.getZ() - FLOOR.getZ() - 0.5) < 0.1);
            check("a miss plants her: " + player.getY() + " " + Forms.of(player), player.onGround() && Forms.of(player) == Form.KIRO_HEAVY);
        });
        then(6, () -> check("still there", Math.abs(player.getZ() - FLOOR.getZ() - 0.5) < 0.1));
        then(20, () -> {
            check("for a second only", Forms.of(player) == Form.NONE && level.noCollision(player));
            walk(false);
        });
    }

    private void planSeat() {
        sideCamera(5, 1);
        then(5, () -> {
            fresh();
            target = tough(2);
        });
        shot("crescendo", 5, () -> MoveUse.press(player, move("crescendo_stone")), 50);
        then(1, () -> {
            remember(lost());
            check("heavier and heavier: " + remembered(), remembered() >= 4);
            check("she sits on it: " + player.distanceTo(target), player.distanceTo(target) < 2);
        });
        then(30, () -> {
            check("each step more than the last: " + (lost() - remembered()), lost() - remembered() >= 8);
            player.teleportTo(level, player.getX() + 4, player.getY(), player.getZ(), 0, 0);
        });
        then(4, () -> {
            check("moved away, it is over", !MoveUse.isUsing(player, move("crescendo_stone")));
            MoveUse.release(player);
        });
    }

    private void planGuillotine() {
        sideCamera(5, 1);
        then(5, () -> {
            fresh();
            target = tough(2);
            use("kilo_guillotine");
        });
        then(12, () -> {
            check("not on who stands", lost() == 0);
            fresh();
            target = tough(2);
            Blows.pin(target, 60);
        });
        shot("ghigliottina", 5, () -> use("kilo_guillotine"), 20);
        then(1, () -> check("the heaviest blow: " + lost(), lost() >= 27));
    }
}
