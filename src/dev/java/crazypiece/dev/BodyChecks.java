package crazypiece.dev;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.client.CameraType;
import crazypiece.CrazyPiece;
import net.minecraft.world.damagesource.DamageSource;
import crazypiece.fruit.DevilFruit;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.util.FakePlayer;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.client.Minecraft;
import crazypiece.move.MoveUse;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.phys.Vec3;

import java.util.function.Consumer;
import java.util.function.Predicate;

/** Attrezzi per provare i frutti che cambiano il corpo: colpi di ogni natura, muri, conti dei danni. */
abstract class BodyChecks extends FruitChecks {
    private float before;

    BodyChecks(DevilFruit fruit) {
        this(fruit, false);
    }

    BodyChecks(DevilFruit fruit, boolean rogia, String... saved) {
        super(fruit, rogia, saved);
    }

    /** Prato di pietra largo, senza nulla sopra. */
    final void clearGround() {
        then(5, () -> {
            stand();
            fill(FLOOR.offset(-24, 1, -24), FLOOR.offset(24, 12, 40), Blocks.AIR.defaultBlockState());
            fill(FLOOR.offset(-24, 0, -24), FLOOR.offset(24, 0, 40), Blocks.STONE.defaultBlockState());
        });
    }

    /** Pronto per la prossima prova: fermo, umano, senza ricariche né nemici. */
    final void fresh() {
        stand();
        forgetCooldowns();
        Forms.set(player, Form.NONE);
        player.removeAllEffects();
        player.clearFire();
        hold(player, Items.AIR);
        if (target != null) target.discard();
        target = null;
    }

    final float lost() {
        return TOUGH - target.getHealth();
    }

    /** Quanto toglie quel colpo al giocatore, senza armatura. */
    final float taken(DamageSource source, float amount) {
        player.setHealth(player.getMaxHealth());
        player.invulnerableTime = 0;
        player.hurt(source, amount);
        float lost = player.getMaxHealth() - player.getHealth();
        player.setHealth(player.getMaxHealth());
        return lost;
    }

    /** Il colpo di un mob con quell'oggetto in mano. */
    final DamageSource blow(LivingEntity attacker, Item weapon) {
        hold(attacker, weapon);
        return level.damageSources().mobAttack(attacker);
    }

    final DamageSource arrow(LivingEntity shooter) {
        return level.damageSources().arrow(EntityType.ARROW.create(level), shooter);
    }

    final DamageSource fire() {
        return level.damageSources().inFire();
    }

    final DamageSource source(String type, LivingEntity attacker) {
        return level.damageSources().source(ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id(type)), attacker);
    }

    static boolean near(float value, float wanted) {
        return Math.abs(value - wanted) < 0.15f;
    }

    /** Un muro davanti, a {@code distance} blocchi, spesso {@code thick}. */
    final void wall(Block block, int distance, int thick) {
        fill(FLOOR.offset(-3, 1, distance), FLOOR.offset(3, 5, distance + thick - 1), block.defaultBlockState());
    }

    final void noWall() {
        fill(FLOOR.offset(-24, 1, -10), FLOOR.offset(24, 12, 40), Blocks.AIR.defaultBlockState());
    }

    /** Lancia un proiettile da {@code from}, relativo al centro, dritto verso Z che cala o cresce. */
    final <T extends Projectile> T shoot(EntityType<T> type, Vec3 from, Vec3 speed) {
        T shot = type.create(level);
        Vec3 at = Vec3.atBottomCenterOf(FLOOR).add(from);
        shot.moveTo(at.x, at.y, at.z);
        shot.setDeltaMovement(speed);
        shot.hasImpulse = true;
        level.addFreshEntity(shot);
        return shot;
    }

    /** Il giocatore cammina davvero, con il tasto premuto. Minecraft lo ascolta solo se la telecamera è la sua. */
    static void walk(boolean on) {
        onClient(() -> {
            if (on) Minecraft.getInstance().setCameraEntity(Minecraft.getInstance().player);
            Minecraft.getInstance().options.keyUp.setDown(on);
        });
    }

    /**
     * Una mossa su chi ha un altro frutto, per la tabella degli incontri.
     *
     * @param hold per quanti tick resta premuto il tasto
     */
    final void against(DevilFruit other, int distance, String move, int hold, int wait, Consumer<FakePlayer> ready, String what, Predicate<Float> right) {
        part(() -> {
            FakePlayer[] rival = {null};
            float[] full = {0};
            then(25, () -> {
                fresh();
                rival[0] = rival(other, distance);
                ready.accept(rival[0]);
                full[0] = rival[0].getHealth();
                MoveUse.press(player, move(move));
            });
            then(hold, () -> MoveUse.release(player));
            then(wait, () -> {
                float lost = full[0] - rival[0].getHealth();
                check(what + ": " + lost, right.test(lost));
                leave(rival[0]);
            });
        }, move);
    }

    /** Un rivale nasce di spalle: così spara al giocatore. */
    final FakePlayer facing(FakePlayer rival) {
        rival.moveTo(rival.getX(), rival.getY(), rival.getZ(), 180, 0);
        rival.setYHeadRot(180);
        return rival;
    }

    final void view(String name, CameraType from, int delay, Runnable ready) {
        part(() -> {
            then(5, () -> {
                onClient(() -> Minecraft.getInstance().setCameraEntity(Minecraft.getInstance().player));
                camera(from);
                ready.run();
            });
            shot(name, delay, () -> {}, 4);
        }, name);
    }

    final void remember(float value) {
        before = value;
    }

    final float remembered() {
        return before;
    }
}
