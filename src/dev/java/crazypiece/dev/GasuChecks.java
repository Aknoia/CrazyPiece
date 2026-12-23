package crazypiece.dev;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.client.CameraType;
import crazypiece.fruit.DevilFruit;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.util.FakePlayer;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.combat.Heat;
import crazypiece.move.Move;
import crazypiece.move.MoveUse;
import crazypiece.combat.Unconscious;
import crazypiece.combat.Zone;

/** Prove del Gasu Gasu no Mi, con {@code gradlew runCheckGasu}. Quelle uguali per ogni frutto sono in {@link FruitChecks}. */
final class GasuChecks extends BodyChecks {
    private FakePlayer rival;

    GasuChecks() {
        super(DevilFruit.GASU, true);
    }

    @Override
    void beforeShot(Move move) {
        fresh();
        if (move.name().equals("karakuni")) target = tough(EntityType.PILLAGER, 3);
    }

    @Override
    void planMoves() {
        clearGround();
        part(this::planMeetings, "meetings");
        part(this::planRobe, "robe", "gas_robe");
        part(this::planFire, "fire", "gas_robe", "gastanet");
        part(this::planCastanets, "castanets", "gastanet");
        part(this::planNoAir, "no_air", "karakuni");
        part(this::planPlayerFaints, "player_faints", "karakuni");
        part(this::planMatch, "match", "miok_gas");
        part(this::planSword, "sword", "blue_sword");
        part(this::planBeam, "beam", "gastille");
        view("spada_prima_persona", CameraType.FIRST_PERSON, 12, () -> {
            fresh();
            use("blue_sword");
        });
        view("manto_prima_persona", CameraType.FIRST_PERSON, 30, () -> {
            fresh();
            use("gas_robe");
        });
        then(5, this::fresh);
    }

    private void planRobe() {
        sideCamera(9, 4);
        then(5, () -> {
            fresh();
            target = tough(EntityType.PILLAGER, 5);
        });
        shot("manto", 5, () -> use("gas_robe"), 60);
        then(1, () -> {
            check("the cloud poisons: " + lost(), lost() >= 3);
            check("no poison for its owner", player.getHealth() == player.getMaxHealth());
            target.discard();
            target = spawn(7);
            remember(target.getHealth());
        });
        then(40, () -> check("who does not breathe feels nothing", target.getHealth() == remembered()));
        then(80, this::fresh);
    }

    private void planFire() {
        then(5, () -> {
            fresh();
            target = tough(5);
            use("gas_robe");
        });
        then(10, () -> Heat.spread(level, target.getBoundingBox()));
        then(3, () -> {
            check("any flame lights the cloud: " + lost(), lost() > 6);
            check("and it is gone", Zone.touching(Zone.class, level, player.getBoundingBox().inflate(20)).isEmpty());
            check("far from it he is safe", player.getHealth() == player.getMaxHealth());
        });
        then(5, () -> {
            fresh();
            player.setXRot(90);
            use("gas_robe");
        });
        then(10, () -> Heat.spread(level, player.getBoundingBox()));
        then(3, () -> {
            check("inside it, the fire of others burns him too: " + player.getHealth(), player.getHealth() < player.getMaxHealth());
            fresh();
            player.setXRot(90);
            use("gas_robe");
        });
        then(10, () -> use("gastanet"));
        then(8, () -> {
            check("his own spark lights it", Zone.touching(Zone.class, level, player.getBoundingBox().inflate(20)).isEmpty());
            check("without hurting him: " + player.getHealth(), player.getHealth() == player.getMaxHealth());
            fresh();
        });
    }

    private void planCastanets() {
        sideCamera(8, 4);
        then(5, () -> {
            fresh();
            target = loose(4);
        });
        shot("nacchere", 5, () -> use("gastanet"), 24);
        then(1, () -> {
            check("the gas bursts ahead: " + lost(), lost() > 5);
            check("and pushes: " + target.distanceTo(player), target.distanceTo(player) > 5);
            fresh();
        });
    }

    private void planNoAir() {
        sideCamera(11, 2);
        then(5, () -> {
            fresh();
            target = tough(EntityType.PILLAGER, 4);
            level.setBlockAndUpdate(FLOOR.offset(3, 1, 2), Blocks.FIRE.defaultBlockState());
        });
        shot("karakuni", 5, () -> MoveUse.press(player, move("karakuni")), 24);
        then(1, () -> {
            check("flames go out", !level.getBlockState(FLOOR.offset(3, 1, 2)).is(Blocks.FIRE));
            check("not fainted yet, but short of air: " + target.getAirSupply(), !Unconscious.is(target) && target.getAirSupply() < target.getMaxAirSupply() * 0.7);
        });
        then(24, () -> {
            check("without air one faints", Unconscious.is(target));
            MoveUse.release(player);
        });
        then(5, () -> {
            fresh();
            target = tough(EntityType.PILLAGER, 4);
            MoveUse.press(player, move("karakuni"));
        });
        then(30, () -> target.teleportTo(FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() + 15.5));
        then(30, () -> {
            check("who gets out in time breathes", !Unconscious.is(target));
            target.teleportTo(FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() + 2.5);
            check("a blow with Haki", hit(hakiPunch(target)));
        });
        then(2, () -> check("gives the air back", !MoveUse.isUsing(player, move("karakuni"))));
        then(1, this::fresh);
    }

    private void planPlayerFaints() {
        then(5, () -> {
            fresh();
            rival = rival(DevilFruit.MERA, 4);
            MoveUse.press(player, move("karakuni"));
        });
        then(20, () -> {
            MoveUse.press(rival, move("higan"));
            MoveUse.release(rival);
            remember(player.getHealth());
        });
        then(40, () -> {
            check("fire does not burn without air", player.getHealth() == remembered());
            check("a player holds out longer", !Unconscious.is(rival));
        });
        then(22, () -> {
            check("then faints", Unconscious.is(rival));
            leave(rival);
            fresh();
        });
    }

    private void planMatch() {
        sideCamera(12, 10);
        then(5, () -> {
            fresh();
            target = tough(18);
        });
        shot("fiammifero_carica", 5, () -> MoveUse.press(player, move("miok_gas")), 34);
        shot("fiammifero", 1, () -> MoveUse.release(player), 20);
        then(1, () -> check("nothing burns before the match", lost() == 0));
        shot("palla_di_fuoco", 1, () -> {}, 24);
        then(1, () -> {
            check("then a ball of fire: " + lost(), lost() > 11);
            fresh();
        });
    }

    private void planSword() {
        sideCamera(5, 1);
        then(5, this::fresh);
        shot("spada", 5, () -> use("blue_sword"), 20);
        then(1, () -> {
            check("the blade is lit", Forms.of(player) == Form.GASU_SWORD);
            target = tough(2);
            player.attack(target);
            check("it cuts: " + lost(), lost() > 4);
            check("and burns", target.isOnFire());
        });
        then(170, () -> check("then it goes out", Forms.of(player) == Form.NONE));
        then(1, this::fresh);
    }

    private void planBeam() {
        sideCamera(14, 12);
        then(5, () -> {
            fresh();
            target = tough(24);
        });
        shot("raggio_carica", 5, () -> MoveUse.press(player, move("gastille")), 28);
        shot("raggio", 1, () -> MoveUse.release(player), 24);
        then(1, () -> {
            check("the beam bursts on the first one: " + lost(), lost() > 10);
            check("no block is broken", level.getBlockState(FLOOR.offset(0, 0, 24)).is(Blocks.STONE));
            fresh();
        });
    }

    /** Gli incontri con gli altri frutti, con le loro mosse vere. */
    private void planMeetings() {
        then(5, () -> {
            fresh();
            rival = facing(rival(DevilFruit.BOMU, 12));
            use("gas_robe");
        });
        then(12, () -> MoveUse.press(rival, move("nose_fancy_cannon")));
        then(14, () -> {
            check("a bomb of Mr. 5 lights the gas", Zone.touching(Zone.class, level, player.getBoundingBox().inflate(40)).isEmpty());
            leave(rival);
            fresh();
        });
    }
}
