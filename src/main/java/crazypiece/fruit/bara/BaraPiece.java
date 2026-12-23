package crazypiece.fruit.bara;

import net.minecraft.nbt.CompoundTag;
import crazypiece.CrazyPiece;
import net.minecraft.world.damagesource.DamageSource;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import crazypiece.fruit.DevilFruit;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import crazypiece.combat.PerBody;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.phys.Vec3;

import java.util.EnumMap;
import java.util.Map;

/**
 * Un pezzo di Buggy lontano dal corpo. È un'entità vera: chi la colpisce fa male a lui, e si vede anche quando lui è fuori
 * dallo schermo. L'oggetto impugnato resta nel suo inventario e qui si disegna soltanto, quindi non si può duplicare. Non si
 * salva: se il mondo si chiude il pezzo è già tornato.
 */
public final class BaraPiece extends Entity {
    public enum Kind { HAND, FOREARM, LEGS }

    /** Decide dove va il pezzo, sul server. */
    interface Errand {
        /** @return vero quando è tornato al suo posto */
        boolean tick(BaraPiece piece, LivingEntity owner);

        default void hurt(BaraPiece piece, LivingEntity owner) {}
    }

    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, CrazyPiece.ID);
    public static final DeferredHolder<EntityType<?>, EntityType<BaraPiece>> TYPE = TYPES.register("bara_piece",
            () -> EntityType.Builder.<BaraPiece>of(BaraPiece::new, MobCategory.MISC).sized(0.5f, 0.5f).clientTrackingRange(8)
                    .updateInterval(1).noSave().noSummon().fireImmune().build("bara_piece"));
    private static final EntityDataAccessor<Integer> OWNER = SynchedEntityData.defineId(BaraPiece.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(BaraPiece.class, EntityDataSerializers.INT);
    /** I pezzi fuori posto di ognuno. */
    private static final Map<Entity, Map<Kind, BaraPiece>> AWAY = PerBody.map();
    /** Nel manga sono 200 "Bara Bara", una misura senza metri. */
    private static final double LEASH = 24;
    private static final float SHARED_PAIN = 0.5f;

    private @Nullable Errand errand;

    private BaraPiece(EntityType<?> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
    }

    static BaraPiece send(LivingEntity owner, Kind kind, Vec3 from, Errand errand) {
        var piece = new BaraPiece(TYPE.get(), owner.level());
        piece.entityData.set(OWNER, owner.getId());
        piece.entityData.set(KIND, kind.ordinal());
        piece.errand = errand;
        piece.moveTo(from.x, from.y, from.z, owner.getYRot(), owner.getXRot());
        note(owner, piece);
        owner.level().addFreshEntity(piece);
        return piece;
    }

    private static void note(Entity owner, BaraPiece piece) {
        AWAY.computeIfAbsent(owner, body -> new EnumMap<>(Kind.class)).put(piece.kind(), piece);
    }

    /** Il pezzo che manca adesso a quel corpo. Lo sa anche il client. */
    public static @Nullable BaraPiece of(Entity owner, Kind kind) {
        var away = AWAY.get(owner);
        BaraPiece piece = away == null ? null : away.get(kind);
        // Chi cambia mondo ha di nuovo tutto: il pezzo rimasto di là è fermo, e sparisce appena quel mondo riparte.
        return piece == null || piece.isRemoved() || piece.level() != owner.level() ? null : piece;
    }

    public @Nullable LivingEntity owner() {
        return level().getEntity(entityData.get(OWNER)) instanceof LivingEntity living ? living : null;
    }

    public Kind kind() {
        return Kind.values()[entityData.get(KIND)];
    }

    @Nullable Errand errand() {
        return errand;
    }

    /** Va verso un punto e ci guarda. @return vero se è arrivato */
    boolean fly(Vec3 to, double speed) {
        Vec3 way = to.subtract(position());
        boolean arrived = way.length() <= speed;
        Vec3 next = arrived ? to : position().add(way.normalize().scale(speed));
        if (way.length() > 0.05) {
            setYRot((float) (Mth.atan2(-way.x, way.z) * Mth.RAD_TO_DEG));
            setXRot((float) (-Mth.atan2(way.y, way.horizontalDistance()) * Mth.RAD_TO_DEG));
        }
        setPos(next);
        return arrived;
    }

    @Override
    public void tick() {
        super.tick();
        LivingEntity owner = owner();
        if (level().isClientSide) {
            if (owner != null) note(owner, this);
            return;
        }
        // Se lui muore, esce, cambia mondo o finisce in acqua, il pezzo è di nuovo attaccato: non resta mai in giro.
        if (errand == null || owner == null || !owner.isAlive() || owner.isRemoved() || !DevilFruit.isActive(owner)
                || distanceTo(owner) > LEASH + 8 || errand.tick(this, owner)) discard();
    }

    boolean isTooFar(LivingEntity owner) {
        return distanceTo(owner) > LEASH;
    }

    /** Un pezzo lontano fa male lo stesso, la metà. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        LivingEntity owner = owner();
        if (level().isClientSide || owner == null || errand == null || source.getEntity() == owner || source.getEntity() == null) return false;
        owner.invulnerableTime = 0;
        errand.hurt(this, owner);
        return owner.hurt(source, amount * SHARED_PAIN);
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(OWNER, 0);
        builder.define(KIND, 0);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}
}
