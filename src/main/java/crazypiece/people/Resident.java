package crazypiece.people;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Un personaggio con un lavoro, fermo al suo posto. Non si può ferire e il clic destro apre la schermata del suo lavoro. */
public final class Resident extends Mob {
    private static final EntityDataAccessor<Integer> SHOWN_JOB = SynchedEntityData.defineId(Resident.class, EntityDataSerializers.INT);
    private static final int HOME_CHECK_TICKS = 20;

    /** Solo sul server. Il client conosce {@link #shownJob}. */
    private Job job = Job.MERCHANT;
    private @Nullable Vec3 home;

    Resident(EntityType<? extends Resident> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    public static Resident place(ServerLevel level, Job job, Vec3 where, float yaw) {
        var resident = new Resident(People.RESIDENT.get(), level);
        resident.job = job;
        resident.entityData.set(SHOWN_JOB, job.shown().ordinal());
        resident.home = where;
        resident.moveTo(where.x, where.y, where.z, yaw, 0);
        resident.yBodyRot = resident.yHeadRot = yaw;
        level.addFreshEntity(resident);
        return resident;
    }

    /** Sul server, il lavoro vero. */
    public Job job() {
        return job;
    }

    public Job shownJob() {
        return Job.values()[entityData.get(SHOWN_JOB)];
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 8, 1));
        goalSelector.addGoal(2, new RandomLookAroundGoal(this));
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (player instanceof ServerPlayer talker && People.near(talker, getId()).isPresent()) {
            getLookControl().setLookAt(player);
            People.show(talker, this, true);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    /** Una mossa lo può spostare, non portare via. */
    @Override
    public void tick() {
        super.tick();
        if (home != null && !level().isClientSide && tickCount % HOME_CHECK_TICKS == 0 && position().distanceToSqr(home) > 0.25) {
            setDeltaMovement(Vec3.ZERO);
            teleportTo(home.x, home.y, home.z);
        }
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || super.isInvulnerableTo(source);
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity other) {}

    @Override
    protected boolean canRide(Entity vehicle) {
        return false;
    }

    @Override
    public boolean canUsePortal(boolean allowPassengers) {
        return false;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    protected Component getTypeName() {
        return shownJob().title();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SHOWN_JOB, 0);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("job", job.getSerializedName());
        if (home != null) tag.put("home", Vec3.CODEC.encodeStart(NbtOps.INSTANCE, home).getOrThrow());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        job = Job.CODEC.parse(NbtOps.INSTANCE, tag.get("job")).result().orElse(Job.MERCHANT);
        entityData.set(SHOWN_JOB, job.shown().ordinal());
        home = Vec3.CODEC.parse(NbtOps.INSTANCE, tag.get("home")).result().orElse(null);
    }
}
