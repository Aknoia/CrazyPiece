package crazypiece.fruit.ope;

import crazypiece.combat.Hits;
import crazypiece.combat.Ongoing;
import crazypiece.data.SavedData;
import crazypiece.fruit.DevilFruit;
import crazypiece.fx.Fx;
import crazypiece.fx.FxAnchor;
import crazypiece.fx.FxCue;
import crazypiece.level.Reserve;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.Nullable;

/**
 * La stanza di Law, capitolo 504. Resta dove è nata e appartiene a chi l'ha aperta: è un suo dato, così la conosce anche chi
 * arriva dopo e finisce con lui. Non si salva.
 */
public record Room(Vec3 center, float radius) {
    private static final Room CLOSED = new Room(Vec3.ZERO, 0);
    private static final StreamCodec<ByteBuf, Room> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.DOUBLE, room -> room.center.x, ByteBufCodecs.DOUBLE, room -> room.center.y,
            ByteBufCodecs.DOUBLE, room -> room.center.z, ByteBufCodecs.FLOAT, Room::radius,
            (x, y, z, radius) -> new Room(new Vec3(x, y, z), radius));
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Room>> TYPE =
            SavedData.registerVisible("room", () -> CLOSED, STREAM_CODEC);

    private static final int TICKS_BETWEEN_COSTS = 20;
    /** Vigore al secondo per ogni blocco di raggio: 24 blocchi durano mezzo minuto, 8 quasi un minuto e mezzo. */
    private static final double COST = 0.15;
    private static final int TICKS_BETWEEN_HUMS = 60;

    static void load() {}

    public static @Nullable Room of(Entity owner) {
        Room room = owner.getExistingData(TYPE).orElse(CLOSED);
        return room.radius > 0 ? room : null;
    }

    public boolean contains(Vec3 spot) {
        return spot.distanceToSqr(center) <= radius * radius;
    }

    public boolean contains(Entity body) {
        return contains(body.getBoundingBox().getCenter());
    }

    AABB box() {
        return AABB.ofSize(center, radius * 2, radius * 2, radius * 2);
    }

    static void open(LivingEntity owner, float radius) {
        var room = new Room(owner.getBoundingBox().getCenter(), radius);
        var level = Hits.level(owner);
        owner.setData(TYPE, room);
        burst(owner, OpeFx.ROOM, room);
        Ongoing.start(age -> {
            if (of(owner) != room) return true;
            if (!owner.isAlive() || owner.isRemoved() || owner.level() != level || !room.contains(owner)
                    || owner instanceof Player && !DevilFruit.isActive(owner) || !room.isPaid(owner, age)) {
                close(owner);
                return true;
            }
            if (age % TICKS_BETWEEN_HUMS == TICKS_BETWEEN_HUMS - 1) burst(owner, OpeFx.ROOM_HUM, room);
            return false;
        });
    }

    private boolean isPaid(LivingEntity owner, int age) {
        return age % TICKS_BETWEEN_COSTS != 0 || Reserve.VIGOR.drain(owner, COST * radius, TICKS_BETWEEN_COSTS);
    }

    static void close(LivingEntity owner) {
        Room room = of(owner);
        if (room == null) return;
        owner.setData(TYPE, CLOSED);
        if (!owner.level().isClientSide) burst(owner, OpeFx.ROOM_CLOSE, room);
    }

    private static void burst(LivingEntity owner, FxCue cue, Room room) {
        Fx.burst(Hits.level(owner), cue, new FxAnchor.Point(room.center, 0, 0), null, 1);
    }
}
