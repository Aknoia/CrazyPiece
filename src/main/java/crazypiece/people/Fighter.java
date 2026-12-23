package crazypiece.people;

import crazypiece.faction.Faction;
import crazypiece.faction.Relations;
import crazypiece.faction.Stance;
import crazypiece.money.Belly;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/** Un combattente di una fazione, con la spada o con il fucile. Attacca chi per {@link Relations} è nemico. Stili e Haki arrivano con la fase 10. */
public final class Fighter extends PathfinderMob implements RangedAttackMob {
    public enum Kind {
        MARINE_SOLDIER("marine_soldier", Faction.MARINES, 20, 0, 0, 2),
        MARINE_OFFICER("marine_officer", Faction.MARINES, 40, 2, 6, 1),
        PIRATE("pirate", Faction.PIRATES, 20, 0, 0, 2),
        BOUNTY_HUNTER("bounty_hunter", Faction.BOUNTY_HUNTERS, 30, 1, 3, 1);

        private final String name;
        private final Faction faction;
        private final double health;
        private final double strength;
        private final double armor;
        private final int looks;

        /** @param strength oltre alla spada  @param looks quanti vestiti e volti diversi ha */
        Kind(String name, Faction faction, double health, double strength, double armor, int looks) {
            this.name = name;
            this.faction = faction;
            this.health = health;
            this.strength = strength;
            this.armor = armor;
            this.looks = looks;
        }

        public String id() {
            return name;
        }

        public Faction faction() {
            return faction;
        }

        public int looks() {
            return looks;
        }

        AttributeSupplier attributes() {
            return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, health).add(Attributes.ATTACK_DAMAGE, strength).add(Attributes.ARMOR, armor)
                    .add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FOLLOW_RANGE, SIGHT).build();
        }
    }

    private static final EntityDataAccessor<Long> BOUNTY = SynchedEntityData.defineId(Fighter.class, EntityDataSerializers.LONG);
    private static final double SIGHT = 24;
    private static final float RIFLES = 0.35f;
    private static final float WANTED_PIRATES = 0.25f;
    private static final int LOWEST_BOUNTY = 50_000, HIGHEST_BOUNTY = 500_000;
    private static final int RELOAD_TICKS = 50;
    private static final float SHOT_RANGE = 16;
    private static final double BULLET_SPEED = 2.6;
    /** Quanto cammina verso il punto dove è stato mandato, prima di lasciar perdere. */
    private static final int MARCH_TICKS = 1200;
    private static final double ESCORT_NEAR = 6, ESCORT_FAR = 32;

    private final Kind kind;
    private @Nullable BlockPos goal;
    private int marchLeft;
    private @Nullable UUID ward;
    private @Nullable UUID hunted;

    Fighter(EntityType<? extends Fighter> type, Level level, Kind kind) {
        super(type, level);
        this.kind = kind;
        for (EquipmentSlot slot : EquipmentSlot.values()) setDropChance(slot, 0);
    }

    public Kind kind() {
        return kind;
    }

    /** Quanto è ricercato; 0 se nessuno lo cerca. */
    public long bounty() {
        return entityData.get(BOUNTY);
    }

    public void setBounty(long bounty) {
        entityData.set(BOUNTY, bounty);
    }

    public boolean hasRifle() {
        return getMainHandItem().is(People.RIFLE.get());
    }

    /** Cammina fin lì, e combatte chi trova. */
    void march(BlockPos where) {
        goal = where;
        marchLeft = MARCH_TICKS;
    }

    /** Va a cercare proprio lui, nemico o no. */
    void hunt(LivingEntity who) {
        hunted = who.getUUID();
        march(who.blockPosition());
    }

    /** Segue quel giocatore e colpisce chi lo colpisce. */
    public void guard(Player who) {
        ward = who.getUUID();
        setPersistenceRequired();
    }

    public boolean guards(Player who) {
        return who.getUUID().equals(ward);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new RangedAttackGoal(this, 1, RELOAD_TICKS, SHOT_RANGE) {
            @Override
            public boolean canUse() {
                return hasRifle() && super.canUse();
            }
        });
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true) {
            @Override
            public boolean canUse() {
                return !hasRifle() && super.canUse();
            }
        });
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this) {
            @Override
            protected void alertOther(Mob near, LivingEntity attacker) {
                if (near instanceof Fighter other && other.kind.faction == kind.faction && other != attacker) super.alertOther(near, attacker);
            }
        }.setAlertOthers());
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, this::isEnemy));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Fighter.class, 20, true, false, this::isEnemy));
    }

    private boolean isEnemy(LivingEntity other) {
        return other.getUUID().equals(hunted) || Relations.between(this, other) == Stance.ENEMY;
    }

    @Override
    public void aiStep() {
        updateSwingTime();
        super.aiStep();
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (tickCount % 10 != 0) return;
        if (ward != null) escort();
        else if (goal != null) advance();
    }

    private void advance() {
        marchLeft -= 10;
        if (marchLeft <= 0 || goal.closerToCenterThan(position(), 4)) goal = null;
        else if (getTarget() == null && getNavigation().isDone()) getNavigation().moveTo(goal.getX(), goal.getY(), goal.getZ(), 1);
    }

    private void escort() {
        Player guarded = level().getPlayerByUUID(ward);
        if (guarded == null || !guarded.isAlive() || distanceToSqr(guarded) > ESCORT_FAR * ESCORT_FAR) {
            discard();
            return;
        }
        LivingEntity attacker = guarded.getLastHurtByMob();
        boolean recent = attacker != null && guarded.tickCount - guarded.getLastHurtByMobTimestamp() < 100;
        if (recent && attacker != this && canAttack(attacker) && !(attacker instanceof Fighter other && other.kind.faction == kind.faction)) setTarget(attacker);
        else if (getTarget() == null && distanceToSqr(guarded) > ESCORT_NEAR * ESCORT_NEAR) getNavigation().moveTo(guarded, 1.2);
    }

    @Override
    public void performRangedAttack(LivingEntity target, float power) {
        var bullet = new Bullet(level(), this);
        double x = target.getX() - getX();
        double y = target.getY(0.5) - bullet.getY();
        double z = target.getZ() - getZ();
        bullet.shoot(x, y + Math.hypot(x, z) * 0.03, z, (float) BULLET_SPEED, 5);
        level().addFreshEntity(bullet);
        playSound(SoundEvents.FIREWORK_ROCKET_BLAST, 1.5f, 0.7f + random.nextFloat() * 0.1f);
        if (level() instanceof ServerLevel server) {
            var muzzle = getEyePosition().add(getLookAngle());
            server.sendParticles(ParticleTypes.SMOKE, muzzle.x, muzzle.y - 0.2, muzzle.z, 4, 0.05, 0.05, 0.05, 0.01);
        }
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawn, @Nullable SpawnGroupData group) {
        RandomSource random = level.getRandom();
        boolean rifle = kind != Kind.MARINE_OFFICER && random.nextFloat() < RIFLES;
        setItemSlot(EquipmentSlot.MAINHAND, rifle ? People.RIFLE.toStack() : new ItemStack(Items.IRON_SWORD));
        // Da un generatore sarebbe una miniera di taglie.
        if (kind == Kind.PIRATE && spawn != MobSpawnType.SPAWNER && random.nextFloat() < WANTED_PIRATES) {
            setBounty(random.nextIntBetweenInclusive(LOWEST_BOUNTY / 10_000, HIGHEST_BOUNTY / 10_000) * 10_000L);
        }
        return super.finalizeSpawn(level, difficulty, spawn, group);
    }

    @Override
    protected Component getTypeName() {
        return bounty() > 0 ? Component.translatable("entity.crazypiece.pirate.wanted", Belly.text(bounty())) : super.getTypeName();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(BOUNTY, 0L);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putLong("bounty", bounty());
        if (ward != null) tag.putUUID("ward", ward);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setBounty(tag.getLong("bounty"));
        ward = tag.hasUUID("ward") ? tag.getUUID("ward") : null;
    }
}
