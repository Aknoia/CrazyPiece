package crazypiece.fruit.doru;

import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import crazypiece.combat.Blows;
import net.minecraft.tags.DamageTypeTags;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.fx.FxHolds;
import crazypiece.fx.FxSlot;
import crazypiece.combat.Heat;
import crazypiece.combat.Hits;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import crazypiece.move.Motion;
import crazypiece.move.MoveUse;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.minecraft.world.phys.Vec3;

/** Galdino è di carne: ciò che resiste è la cera che ha intorno. */
public final class DoruBody {
    private DoruBody() {}

    public static void register(IEventBus gameBus) {
        Waxed.register(gameBus);
        gameBus.addListener((LivingIncomingDamageEvent event) -> {
            LivingEntity owner = event.getEntity();
            if (owner.level().isClientSide || !MoveUse.isUsing(owner, DoruMoves.DORU_BALL) || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
            if (event.getSource().is(Heat.DAMAGE)) MoveUse.interrupt(owner);
            else event.setCanceled(true);
        });
        gameBus.addListener((LivingDamageEvent.Post event) -> {
            LivingEntity owner = event.getEntity();
            if (Forms.of(owner) == Form.DORU_CHAMPION && event.getSource().is(Heat.DAMAGE)) melted(owner);
        });
        gameBus.addListener((PlayerTickEvent.Post event) -> {
            Player owner = event.getEntity();
            if (!owner.level().isClientSide && Forms.of(owner) == Form.DORU_CHAMPION
                    && (owner.isOnFire() || Heat.isHot(Hits.level(owner), owner.getBoundingBox()))) melted(owner);
        });
        // Champ-Fight: Pflug, capitolo 125: il pugno dall'alto ara il terreno.
        gameBus.addListener((AttackEntityEvent event) -> {
            Player owner = event.getEntity();
            if (owner.level().isClientSide || Forms.of(owner) != Form.DORU_CHAMPION || owner.onGround() || owner.fallDistance <= 0) return;
            Vec3 at = event.getTarget().position();
            Blows.burstAt(owner, DoruFx.PLOUGH, at, 1);
            Blows.blast(owner, at.add(0, 0.5, 0), 3, DoruMoves.DAMAGE, 8, 0.7, 0.35);
            // Il pugno arriva nello stesso istante: senza questo Minecraft conterebbe solo il più forte dei due.
            event.getTarget().invulnerableTime = 0;
        });
        Motion.when(player -> FxHolds.shows(player, FxSlot.MOVE, DoruFx.DORU_BALL), Motion::stay);
    }

    private static void melted(LivingEntity owner) {
        Forms.set(owner, Form.NONE);
        Blows.burst(owner, DoruFx.MELT, null, 1.4f);
    }
}
