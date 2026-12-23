package crazypiece.fx;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/** Unico ingresso del sistema di effetti per chi scrive una mossa. */
public final class Fx {
    private Fx() {}

    /**
     * Effetto che finisce da solo: pugno, esplosione, fulmine.
     *
     * @param target se presente, l'effetto parte dall'ancora puntato lì e poi resta nel mondo;
     *               se manca, un effetto sul corpo segue il corpo
     */
    public static void burst(ServerLevel level, FxCue cue, FxAnchor anchor, @Nullable Vec3 target, float power) {
        Vec3 origin = switch (anchor) {
            case FxAnchor.Body(int entityId, float lift) -> positionOf(level, entityId, cue);
            case FxAnchor.Ground(int entityId) -> positionOf(level, entityId, cue);
            case FxAnchor.Point point -> point.pos();
        };
        PacketDistributor.sendToPlayersNear(level, null, origin.x, origin.y, origin.z, cue.range(),
                new FxBurst(cue.id(), anchor, Optional.ofNullable(target), power, cue.travelTicks()));
    }

    /** Come {@link #burst}, ma lo vede solo una persona: ciò che sente, non ciò che accade. */
    public static void show(ServerPlayer viewer, FxCue cue, FxAnchor anchor, @Nullable Vec3 target, float power) {
        PacketDistributor.sendToPlayer(viewer, new FxBurst(cue.id(), anchor, Optional.ofNullable(target), power, cue.travelTicks()));
    }

    private static Vec3 positionOf(ServerLevel level, int entityId, FxCue cue) {
        var entity = level.getEntity(entityId);
        if (entity == null) throw new IllegalArgumentException("No entity " + entityId + " for " + cue.id());
        return entity.position();
    }

    /** Effetto che dura: carica, trasformazione, aura. Resta acceso finché non arriva {@link #release}. */
    public static void hold(LivingEntity owner, FxSlot slot, FxCue cue, FxPhase phase, float power) {
        set(owner, slot, new FxHold(cue.id(), phase, power, cue.upright()));
    }

    /** Chiude lo slot; il client riproduce la sezione "release". */
    public static void release(LivingEntity owner, FxSlot slot) {
        set(owner, slot, null);
    }

    private static void set(LivingEntity owner, FxSlot slot, @Nullable FxHold hold) {
        FxHolds before = owner.getData(FxHolds.TYPE);
        FxHolds after = before.with(slot, hold);
        if (!after.equals(before)) owner.setData(FxHolds.TYPE, after);
    }
}
