package crazypiece.fruit.kiro;

import crazypiece.combat.BodyTrait;
import crazypiece.fruit.DevilFruit;
import net.neoforged.neoforge.event.level.ExplosionKnockbackEvent;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import crazypiece.move.Motion;
import net.minecraft.world.entity.MoverType;
import crazypiece.combat.PerBody;
import net.minecraft.world.entity.player.Player;
import crazypiece.fruit.Toughness;
import net.minecraft.world.phys.Vec3;

import java.util.Map;

/** Il peso di Miss Valentine cambia, la durezza no: ogni colpo la ferisce. Le proprie cadute no. */
public final class KiroBody {
    private static final double CLIMB = 16;
    private static final double RISE = 0.42;
    /** Da dove è partita ogni salita, e l'ultimo tick in cui era leggera. */
    private static final Map<Player, double[]> CLIMBS = PerBody.map();

    private KiroBody() {}

    public static void register(IEventBus gameBus) {
        BodyTrait.LIGHT.declare(body -> Forms.of(body) == Form.KIRO_LIGHT);
        Motion.when(player -> Forms.of(player) == Form.KIRO_LIGHT, KiroBody::drift);
        Motion.when(player -> Forms.of(player) == Form.KIRO_HEAVY, KiroBody::plummet);
        gameBus.addListener((LivingFallEvent event) -> {
            if (Toughness.has(event.getEntity(), DevilFruit.KIRO)) event.setDamageMultiplier(0);
        });
        gameBus.addListener((LivingKnockBackEvent event) -> {
            if (BodyTrait.LIGHT.isOf(event.getEntity())) event.setStrength(event.getStrength() * (float) BodyTrait.LIGHT_PUSH);
        });
        gameBus.addListener((ExplosionKnockbackEvent event) -> {
            if (event.getAffectedEntity() instanceof LivingEntity body && BodyTrait.LIGHT.isOf(body)) {
                event.setKnockbackVelocity(event.getKnockbackVelocity().scale(BodyTrait.LIGHT_PUSH));
            }
        });
    }

    /** L'ombrello la porta su, poi plana. Una spinta la fa volare via, e l'aria la frena piano. */
    private static void drift(Player who, Vec3 wish) {
        double[] climb = CLIMBS.get(who);
        if (climb == null || who.tickCount - climb[1] > 2) CLIMBS.put(who, climb = new double[]{who.getY(), who.tickCount, 1});
        climb[1] = who.tickCount;
        if (who.getY() - climb[0] >= CLIMB || who.verticalCollision && !who.onGround()) climb[2] = 0;
        Vec3 speed = who.getDeltaMovement();
        double up = climb[2] == 1 ? Math.max(speed.y * 0.95, RISE) : Math.max(speed.y * 0.93 - 0.02, -0.12);
        Vec3 flat = speed.multiply(0.95, 0, 0.95).add(wish.scale(0.022));
        who.setDeltaMovement(flat.x, up, flat.z);
        who.move(MoverType.SELF, who.getDeltaMovement());
        who.resetFallDistance();
    }

    /** Diecimila chili non si sterzano: è il limite più citato del frutto. */
    private static void plummet(Player who, Vec3 wish) {
        who.setDeltaMovement(0, Math.max(who.getDeltaMovement().y - 0.4, -3), 0);
        who.move(MoverType.SELF, who.getDeltaMovement());
    }
}
