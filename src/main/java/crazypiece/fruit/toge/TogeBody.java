package crazypiece.fruit.toge;

import crazypiece.combat.Blows;
import net.minecraft.world.damagesource.DamageSource;
import crazypiece.fx.FxHolds;
import crazypiece.fx.FxSlot;
import crazypiece.combat.Hits;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.minecraft.world.entity.LivingEntity;
import crazypiece.move.Motion;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/** Il corpo di Miss Doublefinger: nessuna resistenza, ma chi la tocca con le mani mentre ha fuori gli aculei si punge. */
public final class TogeBody {
    private static final float PRICK = 3;

    private TogeBody() {}

    public static void register(IEventBus gameBus) {
        Motion.when(player -> FxHolds.shows(player, FxSlot.MOVE, TogeFx.SEWING_STINGER), TogeBody::walkOnStilts);
        Motion.when(player -> FxHolds.shows(player, FxSlot.MOVE, TogeFx.STINGER_HEDGEHOG), TogeBody::roll);
        gameBus.addListener((LivingDamageEvent.Post event) -> {
            DamageSource source = event.getSource();
            if (!(event.getEntity() instanceof ServerPlayer owner) || !TogeMoves.hasSpikesOut(owner) || !Hits.isMelee(source)
                    || source.is(TogeMoves.DAMAGE)) return;
            LivingEntity attacker = (LivingEntity) source.getEntity();
            if (!attacker.getMainHandItem().isEmpty()) return;
            Blows.hurt(owner, attacker, TogeMoves.DAMAGE, PRICK);
            Blows.burstAt(owner, TogeFx.PRICK, Blows.centerOf(attacker), 1);
        });
    }

    /** I trampoli la tengono più in alto di un blocco. Sotto un soffitto basso si piegano, non la schiacciano. */
    private static void walkOnStilts(Player who, Vec3 wish) {
        double height = 0;
        while (height < TogeMoves.STILTS && who.level().noCollision(who, who.getBoundingBox().move(0, -height - 0.1, 0))) height += 0.1;
        Vec3 speed = who.getDeltaMovement();
        double lift = height >= TogeMoves.STILTS ? Math.max(speed.y - 0.08, -1) : Math.min((TogeMoves.STILTS - height) * 0.35 + 0.03, 0.35);
        Vec3 flat = speed.multiply(0.6, 0, 0.6).add(wish.scale(0.16));
        who.setDeltaMovement(flat.x, lift, flat.z);
        who.move(MoverType.SELF, who.getDeltaMovement());
        who.resetFallDistance();
    }

    /** Rotola dove guarda, e gira larga. */
    private static void roll(Player who, Vec3 wish) {
        Vec3 speed = who.getDeltaMovement();
        Vec3 flat = speed.multiply(0.88, 0, 0.88).add(Vec3.directionFromRotation(0, who.getYRot()).scale(0.062));
        who.setDeltaMovement(flat.x, Math.max(speed.y - 0.08, -3), flat.z);
        who.move(MoverType.SELF, who.getDeltaMovement());
    }
}
