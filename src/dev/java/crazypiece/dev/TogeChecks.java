package crazypiece.dev;

import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import crazypiece.combat.Blows;
import net.minecraft.client.CameraType;
import crazypiece.fruit.DevilFruit;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import net.minecraft.world.item.Items;
import net.minecraft.client.Minecraft;
import crazypiece.move.Move;
import crazypiece.move.MoveUse;

/** Prove del Toge Toge no Mi, con {@code gradlew runCheckToge}. Quelle uguali per ogni frutto sono in {@link FruitChecks}. */
final class TogeChecks extends BodyChecks {
    TogeChecks() {
        super(DevilFruit.TOGE);
    }

    @Override
    void beforeShot(Move move) {
        fresh();
        switch (move.name()) {
            case "toge_doping", "sewing_stinger" -> {}
            case "stinger_flail" -> {
                Forms.set(player, Form.TOGE_DOPED);
                target = tough(3);
            }
            case "sea_urchin_stinger" -> target = tough(6);
            default -> target = tough(3);
        }
    }

    @Override
    void planMoves() {
        clearGround();
        against(DevilFruit.GOMU, 3, "stinger_finger", 1, 10, rival -> {}, "spikes pierce rubber", lost -> lost > 2);
        part(this::planWalls, "walls", "stinger_finger");
        part(this::planDouble, "double", "double_stinger");
        part(this::planStilts, "stilts", "sewing_stinger");
        part(this::planBall, "ball", "stinger_hedgehog");
        part(this::planStep, "step", "stinger_step");
        part(this::planDoping, "doping", "stinger_flail", "toge_doping");
        part(this::planUrchin, "urchin", "sea_urchin_stinger");
        view("doping_dietro", CameraType.THIRD_PERSON_BACK, 12, () -> {
            fresh();
            Forms.set(player, Form.TOGE_DOPED);
        });
        view("aculei_prima_persona", CameraType.FIRST_PERSON, 12, () -> {
            fresh();
            MoveUse.press(player, move("double_stinger"));
        });
        then(1, () -> {
            MoveUse.release(player);
            fresh();
        });
    }

    private void behind(Block block, int thick, boolean reaches, String what) {
        then(5, () -> {
            fresh();
            wall(block, 2, thick);
            target = tough(2 + thick);
            use("stinger_finger");
        });
        then(8, () -> {
            check(what + ": " + lost(), lost() > 0 == reaches);
            noWall();
        });
    }

    private void planWalls() {
        sideCamera(6, 3);
        then(5, () -> {
            fresh();
            target = tough(4);
        });
        shot("dita", 5, () -> use("stinger_finger"), 14);
        then(1, () -> check("the needles hurt: " + lost(), lost() >= 6));
        behind(Blocks.STONE, 1, true, "one block of stone does not help");
        behind(Blocks.STONE, 2, false, "two do");
        behind(Blocks.WHITE_WOOL, 1, false, "wool always does");
        then(5, () -> {
            fresh();
            onClient(() -> Minecraft.getInstance().setCameraEntity(Minecraft.getInstance().player));
            camera(CameraType.FIRST_PERSON);
            wall(Blocks.STONE, 3, 1);
        });
        shot("fori", 10, () -> use("stinger_finger"), 12);
        then(1, this::noWall);
    }

    private void planDouble() {
        sideCamera(5, 2);
        then(5, () -> {
            fresh();
            target = tough(3);
        });
        shot("due_aculei", 5, () -> MoveUse.press(player, move("double_stinger")), 20);
        then(1, () -> {
            check("a flurry: " + lost(), lost() >= 8);
            MoveUse.release(player);
            fresh();
            wall(Blocks.WHITE_WOOL, 2, 1);
            MoveUse.press(player, move("double_stinger"));
        });
        then(12, () -> {
            check("wool stops it", !MoveUse.isUsing(player, move("double_stinger")));
            noWall();
        });
    }

    private void planStilts() {
        sideCamera(6, 3);
        then(5, () -> {
            fresh();
            target = tough(4);
        });
        shot("trampoli", 5, () -> MoveUse.press(player, move("sewing_stinger")), 14);
        then(1, () -> {
            check("higher than a block: " + (player.getY() - FLOOR.getY() - 1), player.getY() > FLOOR.getY() + 2);
            walk(true);
        });
        then(30, () -> {
            check("she stings who is below: " + lost() + " from " + (player.getZ() - FLOOR.getZ()), lost() > 0);
            walk(false);
            MoveUse.release(player);
        });
        then(10, () -> {
            fresh();
            // Un passaggio alto due: i trampoli non ci stanno.
            fill(FLOOR.offset(-2, 3, 2), FLOOR.offset(2, 5, 12), Blocks.STONE.defaultBlockState());
            fill(FLOOR.offset(-2, 3, -2), FLOOR.offset(2, 5, 1), Blocks.STONE.defaultBlockState());
            walk(true);
            MoveUse.press(player, move("sewing_stinger"));
        });
        then(24, () -> {
            check("a low ceiling does not choke her", !player.isInWall() && player.getHealth() == player.getMaxHealth());
            walk(false);
            MoveUse.release(player);
            noWall();
        });
    }

    private void planBall() {
        sideCamera(6, 3);
        then(5, () -> {
            fresh();
            target = tough(5);
        });
        shot("riccio", 5, () -> MoveUse.press(player, move("stinger_hedgehog")), 34);
        then(1, () -> {
            check("she rolls onto it: " + lost(), lost() >= 4);
            remember(lost());
            hit(blow(target, Items.AIR));
            check("a bare fist gets pricked: " + (lost() - remembered()), lost() - remembered() >= 2.5);
            remember(lost());
            hit(blow(target, Items.IRON_SWORD));
            hit(arrow(target));
            check("a sword or an arrow does not", lost() == remembered());
            MoveUse.release(player);
        });
        then(5, () -> {
            fresh();
            wall(Blocks.WHITE_WOOL, 3, 1);
            MoveUse.press(player, move("stinger_hedgehog"));
        });
        then(40, () -> {
            check("wool stops the ball", !MoveUse.isUsing(player, move("stinger_hedgehog")));
            noWall();
        });
    }

    private void planStep() {
        sideCamera(5, 2);
        then(5, () -> {
            fresh();
            target = tough(2);
        });
        shot("pestone", 5, () -> use("stinger_step"), 14);
        then(1, () -> {
            remember(lost());
            fresh();
            target = tough(2);
            Blows.pin(target, 40);
            use("stinger_step");
        });
        then(8, () -> check("worse on who is down: " + remembered() + " then " + lost(), remembered() > 0 && lost() > remembered() * 1.5));
    }

    private void planDoping() {
        sideCamera(5, 2);
        then(5, () -> {
            fresh();
            target = tough(3);
            MoveUse.press(player, move("stinger_flail"));
        });
        then(16, () -> MoveUse.release(player));
        then(4, () -> {
            check("no flail without doping", lost() == 0);
            player.setHealth(4);
            use("toge_doping");
            check("too weak for the doping", Forms.of(player) == Form.NONE && player.getHealth() == 4);
            fresh();
        });
        shot("doping", 5, () -> use("toge_doping"), 16);
        then(1, () -> {
            check("it costs blood: " + player.getHealth(), player.getHealth() <= player.getMaxHealth() - 3);
            check("and gives strength", Forms.of(player) == Form.TOGE_DOPED && player.getAttributeValue(Attributes.ATTACK_DAMAGE) >= 5);
            target = loose(3);
        });
        shot("mazze_carica", 5, () -> MoveUse.press(player, move("stinger_flail")), 16);
        shot("mazze", 1, () -> MoveUse.release(player), 20);
        then(1, () -> check("the flail hurls away: " + lost() + ", " + target.distanceTo(player), lost() >= 12 && target.distanceTo(player) > 5));
        then(280, () -> check("then she is as before", Forms.of(player) == Form.NONE && player.getAttributeValue(Attributes.ATTACK_DAMAGE) < 2));
    }

    private void planUrchin() {
        sideCamera(7, 3);
        then(5, () -> {
            fresh();
            target = tough(5);
        });
        shot("riccio_di_mare", 5, () -> use("sea_urchin_stinger"), 18);
        then(1, () -> check("head first: " + lost(), lost() >= 8));
    }
}
