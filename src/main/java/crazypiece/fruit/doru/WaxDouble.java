package crazypiece.fruit.doru;

import net.minecraft.world.entity.ai.attributes.Attributes;
import crazypiece.combat.Blows;
import crazypiece.CrazyPiece;
import net.minecraft.world.damagesource.DamageSource;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import crazypiece.combat.Heat;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.phys.Vec3;

/**
 * Un sosia di cera. Porta copie disegnate di ciò che il padrone ha addosso, che non cadono mai. Non si salva: se il mondo si chiude è
 * già sciolto.
 */
public final class WaxDouble extends PathfinderMob {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, CrazyPiece.ID);
    public static final DeferredHolder<EntityType<?>, EntityType<WaxDouble>> TYPE = TYPES.register("wax_double",
            () -> EntityType.Builder.<WaxDouble>of(WaxDouble::new, MobCategory.MISC).sized(0.6f, 1.8f).eyeHeight(1.62f).clientTrackingRange(8)
                    .noSave().noSummon().build("wax_double"));
    private static final EntityDataAccessor<Integer> OWNER = SynchedEntityData.defineId(WaxDouble.class, EntityDataSerializers.INT);
    private static final int LASTS = 300;

    private WaxDouble(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
        modBus.addListener((EntityAttributeCreationEvent event) -> event.put(TYPE.get(), createMobAttributes()
                .add(Attributes.MAX_HEALTH, 12).add(Attributes.MOVEMENT_SPEED, 0.3).build()));
    }

    /** @param walks alcuni stanno fermi, come statue in un salone */
    static @Nullable WaxDouble make(LivingEntity owner, Vec3 feet, boolean walks) {
        var twin = new WaxDouble(TYPE.get(), owner.level());
        twin.moveTo(feet.x, feet.y, feet.z, owner.getYRot(), 0);
        twin.setYHeadRot(owner.getYRot());
        if (!owner.level().noCollision(twin)) return null;
        twin.entityData.set(OWNER, owner.getId());
        twin.setCustomName(owner.getName());
        twin.setCustomNameVisible(true);
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack worn = owner.getItemBySlot(slot);
            if (worn.isEmpty()) continue;
            twin.setItemSlot(slot, new ItemStack(worn.getItem()));
            twin.setDropChance(slot, 0);
        }
        if (!walks) twin.goalSelector.removeAllGoals(goal -> goal instanceof RandomStrollGoal);
        owner.level().addFreshEntity(twin);
        return twin;
    }

    public @Nullable Entity owner() {
        return level().getEntity(entityData.get(OWNER));
    }

    void melt() {
        Blows.burst(this, DoruFx.MELT, null, 1);
        discard();
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new RandomStrollGoal(this, 1, 30));
        goalSelector.addGoal(2, new LookAtPlayerGoal(this, LivingEntity.class, 8, 0.1f));
        goalSelector.addGoal(3, new RandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(OWNER, 0);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        if (tickCount > LASTS || isOnFire() || Heat.isHot((ServerLevel) level(), getBoundingBox()) || !(owner() instanceof LivingEntity body) || !body.isAlive()) {
            melt();
            return;
        }
        // Chi lo cerca si confonde di continuo, non solo nel momento in cui i sosia compaiono.
        if (tickCount % 10 == 0 && random.nextBoolean()) {
            for (Mob mob : level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(16), mob -> mob.getTarget() == body)) mob.setTarget(this);
        }
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!level().isClientSide) melt();
    }

    @Override
    protected void dropAllDeathLoot(ServerLevel level, DamageSource source) {}

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.CANDLE_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.CANDLE_BREAK;
    }
}
