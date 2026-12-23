package crazypiece.dev;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.client.CameraType;
import crazypiece.fruit.DevilFruit;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.util.FakePlayer;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.combat.Helpless;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.LivingEntity;
import crazypiece.move.Move;
import crazypiece.move.MoveUse;
import crazypiece.level.Reserve;
import net.minecraft.world.phys.Vec3;

import java.util.Locale;

/** Prove del Kira Kira no Mi, con {@code gradlew runCheckKira}. Quelle uguali per ogni frutto sono in {@link FruitChecks}. */
final class KiraChecks extends BodyChecks {
    private LivingEntity ward;
    private FakePlayer rival;

    KiraChecks() {
        super(DevilFruit.KIRA);
    }

    @Override
    void beforeShot(Move move) {
        fresh();
        dismissWard();
        switch (move.name()) {
            case "diamond_shield" -> ward = villager(6);
            case "diamond_quake" -> target = loose(4);
            case "diamond_kick", "diamond_throw", "diamond_fall" -> target = loose(2);
            default -> {}
        }
    }

    private void dismissWard() {
        if (ward != null) ward.discard();
        ward = null;
    }

    private LivingEntity villager(int distance) {
        var villager = spawn(EntityType.VILLAGER, distance);
        villager.setHealth(villager.getMaxHealth());
        return villager;
    }

    @Override
    void planMoves() {
        clearGround();
        against(DevilFruit.GOMU, 5, "brilliant_punk", 26, 30, rival -> {}, "a diamond shoulder does not hurt rubber", lost -> lost == 0);
        part(this::planBody, "body", "diamond_body");
        part(this::planShield, "shield", "diamond_shield");
        part(this::planRam, "ram", "brilliant_punk");
        against(DevilFruit.SUBE, 2, "diamond_throw", 1, 30, rival -> {}, "nobody grabs who slides", lost -> lost == 0);
        part(this::planQuake, "quake", "diamond_quake");
        part(this::planKick, "kick", "diamond_kick");
        part(this::planThrow, "throw", "diamond_throw");
        part(this::planFall, "fall", "diamond_fall");
        part(this::planCold, "cold", "ice_time");
        for (CameraType from : CameraType.values()) {
            view("diamante_" + from.name().toLowerCase(Locale.ROOT), from, 12, () -> {
                fresh();
                Forms.set(player, Form.KIRA_DIAMOND);
            });
        }
        then(1, this::fresh);
    }

    private void planBody() {
        sideCamera(4, 0);
        then(5, () -> {
            fresh();
            target = tough(3);
            check("without diamond a sword cuts: " + taken(blow(target, Items.IRON_SWORD), 10), near(taken(blow(target, Items.IRON_SWORD), 10), 10));
        });
        shot("diamante", 5, () -> use("diamond_body"), 16);
        then(1, () -> {
            check("he is diamond", Forms.of(player) == Form.KIRA_DIAMOND);
            check("a sword does a tenth: " + taken(blow(target, Items.IRON_SWORD), 10), near(taken(blow(target, Items.IRON_SWORD), 10), 1));
            check("an explosion too", near(taken(level.damageSources().explosion(target, target), 10), 1));
            check("Armament does four tenths: " + taken(hakiPunch(target), 10), near(taken(hakiPunch(target), 10), 4));
            check("fire does all: " + taken(fire(), 6), near(taken(fire(), 6), 6));
            check("slower: " + player.getSpeed(), player.getSpeed() < 0.075);
        });
        shot("colpo_sul_diamante", 5, () -> hit(blow(target, Items.IRON_SWORD)), 8);
        then(1, () -> Reserve.VIGOR.drain(player, 10000, 1));
        then(4, () -> check("no vigor, no diamond: " + Forms.of(player), Forms.of(player) == Form.NONE));
        then(1, () -> {
            Reserve.VIGOR.drain(player, -10000, 0);
            fresh();
        });
    }

    private void planShield() {
        sideCamera(8, 4);
        then(5, () -> {
            fresh();
            use("diamond_shield");
            check("no ally, no shield", Forms.of(player) == Form.NONE);
            forgetCooldowns();
            target = tough(14);
            ward = villager(6);
        });
        shot("scudo", 5, () -> use("diamond_shield"), 12);
        then(1, () -> {
            check("he stands between them: " + (player.getZ() - FLOOR.getZ()), player.getZ() > ward.getZ() + 0.5);
            player.invulnerableTime = 0;
            ward.hurt(blow(target, Items.IRON_SWORD), 4);
            check("he takes the blow", ward.getHealth() == ward.getMaxHealth());
            var front = shoot(EntityType.ARROW, new Vec3(3, 2, 9), new Vec3(0, 0, -1.5));
            ward.invulnerableTime = 0;
            ward.hurt(level.damageSources().arrow(front, target), 3);
            check("and the arrow from the front", ward.getHealth() == ward.getMaxHealth());
            front.setDeltaMovement(0, 0, 1.5);
            ward.invulnerableTime = 0;
            ward.hurt(level.damageSources().arrow(front, target), 3);
            check("not the one from behind", ward.getHealth() < ward.getMaxHealth());
            front.discard();
        });
        then(44, () -> {
            check("after two seconds it is over", Forms.of(player) == Form.NONE);
            dismissWard();
        });
    }

    private void planRam() {
        sideCamera(9, 6);
        then(5, () -> {
            fresh();
            target = loose(8);
        });
        shot("punk_carica", 5, () -> MoveUse.press(player, move("brilliant_punk")), 24);
        shot("punk", 1, () -> MoveUse.release(player), 30);
        then(1, () -> {
            check("the ram hurts: " + lost(), lost() >= 14);
            check("and throws far: " + (target.getZ() - FLOOR.getZ()), target.getZ() > FLOOR.getZ() + 12);
            fresh();
            target = tough(-3);
            MoveUse.press(player, move("brilliant_punk"));
        });
        then(24, () -> MoveUse.release(player));
        then(6, () -> hit(blow(target, Items.IRON_SWORD)));
        then(20, () -> {
            check("a blow does not stop him: " + (player.getZ() - FLOOR.getZ()), player.getZ() > FLOOR.getZ() + 12);
            fresh();
            wall(Blocks.STONE, 6, 1);
            MoveUse.press(player, move("brilliant_punk"));
        });
        then(24, () -> MoveUse.release(player));
        then(26, () -> {
            check("a wall does: " + (player.getZ() - FLOOR.getZ()), player.getZ() < FLOOR.getZ() + 6 && level.noCollision(player));
            noWall();
        });
    }

    private void planQuake() {
        sideCamera(10, 4);
        then(5, () -> {
            fresh();
            target = loose(5);
        });
        shot("sisma", 5, () -> use("diamond_quake"), 34);
        then(1, () -> {
            check("the waves hurt more than once: " + lost(), lost() >= 9);
            fresh();
            // Senza peso sta sospeso: per il gioco non tocca terra.
            target = tough(4);
            target.setOnGround(false);
            use("diamond_quake");
        });
        then(30, () -> check("who is in the air feels nothing: " + lost(), lost() == 0));
    }

    private void planKick() {
        sideCamera(6, 3);
        then(5, () -> {
            fresh();
            target = loose(2);
        });
        shot("calcio", 5, () -> use("diamond_kick"), 20);
        then(1, () -> {
            check("the kick hurts: " + lost(), lost() >= 12);
            check("and sends flying: " + target.distanceTo(player), target.distanceTo(player) > 5);
            check("then he is flesh again", Forms.of(player) == Form.NONE);
        });
    }

    private void planThrow() {
        sideCamera(9, 5);
        then(5, () -> {
            fresh();
            use("diamond_throw");
            check("with nobody there he does nothing", Forms.of(player) == Form.NONE);
            forgetCooldowns();
            target = loose(2);
        });
        shot("lancio", 5, () -> use("diamond_throw"), 12);
        then(0, () -> check("in the air it has not hurt yet: " + lost(), lost() == 0 && target.getY() > FLOOR.getY() + 2));
        shot("lancio_arrivo", 1, () -> {}, 24);
        then(1, () -> {
            check("the ground does: " + lost(), lost() >= 13);
            check("far ahead: " + target.distanceTo(player), target.distanceTo(player) > 6);
        });
    }

    private void planFall() {
        sideCamera(11, 3);
        then(5, () -> {
            fresh();
            player.setHealth(player.getMaxHealth());
            target = loose(2);
        });
        shot("caduta", 5, () -> use("diamond_fall"), 14);
        then(0, () -> check("up together: " + (player.getY() - FLOOR.getY()) + ", " + player.distanceTo(target),
                player.getY() > FLOOR.getY() + 4 && player.distanceTo(target) < 3 && lost() == 0));
        shot("caduta_arrivo", 1, () -> {}, 24);
        then(1, () -> {
            check("down together, and it hurts: " + lost(), lost() >= 17 && player.distanceTo(target) < 4);
            check("only the enemy: " + player.getHealth() + ", last hurt by " + player.getLastDamageSource(), player.getHealth() == player.getMaxHealth());
        });
    }

    private void planCold() {
        then(5, () -> {
            fresh();
            Forms.set(player, Form.KIRA_DIAMOND);
            rival = rival(DevilFruit.HIE, 2);
            rival.moveTo(player.getX(), player.getY(), player.getZ() + 2, 180, 0);
            rival.setYHeadRot(180);
            MoveUse.press(rival, move("ice_time"));
            MoveUse.release(rival);
        });
        then(8, () -> {
            check("the cold holds a diamond body, and puts it out: " + Forms.of(player), Helpless.is(player) && Forms.of(player) == Form.NONE);
            leave(rival);
            player.removeAllEffects();
        });
        then(5, this::fresh);
    }
}
