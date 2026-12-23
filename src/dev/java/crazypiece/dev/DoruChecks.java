package crazypiece.dev;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import crazypiece.combat.Blows;
import net.minecraft.client.CameraType;
import crazypiece.fruit.DevilFruit;
import crazypiece.fruit.doru.DoruMoves;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.common.util.FakePlayer;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.combat.Grip;
import crazypiece.combat.Heat;
import crazypiece.combat.Helpless;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.effect.MobEffects;
import crazypiece.move.Move;
import crazypiece.move.MoveUse;
import crazypiece.fruit.doru.Wax;
import crazypiece.fruit.doru.WaxDouble;
import crazypiece.fruit.doru.Waxed;

import java.util.List;

/** Prove del Doru Doru no Mi, con {@code gradlew runCheckDoru}. Quelle uguali per ogni frutto sono in {@link FruitChecks}. */
final class DoruChecks extends BodyChecks {
    private FakePlayer rival;

    DoruChecks() {
        super(DevilFruit.DORU);
    }

    @Override
    void beforeShot(Move move) {
        noWall();
        doubles().forEach(WaxDouble::discard);
        fresh();
        target = tough(6);
    }

    @Override
    void planMoves() {
        clearGround();
        against(DevilFruit.SUBE, 6, "candle_lock", 1, 14, other -> rival = other, "wax does not hold who slides", lost -> !Grip.isHeld(rival));
        part(this::planLock, "lock", "candle_lock", "doru_kaijo");
        part(this::planJacket, "jacket", "candle_jacket");
        part(this::planHarpoon, "harpoon", "wax_harpoon");
        part(this::planWall, "wall", "candle_wall");
        part(this::planBall, "ball", "doru_ball");
        part(this::planDoubles, "doubles", "doru_yakata");
        part(this::planChampion, "champion", "candle_champion");
        part(this::planService, "service", "candle_service");
        view("palla_da_dentro", CameraType.FIRST_PERSON, 16, () -> {
            fresh();
            target = tough(4);
            MoveUse.press(player, move("doru_ball"));
        });
        view("armatura_prima_persona", CameraType.FIRST_PERSON, 34, () -> {
            MoveUse.release(player);
            fresh();
            use("candle_champion");
        });
        then(5, this::fresh);
    }

    private List<WaxDouble> doubles() {
        return level.getEntitiesOfClass(WaxDouble.class, player.getBoundingBox().inflate(40));
    }

    private int wax() {
        int count = 0;
        for (BlockPos pos : BlockPos.betweenClosed(FLOOR.offset(-10, 0, -10), FLOOR.offset(10, 8, 24))) if (level.getBlockState(pos).is(Wax.BLOCK)) count++;
        return count;
    }

    private void planLock() {
        sideCamera(7, 4);
        then(5, () -> {
            fresh();
            target = loose(6);
        });
        shot("ceppo", 5, () -> use("candle_lock"), 24);
        then(1, () -> {
            check("the feet are locked", Grip.isHeld(target));
            check("but it can still act", !Helpless.is(target));
            check("and hits harder", target.hasEffect(MobEffects.DAMAGE_BOOST));
            use("doru_kaijo");
        });
        then(3, () -> check("Doru Doru Kaijo frees", !Grip.isHeld(target)));
        then(1, () -> {
            fresh();
            target = loose(6);
            use("candle_lock");
        });
        then(12, () -> Heat.spark(level, target.getBoundingBox()));
        then(3, () -> {
            check("so does fire", !Grip.isHeld(target));
            fresh();
        });
    }

    private void planJacket() {
        sideCamera(6, 4);
        then(5, () -> {
            fresh();
            target = tough(6);
        });
        shot("statua_carica", 5, () -> MoveUse.press(player, move("candle_jacket")), 24);
        shot("statua", 1, () -> MoveUse.release(player), 24);
        then(1, () -> {
            check("a wax statue", Waxed.isWaxed(target) && Helpless.is(target));
            for (int i = 0; i < 3; i++) {
                target.invulnerableTime = 0;
                target.hurt(source("doru_wax", player), 10);
            }
        });
        then(2, () -> check("enough blows break it", !Helpless.is(target)));
        then(1, () -> {
            fresh();
            target = tough(6);
            MoveUse.press(player, move("candle_jacket"));
        });
        then(24, () -> MoveUse.release(player));
        then(8, () -> Heat.spark(level, target.getBoundingBox()));
        then(3, () -> {
            check("fire melts it", !Helpless.is(target));
            fresh();
        });
    }

    private void planHarpoon() {
        sideCamera(9, 6);
        then(5, () -> {
            fresh();
            target = tough(14);
        });
        shot("arpione", 5, () -> use("wax_harpoon"), 16);
        then(1, () -> {
            check("the harpoon hits: " + lost(), lost() > 6);
            fresh();
        });
    }

    private void planWall() {
        sideCamera(9, 3);
        then(5, this::fresh);
        shot("parete", 5, () -> use("candle_wall"), 16);
        then(1, () -> {
            int before = wax();
            check("a wall of wax: " + before, before >= 24);
            level.explode(null, FLOOR.getX() + 0.5, FLOOR.getY() + 2, FLOOR.getZ() + 5.5, 4, Level.ExplosionInteraction.TNT);
            check("an explosion does not break it: " + wax(), wax() == before);
            clear();
            Heat.spread(level, player.getBoundingBox().inflate(6));
            check("fire does", wax() == 0);
        });
        then(1, this::fresh);
    }

    /** Lo scoppio ha bucato il prato. */
    private void clear() {
        fill(FLOOR.offset(-8, -4, -2), FLOOR.offset(8, 0, 14), Blocks.STONE.defaultBlockState());
        level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(20)).forEach(Entity::discard);
    }

    private void planBall() {
        sideCamera(6, 1);
        then(5, this::fresh);
        shot("palla", 5, () -> MoveUse.press(player, move("doru_ball")), 24);
        then(1, () -> {
            check("nothing gets through the wax", !hit(level.damageSources().generic()) && !hit(level.damageSources().explosion(null, null)));
            check("fire melts it", hit(fire()) || !MoveUse.isUsing(player, move("doru_ball")));
        });
        then(2, () -> {
            check("and he is out", !MoveUse.isUsing(player, move("doru_ball")) && hit(level.damageSources().generic()));
            MoveUse.release(player);
            fresh();
        });
    }

    private void planDoubles() {
        sideCamera(9, 0);
        then(5, () -> {
            fresh();
            hold(player, Items.DIAMOND_SWORD);
            target = loose(10);
            target.setTarget(player);
        });
        shot("sosia", 5, () -> use("doru_yakata"), 30);
        then(1, () -> {
            check("four doubles: " + doubles().size(), doubles().size() == 4);
            check("the mob goes for one of them", target.getTarget() instanceof WaxDouble);
            WaxDouble first = doubles().getFirst();
            first.hurt(level.damageSources().generic(), 100);
        });
        then(30, () -> {
            check("one falls: " + doubles().size(), doubles().size() == 3);
            check("and leaves nothing", level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(20)).isEmpty());
            Heat.spark(level, player.getBoundingBox().inflate(12));
        });
        then(3, () -> {
            check("fire melts the others: " + doubles().size(), doubles().isEmpty());
            fresh();
        });
    }

    private void planChampion() {
        sideCamera(5, 0);
        then(5, this::fresh);
        shot("armatura", 5, () -> use("candle_champion"), 24);
        then(1, () -> {
            float armored = taken(level.damageSources().mobAttack(spawnAside()), 10);
            check("the armor takes the blows: " + armored, armored < 7);
            target = tough(2);
            player.setOnGround(false);
            player.fallDistance = 1;
            player.attack(target);
            check("a blow from above ploughs the ground: " + lost(), lost() > 12);
            Heat.spark(level, player.getBoundingBox());
        });
        then(3, () -> {
            check("fire melts the armor", Forms.of(player) == Form.NONE);
            fresh();
        });
    }

    private Mob spawnAside() {
        if (target != null) target.discard();
        target = spawn(3);
        return target;
    }

    private void planService() {
        sideCamera(13, 6);
        then(5, () -> {
            fresh();
            target = tough(9);
            rival = rival(DevilFruit.GOMU, 3);
        });
        shot("candelabro_carica", 5, () -> MoveUse.press(player, move("candle_service")), 44);
        shot("candelabro", 1, () -> MoveUse.release(player), 40);
        then(1, () -> check("the candelabra stands: " + wax(), wax() >= 14));
        then(30, () -> check("who stays slows down, but is no statue yet", !Helpless.is(target)));
        then(20, () -> {
            check("then becomes a statue", Waxed.isWaxed(target));
            check("a player holds out longer", !Helpless.is(rival));
            level.removeBlock(BlockPos.betweenClosedStream(FLOOR.offset(-3, 1, 0), FLOOR.offset(3, 1, 12)).filter(pos -> level.getBlockState(pos).is(Wax.BLOCK))
                    .map(BlockPos::immutable).findFirst().orElse(FLOOR.above()), false);
        });
        then(4, () -> {
            check("without its stem it all melts: " + wax(), wax() == 0);
            leave(rival);
            fresh();
        });
    }
}
