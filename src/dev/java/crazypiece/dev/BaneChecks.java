package crazypiece.dev;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.client.CameraType;
import crazypiece.fruit.DevilFruit;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import net.minecraft.world.item.Items;
import crazypiece.move.Move;
import crazypiece.move.MoveUse;

/** Prove del Bane Bane no Mi, con {@code gradlew runCheckBane}. Quelle uguali per ogni frutto sono in {@link FruitChecks}. */
final class BaneChecks extends BodyChecks {
    private static final int ROOM = 6;

    BaneChecks() {
        super(DevilFruit.BANE);
    }

    @Override
    void beforeShot(Move move) {
        fresh();
        target = tough(move.name().equals("spring_snipe") ? 9 : 4);
        if (move.name().equals("spring_hopper")) target.discard();
    }

    @Override
    void planMoves() {
        clearGround();
        against(DevilFruit.GOMU, 5, "spring_snipe", 14, 10, rival -> {}, "a spring does not hurt rubber", lost -> lost == 0);
        part(this::planSnipe, "snipe", "spring_snipe");
        part(this::planHopper, "hopper", "spring_hopper");
        part(this::planCaught, "caught", "spring_snipe");
        part(this::planKnock, "knock", "spring_death_knock");
        part(this::planFall, "fall");
        view("braccio_prima_persona", CameraType.FIRST_PERSON, 12, () -> {
            fresh();
            Forms.set(player, Form.BANE_LOADED);
        });
        then(1, this::fresh);
    }

    private void charge(String name) {
        MoveUse.press(player, move(name));
    }

    private void planSnipe() {
        sideCamera(8, 5);
        then(5, () -> {
            fresh();
            target = tough(10);
        });
        shot("snipe_carica", 5, () -> charge("spring_snipe"), 16);
        shot("snipe", 1, () -> MoveUse.release(player), 18);
        then(1, () -> {
            check("the punch lands: " + lost() + " at " + player.distanceTo(target), lost() >= 9 && player.distanceTo(target) < 4);
            fresh();
            charge("spring_snipe");
        });
        then(16, () -> player.teleportTo(level, FLOOR.getX() + 0.5, FLOOR.getY() + 6, FLOOR.getZ() + 0.5, 0, 0));
        then(1, () -> {
            MoveUse.release(player);
            remember((float) player.getZ());
        });
        then(8, () -> check("in mid-air there is nothing to push: " + (player.getZ() - remembered()), Math.abs(player.getZ() - remembered()) < 1));
        // Dal muro alle spalle, con i piedi nel vuoto.
        then(20, () -> {
            fresh();
            fill(FLOOR.offset(-1, 1, -1), FLOOR.offset(1, 8, -1), Blocks.STONE.defaultBlockState());
            charge("spring_snipe");
        });
        then(16, () -> player.teleportTo(level, FLOOR.getX() + 0.5, FLOOR.getY() + 5, FLOOR.getZ() + 0.31, 0, 0));
        then(1, () -> MoveUse.release(player));
        then(8, () -> {
            check("from a wall there is: " + (player.getZ() - FLOOR.getZ()), player.getZ() > FLOOR.getZ() + 7);
            noWall();
        });
    }

    /** Una stanza chiusa, vuota dentro. */
    private void room() {
        fill(FLOOR.offset(-ROOM, 1, -ROOM), FLOOR.offset(ROOM, 8, ROOM), Blocks.GLASS.defaultBlockState());
        fill(FLOOR.offset(1 - ROOM, 1, 1 - ROOM), FLOOR.offset(ROOM - 1, 7, ROOM - 1), Blocks.AIR.defaultBlockState());
    }

    private void planHopper() {
        then(5, () -> {
            fresh();
            room();
            player.teleportTo(level, FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() + 0.5, 30, -10);
        });
        sideCameraIn(4.5, 0);
        float[] fastest = {0};
        shot("rimbalzi", 5, () -> {
            player.setYRot(30);
            charge("spring_hopper");
        }, 40);
        for (int i = 0; i < 24; i++) {
            then(2, () -> {
                fastest[0] = Math.max(fastest[0], (float) player.getDeltaMovement().length());
                if (!level.noCollision(player) || Math.abs(player.getX() - FLOOR.getX()) > ROOM + 1) check("never inside a wall: " + player.position(), false);
            });
        }
        then(1, () -> {
            check("in a room he keeps going: " + player.position() + player.getDeltaMovement(), MoveUse.isUsing(player, move("spring_hopper")));
            check("and gains speed: " + fastest[0], fastest[0] > 2);
            check("still inside", Math.abs(player.getX() - FLOOR.getX()) < ROOM && Math.abs(player.getZ() - FLOOR.getZ()) < ROOM);
            player.setYRot(0);
            player.setXRot(0);
            target = tough(4);
            MoveUse.release(player);
        });
        then(14, () -> {
            check("he flies no more", player.getDeltaMovement().horizontalDistance() < 0.5);
            fresh();
            noWall();
        });
        then(5, () -> {
            fresh();
            player.setXRot(-20);
            charge("spring_hopper");
        });
        then(50, () -> {
            check("on an open field it ends by itself", !MoveUse.isUsing(player, move("spring_hopper")));
            fresh();
        });
    }

    private void planCaught() {
        then(5, () -> {
            fresh();
            target = tough(-4);
            player.setXRot(-15);
            charge("spring_snipe");
        });
        then(16, () -> MoveUse.release(player));
        then(3, () -> {
            float lost = taken(blow(target, Items.AIR), 4);
            check("struck in flight he takes double: " + lost, near(lost, 8));
            remember((float) player.getZ());
        });
        then(5, () -> check("and drops: " + (player.getZ() - remembered()), player.getZ() - remembered() < 6));
    }

    private void planKnock() {
        sideCamera(7, 3);
        then(5, this::fresh);
        shot("braccio_carica", 5, () -> charge("spring_death_knock"), 24);
        then(1, () -> MoveUse.release(player));
        then(20, () -> {
            check("the arm stays loaded", Forms.of(player) == Form.BANE_LOADED);
            target = loose(6);
        });
        shot("death_knock", 0, () -> {}, 16);
        then(1, () -> {
            check("it goes off alone: " + lost(), lost() >= 16);
            check("and throws far: " + target.distanceTo(player), target.distanceTo(player) > 9);
            fresh();
            charge("spring_death_knock");
        });
        then(24, () -> MoveUse.release(player));
        then(70, () -> check("after three seconds it is lost", Forms.of(player) == Form.NONE));
    }

    private void planFall() {
        then(5, () -> {
            fresh();
            player.teleportTo(level, FLOOR.getX() + 0.5, FLOOR.getY() + 16, FLOOR.getZ() + 0.5, 0, 0);
        });
        then(50, () -> check("springs take the fall", player.getHealth() == player.getMaxHealth()));
    }

    /** La telecamera di lato, senza spostare il giocatore fuori dalla stanza. */
    private void sideCameraIn(double away, double ahead) {
        sideCamera(away, ahead);
    }
}
