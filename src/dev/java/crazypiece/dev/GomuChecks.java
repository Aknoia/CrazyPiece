package crazypiece.dev;

import crazypiece.CrazyPiece;
import crazypiece.combat.Ongoing;
import crazypiece.fruit.DevilFruit;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.haki.Haki;
import crazypiece.haki.HakiType;
import crazypiece.move.Move;
import crazypiece.move.MoveUse;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Prove del Gomu Gomu no Mi, con {@code gradlew runCheckGomu}. Quelle uguali per ogni frutto sono in {@link FruitChecks}. */
final class GomuChecks extends FruitChecks {
    private Vec3 stood;
    private Arrow arrow;
    private double highest;

    GomuChecks() {
        super(DevilFruit.GOMU, false);
    }

    @Override
    void beforeShot(Move move) {
        Forms.set(player, Form.NONE);
    }

    @Override
    void planMoves() {
        then(5, this::clean);
        part(this::planBody, "body");
        part(this::planPistol, "pistol");
        part(this::planGatling, "gatling");
        part(this::planBazooka, "bazooka");
        part(this::planMuchi, "muchi");
        part(this::planRocket, "rocket");
        part(this::planFusen, "fusen");
        part(this::planGearSecond, "gear_second", "pistol");
        part(this::planGearThird, "gear_third", "gigant_pistol");
        part(this::planGearFourth, "gear_fourth", "kong_gun", "busoshoku_koka", "rocket");
        then(5, this::clean);
    }

    private void clean() {
        stand();
        fill(FLOOR.offset(-24, 1, -24), FLOOR.offset(24, 14, 44), Blocks.AIR.defaultBlockState());
        fill(FLOOR.offset(-24, 0, -24), FLOOR.offset(24, 0, 44), Blocks.STONE.defaultBlockState());
        if (target != null) target.discard();
    }

    private float lost() {
        return TOUGH - target.getHealth();
    }

    /** Da un lato, con il bersaglio in vista. */
    private void lookOn(double away, double ahead) {
        sideCamera(away, ahead);
        then(1, this::forgetCooldowns);
    }

    // ---- corpo

    private void planBody() {
        then(25, () -> {
            stand();
            target = tough(3);
            check("a punch does nothing", !hit(level.damageSources().mobAttack(target)));
            target.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
            check("a sword cuts", hit(level.damageSources().mobAttack(target)));
            target.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            check("a punch with Haki lands", hit(hakiPunch(target)));
            check("lightning does nothing", !hit(level.damageSources().lightningBolt()));
            var thunder = ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("goro_lightning"));
            check("not even the one of the Goro", !hit(level.damageSources().source(thunder, target)));
            check("fire burns", hit(level.damageSources().onFire()));
            var spider = EntityType.SPIDER.create(level);
            check("a bite pierces", hit(level.damageSources().mobAttack(spider)));
            target.discard();
            stand();
            player.teleportTo(level, FLOOR.getX() + 0.5, FLOOR.getY() + 13, FLOOR.getZ() + 0.5, 0, 0);
            highest = 0;
            // Si contano solo le altezze dopo aver toccato terra.
            boolean[] landed = {false};
            Ongoing.start(age -> {
                if (age > 5 && player.onGround()) landed[0] = true;
                if (landed[0]) highest = Math.max(highest, player.getY() - FLOOR.getY() - 1);
                return age > 60;
            });
        });
        then(62, () -> {
            check("a fall does not hurt", player.getHealth() == player.getMaxHealth());
            check("it bounces: " + highest, highest > 1.5);
        });
    }

    // ---- mosse

    private void planPistol() {
        for (int distance : new int[]{3, 8, 13}) {
            lookOn(distance * 0.6 + 3, distance / 2.0);
            then(5, () -> target = tough(distance));
            shot("pistol_carica_" + distance, 5, () -> MoveUse.press(player, move("pistol")), 18);
            shot("pistol_" + distance, 1, () -> MoveUse.release(player), 12);
            then(1, () -> {
                check("the pistol lands at " + distance + ": " + lost(), lost() > 5);
                target.discard();
            });
        }
        then(5, () -> target = tough(13));
        then(5, () -> use("pistol"));
        then(8, () -> {
            check("a tap does not reach that far", lost() == 0);
            target.discard();
        });
        then(5, () -> {
            camera(CameraType.FIRST_PERSON);
            onClient(() -> Minecraft.getInstance().setCameraEntity(Minecraft.getInstance().player));
            stand();
            target = tough(8);
            forgetCooldowns();
        });
        shot("pistol_carica_prima_persona", 5, () -> MoveUse.press(player, move("pistol")), 18);
        shot("pistol_prima_persona", 1, () -> MoveUse.release(player), 12);
        then(1, () -> target.discard());
    }

    private void planGatling() {
        lookOn(6, 3);
        then(5, () -> target = tough(4));
        shot("gatling", 5, () -> MoveUse.press(player, move("gatling")), 30);
        then(1, () -> {
            check("many blows: " + lost(), lost() >= 10);
            MoveUse.release(player);
            target.discard();
        });
    }

    private void planBazooka() {
        lookOn(8, 5);
        then(5, () -> {
            target = spawn(6);
            stood = target.position();
        });
        shot("bazooka_carica", 5, () -> MoveUse.press(player, move("bazooka")), 18);
        shot("bazooka", 1, () -> {
            target.setNoAi(false);
            MoveUse.release(player);
        }, 20);
        then(1, () -> {
            check("whoever is hit flies away: " + target.position().distanceTo(stood), target.position().distanceTo(stood) > 4);
            target.discard();
        });
    }

    private void planMuchi() {
        lookOn(7, 2);
        then(5, () -> target = tough(5));
        shot("muchi", 5, () -> use("muchi"), 14);
        then(1, () -> {
            check("the whip sweeps: " + lost(), lost() > 4);
            target.discard();
        });
    }

    private void planRocket() {
        lookOn(12, 8);
        then(5, () -> fill(FLOOR.offset(-4, 1, 16), FLOOR.offset(4, 6, 16), Blocks.STONE.defaultBlockState()));
        shot("rocket", 5, () -> use("rocket"), 26);
        then(1, () -> {
            check("he arrives at the wall: " + player.getZ(), player.getZ() > FLOOR.getZ() + 13);
            check("and not inside it", level.noCollision(player));
            clean();
        });
        then(10, () -> {
            stand();
            target = tough(14);
        });
        then(5, () -> use("rocket"));
        then(24, () -> {
            check("or throws himself at an enemy: " + lost(), lost() > 6);
            target.discard();
            stand();
            stood = player.position();
        });
        then(5, () -> {
            player.setXRot(-60);
            use("rocket");
        });
        then(12, () -> {
            check("with nothing to grab he stays", player.position().distanceTo(stood) < 0.5);
            clean();
        });
    }

    private void planFusen() {
        lookOn(5, 1);
        then(5, () -> {
            target = tough(9);
            MoveUse.press(player, move("fusen"));
        });
        shot("fusen", 8, () -> {
            arrow = new Arrow(level, target, new ItemStack(Items.ARROW), null);
            arrow.setPos(player.getEyePosition().add(0, -0.4, 6));
            arrow.setDeltaMovement(0, 0, -1.6);
            level.addFreshEntity(arrow);
        }, 14);
        then(1, () -> {
            check("the arrow goes back", arrow.getOwner() == player && (arrow.getDeltaMovement().z > 0 || lost() > 0));
            check("without hurting", player.getHealth() == player.getMaxHealth());
            MoveUse.release(player);
            arrow.discard();
            target.discard();
        });
        shot("fusen_fine", 1, () -> {}, 8);
    }

    // ---- marce

    private void planGearSecond() {
        lookOn(5, 2);
        shot("gear_second", 5, () -> use("gear_second"), 24);
        then(1, () -> {
            check("he is in second gear", Forms.of(player) == Form.GEAR_SECOND);
            check("and faster: " + player.getSpeed(), player.getSpeed() > 0.14);
            target = tough(12);
        });
        shot("jet_pistol", 5, () -> use("pistol"), 10);
        then(1, () -> check("a tap is enough now: " + lost(), lost() > 5));
        then(80, () -> {
            check("it costs life: " + player.getHealth(), player.getHealth() < player.getMaxHealth());
            use("gear_second");
            check("again to stop", Forms.of(player) == Form.NONE && player.getSpeed() < 0.11);
            player.setHealth(3);
            use("gear_second");
        });
        then(55, () -> {
            check("it stops before killing: " + player.getHealth(), player.isAlive() && Forms.of(player) == Form.NONE);
            target.discard();
            stand();
        });
    }

    private void planGearThird() {
        lookOn(11, 7);
        then(5, () -> {
            target = tough(14);
        });
        shot("gigant_carica", 5, () -> MoveUse.press(player, move("gigant_pistol")), 44);
        shot("gigant", 1, () -> MoveUse.release(player), 30);
        then(1, () -> {
            check("the giant fist lands: " + lost(), lost() > 20);
            check("then he is small: " + player.getScale(), Forms.of(player) == Form.SHRUNK && player.getScale() < 0.6);
            target.discard();
        });
        then(110, () -> check("and normal again", Forms.of(player) == Form.NONE && player.getScale() == 1));
    }

    private void planGearFourth() {
        then(5, () -> {
            stand();
            forgetCooldowns();
            use("gear_fourth");
            check("not without Armament", Forms.of(player) == Form.NONE);
            use("kong_gun");
            level.getServer().getCommands().performPrefixedCommand(level.getServer().createCommandSourceStack(), "crazypiece haki risveglia armament Dev1");
            use("busoshoku_koka");
        });
        lookOn(6, 3);
        shot("gear_fourth", 5, () -> use("gear_fourth"), 30);
        then(1, () -> {
            check("he is Boundman", Forms.of(player) == Form.GEAR_FOURTH && player.getScale() > 1.3);
            target = tough(6);
        });
        shot("kong_carica", 5, () -> MoveUse.press(player, move("kong_gun")), 24);
        shot("kong", 1, () -> MoveUse.release(player), 18);
        then(1, () -> {
            check("the Kong Gun lands: " + lost(), lost() > 24);
            target.discard();
            stood = player.position();
            player.setXRot(-50);
        });
        shot("calcio_aria", 5, () -> use("rocket"), 14);
        then(1, () -> {
            check("he kicks the air: " + (player.getY() - stood.y), player.getY() > stood.y + 3);
            use("busoshoku_koka");
        });
        then(5, () -> {
            check("without Armament it ends", Forms.of(player) == Form.NONE && player.getScale() == 1);
            check("and the Haki is spent", Haki.exhaustedTicks(player) > 500 && !Haki.isActive(player, HakiType.ARMAMENT));
        });
        then(40, this::stand);
    }
}
