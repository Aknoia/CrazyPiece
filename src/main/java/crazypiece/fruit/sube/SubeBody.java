package crazypiece.fruit.sube;

import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import crazypiece.combat.Blows;
import crazypiece.combat.BodyTrait;
import net.minecraft.world.damagesource.DamageSource;
import crazypiece.fruit.DevilFruit;
import net.minecraft.world.phys.EntityHitResult;
import crazypiece.fruit.Forms;
import crazypiece.combat.Hits;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.world.entity.LivingEntity;
import crazypiece.move.Motion;
import net.minecraft.util.Mth;
import crazypiece.combat.PerBody;
import net.minecraft.world.entity.projectile.Projectile;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.minecraft.server.level.ServerPlayer;
import crazypiece.fruit.Toughness;
import net.minecraft.world.phys.Vec3;
import crazypiece.combat.Wound;

import java.util.Map;
import java.util.Set;

/** La pelle di Alvida: armi, pugni e proiettili scivolano via, capitolo 98. Ciò che non colpisce la pelle la ferisce. */
public final class SubeBody {
    private static final float DEFLECTION = 40 * Mth.DEG_TO_RAD;
    /** Un colpo già deviato non la tocca più: le scivola lungo il fianco e prosegue. */
    private static final Set<Projectile> DEFLECTED = PerBody.set();

    private SubeBody() {}

    public static void register(IEventBus gameBus) {
        BodyTrait.SLIPPERY.declare(SubeBody::isSmooth);
        Motion.when(player -> SubeSlide.isSliding(Forms.of(player)), SubeSlide::travel);
        new Toughness(DevilFruit.SUBE, Toughness.of(Map.of(Wound.BLUNT, 0f, Wound.CUT, 0f, Wound.PIERCE, 0f, Wound.SHOT, 0f)),
                SubeBody::slip).register(gameBus);
        gameBus.addListener((ProjectileImpactEvent event) -> {
            Projectile projectile = event.getProjectile();
            // Una palla di fuoco non scivola: brucia.
            if (!(event.getRayTraceResult() instanceof EntityHitResult hit) || !(hit.getEntity() instanceof ServerPlayer player)
                    || !isSmooth(player) || projectile instanceof AbstractHurtingProjectile) return;
            event.setCanceled(true);
            if (DEFLECTED.add(projectile)) deflect(player, projectile);
        });
    }

    private static boolean isSmooth(LivingEntity body) {
        return Toughness.has(body, DevilFruit.SUBE);
    }

    /** Dal lato in cui l'ha presa: chi la sfiora a destra devia a destra. */
    private static void deflect(ServerPlayer player, Projectile projectile) {
        Vec3 speed = projectile.getDeltaMovement(), off = projectile.position().subtract(player.position());
        boolean left = speed.x * off.z - speed.z * off.x < 0;
        Vec3 way = speed.yRot(left ? DEFLECTION : -DEFLECTION);
        projectile.setDeltaMovement(way);
        projectile.setYRot((float) (Mth.atan2(way.x, way.z) * Mth.RAD_TO_DEG));
        projectile.hasImpulse = true;
        projectile.hurtMarked = true;
        Blows.burstAt(player, SubeFx.SLIP, projectile.position(), 1);
    }

    /** Chi colpisce in mischia perde l'appoggio e finisce un passo oltre. */
    private static void slip(ServerPlayer player, DamageSource source) {
        Blows.burst(player, SubeFx.SLIP, null, 1);
        if (!Hits.isMelee(source)) return;
        LivingEntity attacker = (LivingEntity) source.getEntity();
        Vec3 past = player.position().subtract(attacker.position()).multiply(1, 0, 1).normalize().yRot(0.45f);
        Hits.push(attacker, past.scale(0.55).add(0, 0.05, 0));
    }
}
