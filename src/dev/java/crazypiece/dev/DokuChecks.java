package crazypiece.dev;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.client.CameraType;
import crazypiece.fruit.DevilFruit;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.util.FakePlayer;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.combat.Heat;
import crazypiece.fruit.hie.MeltingIce;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import crazypiece.move.Move;
import crazypiece.move.MoveUse;
import net.minecraft.world.entity.TamableAnimal;
import crazypiece.combat.Unconscious;
import crazypiece.fruit.doru.Wax;
import crazypiece.combat.Zone;

import java.util.List;

/** Prove del Doku Doku no Mi, con {@code gradlew runCheckDoku}. Quelle uguali per ogni frutto sono in {@link FruitChecks}. */
final class DokuChecks extends BodyChecks {
    private FakePlayer rival;

    DokuChecks() {
        super(DevilFruit.DOKU);
    }

    @Override
    void beforeShot(Move move) {
        noWall();
        fresh();
        target = tough(EntityType.PILLAGER, 7);
    }

    @Override
    void planMoves() {
        clearGround();
        part(this::planMeetings, "meetings");
        part(this::planHydra, "hydra", "hydra", "venom_road");
        part(this::planTears, "tears", "chloro_ball");
        part(this::planFugu, "puffer", "doku_fugu");
        part(this::planFog, "fog", "doku_gumo");
        part(this::planDemon, "demon", "venom_demon", "candle_wall");
        part(this::planImmunity, "immunity");
        view("nebbia_prima_persona", CameraType.FIRST_PERSON, 26, () -> {
            fresh();
            target = tough(EntityType.PILLAGER, 5);
            MoveUse.press(player, move("doku_gumo"));
        });
        view("demone_prima_persona", CameraType.FIRST_PERSON, 16, () -> {
            MoveUse.release(player);
            fresh();
            use("venom_demon");
        });
        then(5, this::fresh);
    }

    private List<Zone> pools() {
        return Zone.touching(Zone.class, level, player.getBoundingBox().inflate(40));
    }

    private void burnPools() {
        Heat.spark(level, player.getBoundingBox().inflate(40, 4, 40));
    }

    private void planHydra() {
        sideCamera(13, 9);
        then(5, () -> {
            fresh();
            rival = rival(DevilFruit.GOMU, 14);
            remember(rival.getHealth());
        });
        shot("hydra_carica", 5, () -> MoveUse.press(player, move("hydra")), 34);
        shot("hydra", 1, () -> MoveUse.release(player), 20);
        then(1, () -> {
            check("no harm at once", rival.getHealth() == remembered());
            check("three heads leave three pools: " + pools().size(), pools().size() == 3);
            use("venom_road");
            check("Venom Road takes him to the head: " + player.getZ(), player.getZ() > FLOOR.getZ() + 9);
            stand();
        });
        shot("pozze", 1, () -> {}, 50);
        then(1, () -> {
            check("then the poison works: " + rival.getHealth(), rival.getHealth() < remembered());
            leave(rival);
            burnPools();
        });
        then(3, () -> {
            check("fire burns the pools away: " + pools().size(), pools().isEmpty());
            forgetCooldowns();
            use("venom_road");
            check("without a Hydra there is no road", player.getZ() < FLOOR.getZ() + 2);
            target = tough(EntityType.WOLF, 14);
            ((TamableAnimal) target).tame(player);
            forgetCooldowns();
            MoveUse.press(player, move("hydra"));
        });
        then(32, () -> MoveUse.release(player));
        then(90, () -> {
            check("it does not know friends: " + target.getHealth(), target.getHealth() < target.getMaxHealth());
            burnPools();
        });
        then(3, () -> {
            wallOfWax();
            target = tough(EntityType.PILLAGER, 10);
            remember(target.getHealth());
            forgetCooldowns();
            MoveUse.press(player, move("hydra"));
        });
        then(8, () -> MoveUse.release(player));
        then(80, () -> {
            check("wax stops it", target.getHealth() == remembered());
            burnPools();
            noWall();
            fresh();
        });
    }

    private void wallOfWax() {
        fill(FLOOR.offset(-5, 1, 5), FLOOR.offset(5, 6, 5), Wax.BLOCK.get().defaultBlockState());
    }

    private void planTears() {
        sideCamera(10, 6);
        then(5, () -> {
            fresh();
            rival = rival(DevilFruit.MERA, 9);
            MoveUse.press(rival, move("higan"));
        });
        shot("lacrime", 5, () -> use("chloro_ball"), 34);
        then(1, () -> {
            check("tears", rival.hasEffect(MobEffects.CONFUSION));
            check("and the charge is lost", !MoveUse.isUsing(rival, move("higan")));
            leave(rival);
            fresh();
        });
        then(80, () -> {});
    }

    private void planFugu() {
        sideCamera(7, 3);
        then(5, () -> {
            fresh();
            target = tough(EntityType.PILLAGER, 5);
        });
        shot("palla_attesa", 5, () -> MoveUse.press(player, move("doku_fugu")), 12);
        shot("palla_risposta", 1, () -> hit(level.damageSources().mobAttack(target)), 14);
        then(1, () -> {
            check("whoever strikes gets a ball of poison: " + lost(), lost() >= 5);
            MoveUse.release(player);
            fresh();
        });
    }

    private void planFog() {
        sideCamera(10, 5);
        then(5, () -> {
            fresh();
            target = tough(EntityType.PILLAGER, 5);
        });
        shot("nebbia", 5, () -> MoveUse.press(player, move("doku_gumo")), 30);
        then(1, () -> check("numb, not asleep yet", !Unconscious.is(target) && target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)));
        then(24, () -> {
            check("then asleep", Unconscious.is(target));
            MoveUse.release(player);
            fresh();
        });
    }

    private void planDemon() {
        sideCamera(8, 2);
        then(5, () -> {
            fresh();
            target = tough(EntityType.PILLAGER, 3);
        });
        shot("demone", 5, () -> use("venom_demon"), 24);
        then(1, () -> {
            check("the demon is up", Forms.of(player) == Form.DOKU_DEMON);
            wallOfWax();
            player.attack(target);
            check("an enormous fist: " + lost(), lost() > 8);
            check("that melts wax", level.getBlockState(FLOOR.offset(0, 2, 5)).isAir());
        });
        shot("macchia_rossa", 1, () -> {}, 90);
        then(1, () -> {
            check("the red stain stops growing: " + pools().size(), pools().size() <= 4 && !pools().isEmpty());
            noWall();
            Forms.set(player, Form.NONE);
            check("then comes the bill", player.hasEffect(MobEffects.HUNGER) && player.hasEffect(MobEffects.MOVEMENT_SLOWDOWN));
            burnPools();
        });
        then(5, this::fresh);
    }

    private void planImmunity() {
        then(5, () -> {
            fresh();
            check("no poison of the game", !player.addEffect(new MobEffectInstance(MobEffects.POISON, 100)));
            target = spawn(3);
            check("nor of others", !hit(source("gasu_gas", target)) && !hit(source("doku_poison", target)));
            check("but blows land", hit(level.damageSources().mobAttack(target)));
            fresh();
        });
    }

    /** Gli incontri con gli altri frutti, con le loro mosse vere. */
    private void planMeetings() {
        then(5, () -> {
            fresh();
            target = tough(EntityType.PILLAGER, 6);
            MoveUse.press(player, move("hydra"));
        });
        then(8, () -> MoveUse.release(player));
        then(14, () -> {
            check("a pool under the bite: " + pools().size(), pools().size() == 1);
            level.setBlockAndUpdate(FLOOR.offset(0, 1, 6), MeltingIce.BLOCK.get().defaultBlockState());
        });
        then(3, () -> {
            check("ice stops the pool", Zone.touching(Zone.class, level, player.getBoundingBox().inflate(40)).isEmpty());
            level.setBlockAndUpdate(FLOOR.offset(0, 1, 6), Blocks.AIR.defaultBlockState());
            fresh();
        });
    }
}
