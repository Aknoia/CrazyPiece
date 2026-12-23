package crazypiece.dev;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.Blocks;
import crazypiece.combat.Blows;
import net.minecraft.client.CameraType;
import crazypiece.fruit.DevilFruit;
import net.neoforged.neoforge.common.util.FakePlayer;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.combat.Grip;
import crazypiece.combat.Heat;
import net.minecraft.world.entity.Mob;
import crazypiece.move.Move;
import crazypiece.move.MoveUse;
import crazypiece.combat.Ongoing;

/** Prove del Moku Moku no Mi, con {@code gradlew runCheckMoku}. Quelle uguali per ogni frutto sono in {@link FruitChecks}. */
final class MokuChecks extends BodyChecks {
    private final Mob[] others = new Mob[2];
    private FakePlayer rival;

    MokuChecks() {
        super(DevilFruit.MOKU, true);
    }

    @Override
    void beforeShot(Move move) {
        fresh();
        target = loose(6);
    }

    @Override
    void planMoves() {
        clearGround();
        against(DevilFruit.SUBE, 4, "white_out", 1, 12, other -> rival = other, "smoke does not hold who slides", lost -> !Grip.isHeld(rival));
        part(this::planBlow, "blow", "white_blow");
        part(this::planOut, "out", "white_out");
        part(this::planSnake, "snake", "white_snake");
        part(this::planVine, "vine", "white_vine", "fusen");
        part(this::planLauncher, "launcher", "white_launcher");
        part(this::planFire, "fire");
        view("presa_prima_persona", CameraType.FIRST_PERSON, 14, () -> {
            fresh();
            target = tough(6);
            use("white_out");
        });
        then(5, this::fresh);
    }

    private void planFire() {
        then(5, () -> {
            fresh();
            check("fire does not burn smoke", !hit(fire()));
            player.igniteForSeconds(5);
        });
        then(3, () -> check("nor stays on it", !player.isOnFire()));
    }

    private void planBlow() {
        sideCamera(9, 6);
        then(5, () -> {
            fresh();
            target = loose(8);
        });
        shot("pugno", 5, () -> use("white_blow"), 16);
        then(1, () -> {
            remember(lost());
            check("the fist lands from afar: " + lost(), lost() >= 5.5);
            fresh();
            wall(Blocks.STONE, 11, 1);
            target = loose(9);
            use("white_blow");
        });
        then(24, () -> {
            check("against a wall it hurts more: " + lost(), lost() > remembered() + 3);
            noWall();
            fresh();
        });
    }

    private void planOut() {
        sideCamera(8, 3);
        then(5, () -> {
            fresh();
            target = loose(4);
            for (int i = 0; i < 2; i++) {
                others[i] = spawn(6);
                others[i].moveTo(others[i].getX() + (i == 0 ? 1.5 : -1.5), others[i].getY(), others[i].getZ());
            }
        });
        shot("fasce", 5, () -> use("white_out"), 20);
        then(1, () -> {
            int held = (Grip.isHeld(target) ? 1 : 0) + (Grip.isHeld(others[0]) ? 1 : 0) + (Grip.isHeld(others[1]) ? 1 : 0);
            check("two arms, two enemies: " + held, held == 2);
            check("whoever is held is still", Blows.isDown(target));
            Heat.spark(level, target.getBoundingBox());
        });
        then(3, () -> check("fire frees them", !Grip.isHeld(target)));
        then(70, () -> {
            for (Mob other : others) {
                check("and it does not last forever", !Grip.isHeld(other));
                other.discard();
            }
            fresh();
        });
    }

    private void planSnake() {
        sideCamera(12, 9);
        then(5, () -> {
            fresh();
            target = tough(14);
        });
        // Dopo il lancio la preda si sposta di lato: un colpo dritto la mancherebbe.
        shot("serpente", 5, () -> {
            use("white_snake");
            target.teleportTo(target.getX() + 5, target.getY(), target.getZ());
        }, 34);
        then(1, () -> {
            check("the snake follows its prey: " + lost(), lost() > 4);
            fresh();
            target = tough(16);
            use("white_snake");
            Ongoing.start(age -> {
                Heat.spark(level, AABB.encapsulatingFullBlocks(FLOOR.offset(-3, 1, 7), FLOOR.offset(3, 4, 8)));
                return age > 40;
            });
        });
        then(42, () -> {
            check("a wall of fire stops it: " + lost(), lost() == 0);
            fresh();
        });
    }

    private void planVine() {
        sideCamera(7, 3);
        then(5, () -> {
            fresh();
            target = loose(5);
        });
        shot("spirale", 5, () -> MoveUse.press(player, move("white_vine")), 34);
        then(1, () -> {
            check("it lifts: " + (target.getY() - FLOOR.getY() - 1), target.getY() > FLOOR.getY() + 1.8);
            MoveUse.release(player);
        });
        then(4, () -> check("letting go frees", !Grip.isHeld(target)));
        then(5, () -> {
            fresh();
            rival = rival(DevilFruit.GOMU, 5);
            MoveUse.press(player, move("white_vine"));
        });
        then(10, () -> {
            check("a player is held too", Grip.isHeld(rival));
            MoveUse.press(rival, move("fusen"));
        });
        // Un giocatore finto non fa scorrere da sé le proprie mosse: la preparazione basta a gonfiarlo.
        then(3, () -> {
            check("inflating breaks the spiral", !Grip.isHeld(rival));
            MoveUse.release(player);
            forgetCooldowns();
            MoveUse.press(player, move("white_vine"));
        });
        then(8, () -> {
            check("and there is a pause before the next hold", !Grip.isHeld(rival));
            MoveUse.release(player);
            leave(rival);
            fresh();
        });
    }

    private void planLauncher() {
        sideCamera(11, 6);
        then(5, () -> {
            fresh();
            target = tough(10);
        });
        shot("lancio_carica", 5, () -> MoveUse.press(player, move("white_launcher")), 20);
        shot("lancio", 1, () -> MoveUse.release(player), 22);
        then(1, () -> {
            check("he lands on the prey: " + player.distanceTo(target), player.distanceTo(target) < 2.5 && lost() > 5);
            check("a body again", Forms.of(player) == Form.NONE && level.noCollision(player));
            fresh();
            wall(Blocks.STONE, 5, 2);
            MoveUse.press(player, move("white_launcher"));
        });
        then(18, () -> MoveUse.release(player));
        then(24, () -> {
            check("a wall stops the smoke: " + player.getZ(), player.getZ() < FLOOR.getZ() + 5.2 && level.noCollision(player));
            noWall();
            fresh();
        });
    }
}
