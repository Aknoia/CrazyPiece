package crazypiece.fruit.gomu;

import crazypiece.combat.BodyTrait;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.tags.DamageTypeTags;
import crazypiece.fruit.DevilFruit;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.neoforge.event.entity.EntityStruckByLightningEvent;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.fx.Fx;
import crazypiece.fx.FxAnchor;
import crazypiece.combat.HitTrait;
import crazypiece.combat.Hits;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import crazypiece.combat.Wound;

/** Il corpo di gomma: pugni, cadute e fulmini non gli fanno niente, ma i colpi lo spostano. Lame, punte e Ambizione lo feriscono. */
public final class GomuBody {
    private static final float MIN_BOUNCE = 3;
    private static final double MAX_BOUNCE = 1.1;
    private static final double MAX_BOUNDMAN_BOUNCE = 1.8;

    private GomuBody() {}

    public static void register(IEventBus gameBus) {
        BodyTrait.SWOLLEN.declare(GomuMoves::isInflated);
        gameBus.addListener((LivingIncomingDamageEvent event) -> {
            if (!(event.getEntity() instanceof ServerPlayer player) || !isRubber(player)) return;
            DamageSource source = event.getSource();
            if (source.is(DamageTypeTags.IS_LIGHTNING)) {
                event.setCanceled(true);
            } else if (Wound.of(source) == Wound.BLUNT && !HitTrait.reachesRogia(source)) {
                event.setCanceled(true);
                if (source.getDirectEntity() != null) bend(player, source.getDirectEntity());
            }
        });
        gameBus.addListener((EntityStruckByLightningEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player && isRubber(player)) event.setCanceled(true);
        });
        gameBus.addListener((ProjectileImpactEvent event) -> {
            if (event.getRayTraceResult() instanceof EntityHitResult hit && hit.getEntity() instanceof ServerPlayer player
                    && isRubber(player) && GomuMoves.isInflated(player)) {
                event.setCanceled(true);
                GomuMoves.sendBack(player, event.getProjectile());
            }
        });
        // A stomaco pieno la vita tornerebbe più in fretta di quanto il Gear 2 la consumi, e il suo limite sparirebbe.
        gameBus.addListener((LivingHealEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player && Forms.of(player) == Form.GEAR_SECOND) event.setCanceled(true);
        });
        gameBus.addListener(GomuBody::bounce);
    }

    static boolean isRubber(ServerPlayer player) {
        return DevilFruit.of(player) == DevilFruit.GOMU && DevilFruit.isActive(player);
    }

    /** La gomma assorbe il colpo, non la spinta. */
    private static void bend(ServerPlayer player, Entity attacker) {
        if (player.invulnerableTime > 10) return;
        player.invulnerableTime = 20;
        Vec3 away = player.position().subtract(attacker.position()).multiply(1, 0, 1).normalize();
        Hits.push(player, away.scale(0.35).add(0, 0.12, 0));
        Fx.burst(player.serverLevel(), GomuFx.BOING, new FxAnchor.Body(player.getId()), null, 1);
    }

    /** Accovacciarsi vuol dire atterrare e basta. */
    private static void bounce(LivingFallEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !isRubber(player)) return;
        event.setDamageMultiplier(0);
        if (event.getDistance() < MIN_BOUNCE || player.isShiftKeyDown()) return;
        double highest = Forms.of(player) == Form.GEAR_FOURTH ? MAX_BOUNDMAN_BOUNCE : MAX_BOUNCE;
        Vec3 speed = player.getKnownMovement();
        player.setDeltaMovement(speed.x, Math.min(0.3 + event.getDistance() * 0.05, highest), speed.z);
        player.hurtMarked = true;
        Fx.burst(player.serverLevel(), GomuFx.BOING, new FxAnchor.Body(player.getId()), null, 1.4f);
    }
}
