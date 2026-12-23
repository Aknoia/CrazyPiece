package crazypiece.dev;

import crazypiece.CrazyPiece;
import crazypiece.combat.Heat;
import crazypiece.combat.Helpless;
import crazypiece.combat.Ongoing;
import crazypiece.fruit.DevilFruit;
import crazypiece.fruit.hie.Frozen;
import crazypiece.fruit.hie.HieFx;
import crazypiece.fx.Fx;
import crazypiece.fx.FxPhase;
import crazypiece.fx.FxSlot;
import crazypiece.move.MoveUse;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Arrays;

/** Prove del Hie Hie no Mi, con {@code gradlew runCheckHie}. Quelle uguali per ogni frutto sono in {@link FruitChecks}. */
final class HieChecks extends FruitChecks {
    private static final BlockPos POOL_FROM = FLOOR.offset(-6, 0, 3);
    private static final BlockPos POOL_TO = FLOOR.offset(6, 0, 9);
    private static final BlockPos CHEST = FLOOR.offset(3, 1, 12);
    private static final int POOL = 13 * 7;

    private float plainCut;
    private Vec3 stood;

    HieChecks() {
        super(DevilFruit.HIE, true);
    }

    @Override
    void planMoves() {
        then(5, this::clean);
        part(this::planWalk, "walk");
        part(this::planIceAge, "ice_age");
        part(this::planFrozen, "frozen", "ice_saber", "ice_time");
        part(this::planCapsule, "capsule", "ice_time_capsule");
        part(this::planBall, "ball", "ice_ball");
        part(this::planPartisan, "partisan");
        part(this::planPheasant, "pheasant", "pheasant_beak");
        part(this::planVictimView, "victim_view", "ice_time");
        // Il lago resta gelato dalle foto finali: il secondo avvio guarda se si scioglie.
        then(5, this::pool);
    }

    private void clean() {
        stand();
        fill(FLOOR.offset(-24, 1, -24), FLOOR.offset(24, 6, 44), Blocks.AIR.defaultBlockState());
        fill(FLOOR.offset(-24, 0, -24), FLOOR.offset(24, 0, 44), Blocks.STONE.defaultBlockState());
        fill(FLOOR.offset(-8, -1, 1), FLOOR.offset(8, -1, 11), Blocks.STONE.defaultBlockState());
    }

    private void pool() {
        clean();
        fill(POOL_FROM, POOL_TO, Blocks.WATER.defaultBlockState());
        level.setBlockAndUpdate(CHEST, Blocks.CHEST.defaultBlockState());
    }

    private int count(BlockPos from, BlockPos to, Block block) {
        return (int) BlockPos.betweenClosedStream(from, to).filter(pos -> level.getBlockState(pos).is(block)).count();
    }

    private static Block ice() {
        return BuiltInRegistries.BLOCK.get(CrazyPiece.id("melting_ice"));
    }

    private float lost() {
        return TOUGH - target.getHealth();
    }

    // ---- terreno

    private void planWalk() {
        then(5, () -> {
            pool();
            player.teleportTo(level, FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() + 0.5, 0, 0);
        });
        then(5, () -> {
            walk(true);
            // Il passo lo fa il client, che con due giochi aperti può restare indietro: si aspetta il posto, non il tempo.
            Ongoing.start(age -> {
                if (age < 100 && player.getZ() < POOL_FROM.getZ() + 2) return false;
                walk(false);
                return true;
            });
        });
        then(110, () -> {
            check("walks on water: " + player.position(), player.getY() > FLOOR.getY() + 0.95 && player.getZ() > POOL_FROM.getZ() + 0.5);
            pool();
            player.teleportTo(level, FLOOR.getX() + 0.5, FLOOR.getY() + 13, FLOOR.getZ() + 6.5, 0, 0);
        });
        then(35, () -> {
            check("a fall ends on the ice too: " + player.getY(), player.getY() > FLOOR.getY() + 0.95);
            check("only the water near the feet is frozen: " + count(POOL_FROM, POOL_TO, ice()), count(POOL_FROM, POOL_TO, ice()) < POOL / 2);
            pool();
            player.setShiftKeyDown(true);
            player.teleportTo(level, FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() + 6.5, 0, 0);
        });
        then(20, () -> {
            check("crouching goes into the water: " + player.getY(), player.getY() < FLOOR.getY() + 0.9);
            player.setShiftKeyDown(false);
            pool();
        });
    }

    /** Tiene premuto il tasto per andare avanti: chi viene teletrasportato a filo d'acqua affonda prima che il server lo veda. */
    private static void walk(boolean on) {
        Minecraft.getInstance().execute(() -> Minecraft.getInstance().options.keyUp.setDown(on));
    }

    private void planIceAge() {
        sideCamera(14, 6);
        then(5, () -> {
            pool();
            forgetCooldowns();
            target = tough(-5);
            stood = target.position();
        });
        shot("ice_age_carica", 5, () -> MoveUse.press(player, move("ice_age")), 44);
        shot("ice_age", 1, () -> MoveUse.release(player), 50);
        then(2, () -> {
            check("the whole pool is ice: " + count(POOL_FROM, POOL_TO, ice()), count(POOL_FROM, POOL_TO, ice()) == POOL);
            check("a chest is not replaced", level.getBlockState(CHEST).is(Blocks.CHEST));
            check("the ground is frosted far away", level.getBlockState(FLOOR.offset(-20, 1, 0)).is(ice()));
            check("the floor is still there", level.getBlockState(FLOOR.offset(-20, 0, 0)).is(Blocks.STONE));
            check("whoever stands on the ground is held", target.getSpeed() < 0.01 || target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN));
            check("but can still act", !Helpless.is(target));
            double worst = Arrays.stream(level.getServer().getTickTimesNanos()).max().orElse(0) / 1e6;
            check("no tick froze the server: " + worst + " ms", worst < 50);
            target.discard();
            player.teleportTo(level, FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() + 6.5, 0, 0);
            level.destroyBlock(FLOOR.offset(4, 0, 6), false);
        });
        then(5, () -> {
            check("fire melts the ice it touches", level.getBlockState(FLOOR.offset(-4, 0, 6)).is(ice()));
            Heat.spread(level, new AABB(FLOOR.offset(-4, 0, 6)).inflate(0.4));
            check("and the water comes back", level.getBlockState(FLOOR.offset(-4, 0, 6)).is(Blocks.WATER));
        });
        then(5, this::clean);
    }

    // ---- congelare

    private void planFrozen() {
        sideCamera(4, 1);
        then(10, () -> {
            target = tough(2);
            use("ice_saber");
        });
        then(10, () -> {
            plainCut = lost();
            check("the saber cuts: " + plainCut, plainCut > 5);
            forgetCooldowns();
            target.setNoAi(false);
            stood = target.position();
        });
        shot("ice_time", 1, () -> {
            use("ice_time");
            // Il colpo spinge ancora: i passi si contano da quando la spinta è finita.
            Ongoing.start(age -> {
                if (age < 12) return false;
                stood = target.position();
                return true;
            });
        }, 24);
        then(1, () -> {
            check("the touched one is frozen", Frozen.isFrozen(target) && Helpless.is(target));
            check("and does not take a step: " + target.position().distanceTo(stood), target.position().distanceTo(stood) < 0.3);
            target.setHealth(TOUGH);
        });
        shot("saber_su_congelato", 5, () -> use("ice_saber"), 16);
        then(1, () -> {
            check("a strong blow shatters the ice: " + lost(), lost() > plainCut * 1.8f);
            check("and ends it", !Frozen.isFrozen(target) && !Helpless.is(target));
            target.setNoAi(true);
            target.moveTo(FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() + 2.5, 180, 0);
            use("ice_time");
        });
        then(5, () -> {
            check("frozen again", Frozen.isFrozen(target));
            target.invulnerableTime = 0;
            target.hurt(level.damageSources().generic(), 1);
            check("a scratch does not free", Frozen.isFrozen(target));
            float before = target.getHealth();
            target.invulnerableTime = 0;
            target.hurt(level.damageSources().source(ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("mera_fire")), player), 8);
            check("the fire of the Mera frees", !Frozen.isFrozen(target));
            check("without shattering: " + (before - target.getHealth()), before - target.getHealth() <= 8);
        });
        then(5, () -> use("ice_time"));
        then(100, () -> check("still frozen after five seconds", Frozen.isFrozen(target)));
        then(35, () -> {
            check("free after six", !Frozen.isFrozen(target) && !Helpless.is(target));
            target.discard();
            clean();
        });
    }

    private void planCapsule() {
        sideCamera(9, 7);
        then(5, () -> {
            pool();
            target = tough(12);
        });
        shot("capsula", 5, () -> use("ice_time_capsule"), 30);
        then(1, () -> {
            check("the wave crosses the water and freezes who is beyond", Frozen.isFrozen(target));
            check("leaving a path: " + count(POOL_FROM, POOL_TO, ice()), count(POOL_FROM, POOL_TO, ice()) >= 14);
            target.discard();
            clean();
            fill(FLOOR.offset(-3, 1, 6), FLOOR.offset(3, 5, 6), Blocks.STONE.defaultBlockState());
            target = tough(9);
        });
        then(5, () -> use("ice_time_capsule"));
        then(25, () -> {
            check("a wall stops the wave", !Frozen.isFrozen(target));
            target.discard();
            clean();
        });
    }

    private void planBall() {
        sideCamera(7, 6);
        then(5, () -> target = spawn(9));
        shot("sfera", 5, () -> use("ice_ball"), 30);
        then(1, () -> check("the ball seals from afar", Frozen.isFrozen(target)));
        then(20, () -> {
            check("a weak one stays inside", Frozen.isFrozen(target));
            target.discard();
            target = tough(9);
        });
        then(5, () -> use("ice_ball"));
        then(12, () -> check("a strong one is sealed too", Frozen.isFrozen(target)));
        then(25, () -> {
            check("but breaks out", !Frozen.isFrozen(target));
            target.discard();
        });
    }

    // ---- lanciare

    private void planPartisan() {
        sideCamera(8, 6);
        then(5, () -> {
            target = tough(12);
            forgetCooldowns();
        });
        shot("lance_carica", 5, () -> MoveUse.press(player, move("partisan")), 34);
        shot("lance", 1, () -> MoveUse.release(player), 32);
        then(1, () -> {
            check("six spears hit: " + lost(), lost() > 25);
            target.discard();
            target = tough(12);
            use("partisan");
        });
        then(25, () -> {
            check("a tap throws one: " + lost(), lost() > 3 && lost() < 9);
            target.discard();
            fill(FLOOR.offset(-3, 1, 10), FLOOR.offset(3, 5, 10), Blocks.STONE.defaultBlockState());
            use("partisan");
        });
        then(25, () -> {
            check("a spear in a wall leaves a block of ice", count(FLOOR.offset(-3, 1, 9), FLOOR.offset(3, 5, 9), ice()) == 1);
            check("and the wall is whole", count(FLOOR.offset(-3, 1, 10), FLOOR.offset(3, 5, 10), Blocks.STONE) == 35);
            clean();
        });
    }

    private void planPheasant() {
        sideCamera(14, 10);
        then(5, () -> {
            pool();
            fill(FLOOR.offset(-5, 1, 26), FLOOR.offset(5, 6, 26), Blocks.STONE.defaultBlockState());
            target = tough(14);
            forgetCooldowns();
        });
        shot("fagiano_carica", 5, () -> MoveUse.press(player, move("pheasant_beak")), 36);
        shot("fagiano", 1, () -> MoveUse.release(player), 56);
        then(1, () -> {
            check("the pheasant hurts and freezes: " + lost(), lost() > 8 && Frozen.isFrozen(target));
            check("it freezes the water it flies over", count(POOL_FROM, POOL_TO, ice()) > 20);
            check("and raises ice where it lands", count(FLOOR.offset(-4, 1, 18), FLOOR.offset(4, 6, 25), ice()) > 8);
            target.discard();
            clean();
            target = tough(18);
            forgetCooldowns();
            MoveUse.press(player, move("pheasant_beak"));
        });
        shot("fagiano_fuoco", 36, () -> {
            AABB fire = new AABB(FLOOR.offset(0, 2, 11)).inflate(3, 3, 1);
            Ongoing.start(age -> {
                Heat.spread(level, fire);
                return age > 40;
            });
            MoveUse.release(player);
        }, 30);
        then(1, () -> {
            check("a wall of fire cancels it: " + lost(), lost() == 0 && !Frozen.isFrozen(target));
            target.discard();
            clean();
        });
    }

    /** Come lo vive chi è congelato: fermo, senza mosse, con la brina sullo schermo. */
    private void planVictimView() {
        then(5, () -> {
            camera(CameraType.FIRST_PERSON);
            onClient(() -> Minecraft.getInstance().setCameraEntity(Minecraft.getInstance().player));
            target = tough(7);
            forgetCooldowns();
            hold(player, true);
            MoveUse.press(player, move("ice_time"));
            check("whoever is helpless uses no move", !Frozen.isFrozen(target));
        });
        shot("congelato_visto_da_dentro", 5, () -> {}, 5);
        then(1, () -> camera(CameraType.THIRD_PERSON_FRONT));
        shot("congelato_visto_da_fuori", 5, () -> {}, 5);
        then(1, () -> {
            hold(player, false);
            target.discard();
        });
    }

    private static void hold(LivingEntity who, boolean frozen) {
        var effect = BuiltInRegistries.MOB_EFFECT.getHolder(CrazyPiece.id("frozen")).orElseThrow();
        if (frozen) {
            who.addEffect(new MobEffectInstance(effect, 400, 0, false, false, false));
            Fx.hold(who, FxSlot.STATUS, HieFx.FROZEN, FxPhase.LOOP, 1);
        } else {
            who.removeEffect(effect);
        }
    }

    // ---- dopo il rientro

    @Override
    void planAfterRestart() {
        then(5, () -> {
            check("the ice is still there after the restart: " + count(POOL_FROM, POOL_TO, ice()), count(POOL_FROM, POOL_TO, ice()) > POOL / 2);
            player.teleportTo(level, FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() - 6.5, 0, 0);
            level.getServer().tickRateManager().requestGameToSprint(5200);
        });
        then(5000, () -> {
            int left = count(FLOOR.offset(-24, 0, -24), FLOOR.offset(24, 6, 24), ice());
            check("all the ice melted by itself: " + left, left == 0);
            check("and the pool is water again", count(POOL_FROM, POOL_TO, Blocks.WATER) == POOL);
            check("the chest is still there", level.getBlockState(CHEST).is(Blocks.CHEST));
        });
    }
}
