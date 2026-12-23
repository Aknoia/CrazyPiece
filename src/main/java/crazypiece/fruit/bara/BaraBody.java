package crazypiece.fruit.bara;

import crazypiece.move.Aim;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import crazypiece.combat.Blows;
import net.minecraft.world.damagesource.DamageSource;
import crazypiece.fruit.DevilFruit;
import net.minecraft.world.phys.EntityHitResult;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.combat.Hits;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import crazypiece.move.Motion;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.minecraft.server.level.ServerPlayer;
import crazypiece.fruit.Toughness;
import net.minecraft.world.phys.Vec3;
import crazypiece.combat.Wound;

import java.util.Map;

/** Il corpo a pezzi di Buggy: le lame passano e non lasciano ferite, capitolo 9. Pugni, spari, fuoco e Ambizione sì. */
public final class BaraBody {
    /** Quanto sente un colpo solo quando il corpo è un nugolo. */
    private static final float SCATTERED = 0.25f;
    private static final double HEAD = 0.35;

    private BaraBody() {}

    public static void register(IEventBus gameBus) {
        Motion.when(player -> BaraPiece.of(player, BaraPiece.Kind.LEGS) != null, Motion::stay);
        new Toughness(DevilFruit.BARA, Toughness.of(Map.of(Wound.CUT, 0f, Wound.PIERCE, 0f)),
                (player, source) -> Blows.burst(player, BaraFx.SNAP, null, 0.7f)).register(gameBus);
        // Senza la mano, o piegato a macchinina, non si colpisce.
        gameBus.addListener((AttackEntityEvent event) -> {
            if (BaraPiece.of(event.getEntity(), BaraPiece.Kind.HAND) != null || Forms.of(event.getEntity()) == Form.BARA_CAR) event.setCanceled(true);
        });
        gameBus.addListener((LivingIncomingDamageEvent event) -> {
            if (!(event.getEntity() instanceof ServerPlayer player) || event.getSource().getDirectEntity() == null) return;
            if (BaraMoves.isScattered(player) && Wound.of(event.getSource()) != Wound.BLAST) event.setAmount(event.getAmount() * SCATTERED);
            else if (BaraMoves.isHeadless(player) && isAimedAtHead(player, event.getSource())) event.setCanceled(true);
        });
        gameBus.addListener((ProjectileImpactEvent event) -> {
            if (event.getRayTraceResult() instanceof EntityHitResult hit && hit.getEntity() instanceof ServerPlayer player
                    && BaraMoves.isHeadless(player) && passesHead(player, event.getProjectile().position().y)) event.setCanceled(true);
        });
    }

    private static boolean passesHead(LivingEntity owner, double height) {
        return height > owner.getEyeY() - HEAD;
    }

    /** Di un giocatore si segue lo sguardo; un mob basso o alto quanto lui colpisce il corpo. */
    private static boolean isAimedAtHead(LivingEntity owner, DamageSource source) {
        if (!Hits.isMelee(source)) return false;
        LivingEntity attacker = (LivingEntity) source.getEntity();
        Vec3 eye = attacker.getEyePosition();
        double far = owner.position().subtract(eye).horizontalDistance() - owner.getBbWidth() / 2;
        Vec3 look = Aim.look(attacker);
        double flat = look.horizontalDistance();
        return flat > 0.1 && passesHead(owner, eye.y + look.y / flat * far);
    }
}
