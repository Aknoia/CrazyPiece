package crazypiece.combat;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.Set;

/** L'unico modo per spostare qualcuno all'istante: mai dentro un muro, mai fuori dal mondo. */
public final class Relocate {
    private static final double STEP = 0.5;
    /** Quanto si può alzare il punto, per arrivare in cima a un gradino o a un pendio. */
    private static final double MAX_RISE = 1.5;

    private Relocate() {}

    /**
     * Porta i piedi in {@code wanted} o, se lì non c'è spazio, nel punto libero più vicino tornando verso la partenza.
     *
     * @return dove è arrivato; vuoto se non si è mosso
     */
    public static Optional<Vec3> move(LivingEntity who, Vec3 wanted, float yaw, float pitch) {
        Vec3 from = who.position();
        double distance = from.distanceTo(wanted);
        for (double back = 0; back < distance; back += STEP) {
            Vec3 spot = wanted.lerp(from, back / distance);
            for (double rise = 0; rise <= MAX_RISE; rise += STEP) {
                Vec3 feet = spot.add(0, rise, 0);
                if (!isFree(who, feet)) continue;
                who.stopRiding();
                who.teleportTo((ServerLevel) who.level(), feet.x, feet.y, feet.z, Set.<RelativeMovement>of(), yaw, pitch);
                who.setDeltaMovement(Vec3.ZERO);
                who.resetFallDistance();
                return Optional.of(feet);
            }
        }
        return Optional.empty();
    }

    /** Scambia due corpi solo se tutti e due hanno spazio: altrimenti non si muove nessuno. */
    public static boolean swap(Entity one, Entity other) {
        Vec3 toOther = spotNear(one, other.position()), toOne = spotNear(other, one.position());
        if (toOther == null || toOne == null) return false;
        put(one, toOther);
        put(other, toOne);
        return true;
    }

    private static @Nullable Vec3 spotNear(Entity who, Vec3 wanted) {
        for (double rise = 0; rise <= MAX_RISE; rise += STEP) {
            if (isFree(who, wanted.add(0, rise, 0))) return wanted.add(0, rise, 0);
        }
        return null;
    }

    private static void put(Entity who, Vec3 feet) {
        who.stopRiding();
        who.teleportTo((ServerLevel) who.level(), feet.x, feet.y, feet.z, Set.<RelativeMovement>of(), who.getYRot(), who.getXRot());
        who.setDeltaMovement(Vec3.ZERO);
        who.resetFallDistance();
    }

    private static boolean isFree(Entity who, Vec3 feet) {
        AABB body = who.getDimensions(who.getPose()).makeBoundingBox(feet);
        var level = who.level();
        return body.minY >= level.getMinBuildHeight() && level.getWorldBorder().isWithinBounds(body)
                && level.hasChunksAt((int) Math.floor(body.minX), (int) Math.floor(body.minZ), (int) Math.floor(body.maxX),
                (int) Math.floor(body.maxZ)) && level.noCollision(who, body);
    }
}
