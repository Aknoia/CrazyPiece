package crazypiece.dev;

import crazypiece.CrazyPiece;
import crazypiece.combat.Unconscious;
import crazypiece.fruit.DevilFruit;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.fruit.goro.GoroMoves;
import crazypiece.fx.FxHolds;
import crazypiece.fx.FxSlot;
import crazypiece.move.Cooldowns;
import crazypiece.move.MoveUse;
import crazypiece.move.Moves;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Prove del Goro Goro, con {@code gradlew runCheckGoro}: mosse, corpo di fulmine, cuore che riparte e Amaru. */
final class GoroChecks extends Checks {
    private static final float TOUGH = 1000;

    private Mob target;
    private Mob other;
    private Entity side;
    private float usual;

    @Override
    void planFirstRun() {
        // Un giro interrotto può aver lasciato il giocatore morto.
        then(1, () -> {
            if (!player.isAlive()) respawn();
        });
        then(40, () -> prepare(DevilFruit.GORO, "quick_slots", "cooldowns", "heart_ready_at", "form", "haki", "experience", "stat_points"));
        then(80, () -> {
            level.getServer().tickRateManager().setTickRate(40);
            check("all eight Goro moves are known", Moves.of(player).equals(GoroMoves.ALL) && GoroMoves.ALL.size() == 8);
            onClient(() -> check("the client knows the same moves", Moves.of(Minecraft.getInstance().player).equals(GoroMoves.ALL)));
        });
        part(this::planBody, "body");
        part(this::planStep, "step", "lightning_step");
        part(this::planVari, "vari");
        part(this::planKari, "kari");
        part(this::planElThor, "el_thor");
        part(this::planDrums, "drums", "hino", "kiten", "jamboule");
        part(this::planAmaru, "amaru", "jamboule");
        planSideViews();
        part(this::planScreens, "screens");
        part(this::planHeart, "heart", "amaru");
        then(5, this::finish);
    }

    // ---- corpo ----

    private void planBody() {
        shot("corpo", 25, () -> {
            stand();
            camera(CameraType.THIRD_PERSON_FRONT);
            target = tough(3, 0);
            player.invulnerableTime = 0;
            check("a plain punch passes through", !player.hurt(level.damageSources().mobAttack(target), 4));
        }, 6);
        then(5, () -> {
            check("lightning does not hurt lightning", !player.hurt(level.damageSources().lightningBolt(), 4));
            check("an explosion passes through", !player.hurt(level.damageSources().explosion(target, target), 4));
            check("lava still burns", player.hurt(level.damageSources().lava(), 1));
            player.invulnerableTime = 0;
            check("a punch with Haki lands", player.hurt(hakiPunch(target), 4));
            player.invulnerableTime = 0;
            target.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.PRISMARINE_SHARD));
            check("a seastone weapon lands", player.hurt(level.damageSources().mobAttack(target), 4));
            target.discard();
            stand();
            var bolt = EntityType.LIGHTNING_BOLT.create(level);
            bolt.moveTo(player.position());
            level.addFreshEntity(bolt);
        });
        then(20, () -> {
            check("a real thunderbolt does nothing: " + player.getHealth(), player.getHealth() == player.getMaxHealth() && !player.isOnFire());
            fill(FLOOR.offset(-3, 1, -3), FLOOR.offset(3, 3, 3), Blocks.AIR.defaultBlockState());
        });
    }

    // ---- mosse ----

    private void planStep() {
        shot("passo", 25, () -> {
            stand();
            camera(CameraType.THIRD_PERSON_BACK);
            use("lightning_step");
        }, 8);
        then(5, () -> check("with nobody there you go where you look: " + player.getZ(), player.getZ() > FLOOR.getZ() + 18));
        then(5, () -> {
            stand();
            target = tough(10, 0);
            target.setYHeadRot(180);
        });
        then(3, () -> use("lightning_step"));
        then(4, () -> {
            check("you appear behind the enemy: " + (player.getZ() - target.getZ()), player.getZ() > target.getZ() + 0.6 && player.getZ() < target.getZ() + 2.5);
            check("and look at their back", Math.abs(Mth.wrapDegrees(player.getYRot() - 180)) < 1);
            target.discard();
            stand();
            fill(FLOOR.offset(-3, 1, 6), FLOOR.offset(3, 5, 7), Blocks.STONE.defaultBlockState());
        });
        then(5, () -> use("lightning_step"));
        then(4, () -> {
            check("a wall stops the step, outside of it: " + player.getZ(), player.getZ() > FLOOR.getZ() + 4 && player.getZ() < FLOOR.getZ() + 6
                    && level.noCollision(player));
            // Un nemico con le spalle al muro: dietro non c'è posto.
            stand();
            target = tough(5, 0);
            target.moveTo(target.getX(), target.getY(), FLOOR.getZ() + 5.65, 180, 0);
            target.setYHeadRot(180);
        });
        then(3, () -> use("lightning_step"));
        then(4, () -> {
            check("no room behind the enemy: you stay out of the wall: " + player.getZ(), player.getZ() < FLOOR.getZ() + 6 && level.noCollision(player));
            target.discard();
            fill(FLOOR.offset(-3, 1, 6), FLOOR.offset(3, 5, 7), Blocks.AIR.defaultBlockState());
        });
    }

    private void planVari() {
        shot("vari_carica", 25, () -> {
            stand();
            camera(CameraType.THIRD_PERSON_FRONT);
            target = tough(3, 0);
            MoveUse.press(player, move("vari"));
        }, 44);
        shot("vari", 1, () -> {
            camera(CameraType.THIRD_PERSON_BACK);
            MoveUse.release(player);
        }, 12);
        then(1, () -> {
            usual = TOUGH - target.getHealth();
            check("a full Vari hurts: " + usual, usual > 15);
            target.setHealth(TOUGH);
        });
        shot("vari_prima_persona", 25, () -> {
            camera(CameraType.FIRST_PERSON);
            use("vari");
        }, 8);
        then(1, () -> {
            float quick = TOUGH - target.getHealth();
            check("a quick one hurts less: " + quick, quick > 0 && quick < usual / 2);
            target.discard();
        });
    }

    private void planKari() {
        shot("kari", 25, () -> {
            stand();
            camera(CameraType.THIRD_PERSON_BACK);
            target = tough(4, 0);
            other = tough(9, 0);
            level.setBlockAndUpdate(FLOOR.offset(3, 1, 0), Blocks.FIRE.defaultBlockState());
            var arrow = new Arrow(level, other, new ItemStack(Items.ARROW), null);
            arrow.setPos(player.getX() + 3, player.getY() + 1, player.getZ() + 3);
            arrow.setNoGravity(true);
            level.addFreshEntity(arrow);
            use("kari");
            check("projectiles nearby are gone", arrow.isRemoved());
        }, 14);
        then(1, () -> {
            check("Kari hurts who is close: " + (TOUGH - target.getHealth()), target.getHealth() < TOUGH);
            check("and not who is far", other.getHealth() == TOUGH);
            check("flames nearby are out", level.getBlockState(FLOOR.offset(3, 1, 0)).isAir());
            target.discard();
            other.discard();
        });
    }

    private void planElThor() {
        shot("el_thor_carica", 25, () -> {
            stand();
            camera(CameraType.THIRD_PERSON_FRONT);
            target = tough(14, 0);
            other = tough(14, 6);
            MoveUse.press(player, move("el_thor"));
        }, 34);
        shot("el_thor", 1, () -> {
            camera(CameraType.THIRD_PERSON_BACK);
            player.teleportTo(level, player.getX(), player.getY(), player.getZ(), 0, 0);
            MoveUse.release(player);
        }, 34);
        then(1, () -> {
            check("El Thor strikes from the sky: " + (TOUGH - target.getHealth()), TOUGH - target.getHealth() > 20);
            check("and only there", other.getHealth() == TOUGH);
            target.discard();
            other.discard();
        });
        shot("el_thor_prima_persona", 25, () -> {
            stand();
            camera(CameraType.FIRST_PERSON);
            target = tough(10, 0);
            use("el_thor");
        }, 22);
        shot("el_thor_raggio", 25, () -> {
            target.discard();
            stand();
            camera(CameraType.THIRD_PERSON_BACK);
            target = tough(10, 0);
            target.teleportTo(target.getX(), target.getY() + 5.8, target.getZ());
            player.teleportTo(level, player.getX(), player.getY(), player.getZ(), 0, -30);
            use("el_thor");
        }, 22);
        then(1, () -> {
            check("looking up it leaves the hand: " + (TOUGH - target.getHealth()), target.getHealth() < TOUGH);
            target.discard();
        });
    }

    private void planDrums() {
        shot("hino", 25, () -> {
            stand();
            camera(CameraType.THIRD_PERSON_BACK);
            // Un po' di lato: l'aquila lo trova da sola.
            target = tough(18, 3);
            other = tough(18, -12);
            use("hino");
        }, 20);
        then(1, () -> {
            check("Hino finds the enemy: " + (TOUGH - target.getHealth()), target.getHealth() < TOUGH);
            check("and leaves the one out of sight", other.getHealth() == TOUGH);
            target.discard();
            other.discard();
        });
        shot("tamburi", 25, () -> {
            stand();
            camera(CameraType.THIRD_PERSON_BACK);
            target = tough(12, 0);
            // Due gradini: la bestia deve salirli.
            fill(FLOOR.offset(-1, 1, 8), FLOOR.offset(1, 1, 14), Blocks.STONE.defaultBlockState());
            target.teleportTo(target.getX(), target.getY() + 1, target.getZ());
            use("kiten");
        }, 24);
        then(1, () -> {
            check("Kiten climbs and bites once: " + (TOUGH - target.getHealth()), Math.abs(TOUGH - target.getHealth() - 11) < 4);
            target.discard();
            fill(FLOOR.offset(-1, 1, 8), FLOOR.offset(1, 1, 14), Blocks.AIR.defaultBlockState());
            fill(FLOOR.offset(-3, 1, 6), FLOOR.offset(3, 6, 6), Blocks.STONE.defaultBlockState());
            stand();
            target = tough(10, 0);
        });
        then(3, () -> use("kiten"));
        then(24, () -> {
            check("a wall stops Kiten", target.getHealth() == TOUGH);
            target.discard();
            fill(FLOOR.offset(-3, 1, 6), FLOOR.offset(3, 6, 6), Blocks.AIR.defaultBlockState());
        });
        shot("jamboule", 25, () -> {
            stand();
            camera(CameraType.THIRD_PERSON_BACK);
            target = tough(7, 0);
            other = tough(20, 0);
            use("jamboule");
        }, 26);
        then(1, () -> {
            check("Jamboule goes through the first: " + (TOUGH - target.getHealth()), target.getHealth() < TOUGH);
            check("and reaches the second: " + (TOUGH - other.getHealth()), other.getHealth() < TOUGH);
            target.discard();
            other.discard();
        });
        shot("jamboule_prima_persona", 25, () -> {
            stand();
            camera(CameraType.FIRST_PERSON);
            use("jamboule");
        }, 18);
    }

    /** Le bestie si vedono solo di lato: da dietro le copre chi le lancia. */
    private void planSideViews() {
        sideShot("lato_hino", 6, 5, 12, "hino");
        sideShot("lato_kiten", 5, 5, 14, "kiten");
        sideShot("lato_jamboule", 7, 7, 20, "jamboule");
        sideShot("lato_vari", 5, 1, 9, "vari");
        sideShot("lato_kari", 14, 1, 14, "kari");
        sideShot("lato_passo", 14, 10, 8, "lightning_step");
        sideCamera(4, 1);
        shot("lato_vari_carica", 25, () -> MoveUse.press(player, move("vari")), 44);
        then(1, () -> MoveUse.release(player));
        ownEyes();
        sideCamera(4, 1);
        shot("lato_corpo", 25, () -> {
            target = tough(3, 0);
            player.hurt(level.damageSources().mobAttack(target), 4);
        }, 6);
        then(0, () -> target.discard());
        ownEyes();
        sideCamera(12, 6);
        shot("lato_el_thor", 25, () -> {
            player.teleportTo(level, player.getX(), player.getY(), player.getZ(), 0, 10);
            use("el_thor");
        }, 24);
        ownEyes();
        sideCamera(16, 7);
        shot("lato_raggio", 25, () -> {
            player.teleportTo(level, player.getX(), player.getY(), player.getZ(), 0, -26);
            use("el_thor");
        }, 24);
        ownEyes();
        sideCamera(7, 0);
        shot("lato_amaru", 25, () -> use("amaru"), 26);
        ownEyes();
        then(1, () -> Forms.set(player, Form.NONE));
    }

    // ---- Amaru ----

    private void planAmaru() {
        shot("amaru", 25, () -> {
            stand();
            camera(CameraType.THIRD_PERSON_FRONT);
            use("amaru");
        }, 24);
        then(2, () -> {
            check("Amaru is a giant: " + player.getBbHeight(), player.getBbHeight() > 4 && Forms.of(player) == Form.AMARU);
            check("others see its aura", player.getData(FxHolds.TYPE).active().containsKey(FxSlot.FORM));
            onClient(() -> check("the client knows the form", Forms.of(Minecraft.getInstance().player) == Form.AMARU));
            target = tough(6, 0);
            player.teleportTo(level, player.getX(), player.getY(), player.getZ(), 0, 25);
            MoveUse.press(player, move("jamboule"));
            MoveUse.release(player);
        });
        shot("amaru_prima_persona", 1, () -> camera(CameraType.FIRST_PERSON), 6);
        then(20, () -> {
            if (target.getHealth() == TOUGH) {
                player.removeData(NeoForgeRegistries.ATTACHMENT_TYPES.get(CrazyPiece.id("cooldowns")));
                use("jamboule");
            }
        });
        then(30, () -> {
            check("its discharges hurt half as much again: " + (TOUGH - target.getHealth()), TOUGH - target.getHealth() > 25);
            target.discard();
            fill(FLOOR.offset(-1, 1, -1), FLOOR.offset(1, 6, 1), Blocks.WATER.defaultBlockState());
            stand();
        });
        then(15, () -> {
            check("the sea ends it: " + player.getBbHeight(), Forms.of(player) == Form.NONE && player.getBbHeight() < 2
                    && !player.getData(FxHolds.TYPE).active().containsKey(FxSlot.FORM));
            fill(FLOOR.offset(-1, 1, -1), FLOOR.offset(1, 6, 1), Blocks.AIR.defaultBlockState());
            stand();
        });
        then(10, () -> {
            use("amaru");
            level.getServer().tickRateManager().setTickRate(200);
        });
        then(390, () -> check("nineteen seconds later it still holds", Forms.of(player) == Form.AMARU));
        then(20, () -> {
            level.getServer().tickRateManager().setTickRate(40);
            check("after twenty seconds it ends", Forms.of(player) == Form.NONE && player.getBbHeight() < 2);
        });
    }

    private void planScreens() {
        shot("pagina_frutto", 25, () -> onClient(() -> openTab("fruit")), 4);
        shot("pagina_mosse", 1, () -> onClient(() -> openTab("moves")), 4);
        then(1, () -> onClient(() -> Minecraft.getInstance().setScreen(null)));
    }

    // ---- cuore ----

    private void planHeart() {
        then(5, () -> {
            stand();
            camera(CameraType.THIRD_PERSON_FRONT);
            target = tough(3, 0);
            blow(hakiPunch(target));
            check("a deadly blow only stops the heart", player.isAlive() && Unconscious.is(player));
            blow(hakiPunch(target));
            check("nobody can finish them off meanwhile", player.isAlive() && Unconscious.is(player));
        });
        then(30, () -> check("the body is still down: " + player.getHealth() + ", enemy removed: " + target.getRemovalReason(), Unconscious.is(player)));
        shot("cuore", 6, () -> {}, 22);
        then(1, () -> {
            check("then the heart restarts: " + player.getHealth(), Math.abs(player.getHealth() - player.getMaxHealth() * 0.4) < 3.5 && !Unconscious.is(player));
            check("and shocks who is close: " + (TOUGH - target.getHealth()) + " at " + player.distanceTo(target), target.getHealth() < TOUGH);
            blow(hakiPunch(target));
            check("a second time soon after it does not", !player.isAlive());
        });
        then(30, this::respawn);
        then(80, () -> {
            check("fruit and cooldowns survive death", DevilFruit.of(player) == DevilFruit.GORO && Cooldowns.left(player, move("amaru")) > 0);
            check("alive again", player.isAlive());
            blow(hakiPunch(target));
            check("dying does not recharge the heart", !player.isAlive());
        });
        then(30, this::respawn);
        then(80, () -> {
            forgetHeart();
            target.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.PRISMARINE_SHARD));
            blow(level.damageSources().mobAttack(target));
            check("seastone stops it for good", !player.isAlive());
            target.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        });
        then(30, this::respawn);
        then(80, () -> {
            forgetHeart();
            fill(FLOOR.offset(-1, 1, -1), FLOOR.offset(1, 4, 1), Blocks.WATER.defaultBlockState());
        });
        then(10, () -> {
            blow(hakiPunch(target));
            check("in the sea it does not restart", !player.isAlive());
            fill(FLOOR.offset(-1, 1, -1), FLOOR.offset(1, 4, 1), Blocks.AIR.defaultBlockState());
        });
        then(30, this::respawn);
        then(80, () -> {
            stand();
            blow(hakiPunch(target));
            check("on land it does again", player.isAlive());
            target.discard();
        });
        then(60, () -> {});
    }

    /** Guarda da un lato, a {@code away} blocchi e all'altezza di {@code ahead} blocchi davanti al giocatore. */
    private void sideCamera(double away, double ahead) {
        then(5, () -> {
            stand();
            var eye = EntityType.ARMOR_STAND.create(level);
            eye.setInvisible(true);
            eye.setNoGravity(true);
            eye.moveTo(FLOOR.getX() + 0.5 + away, FLOOR.getY() + 1.5, FLOOR.getZ() + 0.5 + ahead, 90, 0);
            eye.setYHeadRot(90);
            level.addFreshEntity(eye);
            side = eye;
        });
        then(8, () -> onClient(() -> {
            var minecraft = Minecraft.getInstance();
            minecraft.options.setCameraType(CameraType.FIRST_PERSON);
            minecraft.setCameraEntity(minecraft.level.getEntity(side.getId()));
        }));
    }

    private void ownEyes() {
        then(1, () -> {
            onClient(() -> Minecraft.getInstance().setCameraEntity(Minecraft.getInstance().player));
            side.discard();
        });
    }

    private void sideShot(String name, double away, double ahead, int ticks, String move) {
        part(() -> {
            sideCamera(away, ahead);
            shot(name, 25, () -> use(move), ticks);
            ownEyes();
        }, name, move);
    }

    private void forgetHeart() {
        player.removeData(NeoForgeRegistries.ATTACHMENT_TYPES.get(CrazyPiece.id("heart_ready_at")));
    }

    private void blow(DamageSource source) {
        player.invulnerableTime = 0;
        player.hurt(source, 10000);
    }

    private void respawn() {
        onClient(() -> {
            Minecraft.getInstance().player.respawn();
            Minecraft.getInstance().setScreen(null);
        });
    }

    @Override
    void planSecondRun() {
        then(0, () -> {
            check("fruit is saved", DevilFruit.of(player) == DevilFruit.GORO);
            onClient(() -> check("the client knows it at login", DevilFruit.of(Minecraft.getInstance().player) == DevilFruit.GORO));
            check("no form after logging in", Forms.of(player) == Form.NONE && player.getBbHeight() < 2);
            check("leaving does not reset the cooldown", Cooldowns.left(player, move("amaru")) > 0);
            target = tough(3, 0);
            blow(hakiPunch(target));
            check("leaving does not recharge the heart", !player.isAlive());
            target.discard();
        });
        then(30, this::respawn);
        then(10, this::finish);
    }

    private Mob tough(int distance, double side) {
        Mob mob = spawn(distance);
        mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(TOUGH);
        mob.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
        mob.setHealth(TOUGH);
        if (side != 0) mob.moveTo(new Vec3(mob.getX() + side, mob.getY(), mob.getZ()));
        return mob;
    }

    private DamageSource hakiPunch(LivingEntity attacker) {
        var type = ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(CrazyPieceDev.ID, "haki_punch"));
        return level.damageSources().source(type, attacker);
    }
}
