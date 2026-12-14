package com.aknoia.crazypiece.util;

import com.aknoia.crazypiece.CrazyPiece;

import java.lang.reflect.Field;
import java.util.Set;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Lets players put a saddle on any fish or sea creature (vanilla fish, squid, dolphins, the
 * fighting fish, sharks, whales and Sea Kings of the One Piece mods) and ride it.
 * <ul>
 *   <li>Right-click with a saddle: saddles the creature (the creature stops despawning).</li>
 *   <li>Right-click with an empty hand: mounts it. Shift + empty hand: takes the saddle back.</li>
 *   <li>Steering is done on the server from the rider's input and view: W/S to move, the camera
 *       to turn and to dive or surface. The rider can breathe underwater while mounted.</li>
 * </ul>
 * Server side only: the client needs nothing but the vanilla packets.
 */
@Mod.EventBusSubscriber(modid = CrazyPiece.MODID)
public final class FishRiding {
    private static final String SADDLED = "crazypiece_fish_saddle";

    /** Extra entity types can be added by datapack with this tag. */
    public static final TagKey<EntityType<?>> RIDEABLE_TAG =
            TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(CrazyPiece.MODID, "rideable_fish"));

    /** Fish, sharks, whales and Sea Kings of the One Piece mods. */
    private static final Set<String> MOD_FISH = Set.of(
            "mineminenomi:fighting_fish", "mineminenomi:flying_fish", "mineminenomi:panda_shark", "mineminenomi:sea_cow",
            "minepiece:fighting_fish", "minepiece:s_shark", "minepiece:killer_whale", "minepiece:island_whale",
            "trueprimepiecetwo:fighting_fish", "trueprimepiecetwo:anglerfish", "trueprimepiecetwo:bluefish",
            "trueprimepiecetwo:cowfish", "trueprimepiecetwo:dumb_fish", "trueprimepiecetwo:laboon",
            "voidcentury:sea_king_zebra", "voidcentury:sea_king_lord", "voidcentury:sea_king_duck",
            "voidcentury:sea_king_ghost");

    private static final double WATER_SPEED = 0.38;
    private static final double LAND_SPEED = 0.16;

    private static final Field GOAL_SELECTOR = findField("f_21345_");
    private static final Field TARGET_SELECTOR = findField("f_21346_");

    private FishRiding() {}

    private static Field findField(String srg) {
        try {
            return ObfuscationReflectionHelper.findField(Mob.class, srg);
        } catch (Throwable t) {
            com.mojang.logging.LogUtils.getLogger().warn("FishRiding: Mob field {} not found, fish AI will not be paused", srg);
            return null;
        }
    }

    /** True for every fish or sea creature that can be saddled. */
    public static boolean isRideableFish(Entity entity) {
        if (!(entity instanceof Mob) || entity instanceof Player) return false;
        if (entity instanceof AbstractFish || entity instanceof WaterAnimal) return true;
        EntityType<?> type = entity.getType();
        if (type.is(RIDEABLE_TAG)) return true;
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(type);
        if (id == null) return false;
        String key = id.toString();
        if (MOD_FISH.contains(key)) return true;
        String path = id.getPath();
        return path.contains("sea_king") || path.contains("seaking");
    }

    public static boolean isSaddled(Entity entity) {
        return entity.getPersistentData().getBoolean(SADDLED);
    }

    @SubscribeEvent
    public static void onInteract(PlayerInteractEvent.EntityInteract event) {
        Entity target = event.getTarget();
        if (!isRideableFish(target)) return;
        Player player = event.getEntity();
        ItemStack stack = event.getItemStack();
        boolean server = !event.getLevel().isClientSide;

        // Saddle the creature.
        if (stack.is(Items.SADDLE)) {
            if (server) {
                if (isSaddled(target)) return;
                target.getPersistentData().putBoolean(SADDLED, true);
                ((Mob) target).setPersistenceRequired();
                if (!player.getAbilities().instabuild) stack.shrink(1);
                target.level().playSound(null, target, SoundEvents.HORSE_SADDLE, SoundSource.NEUTRAL, 0.5F, 1.0F);
            }
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.sidedSuccess(!server));
            return;
        }

        if (!server || !isSaddled(target)) return;

        // Do not lose the saddle by catching the fish in a bucket.
        if (stack.is(Items.WATER_BUCKET)) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
            return;
        }

        if (event.getHand() != InteractionHand.MAIN_HAND || !stack.isEmpty()) return;

        if (player.isShiftKeyDown()) {
            if (target.isVehicle()) return;
            target.getPersistentData().remove(SADDLED);
            if (!player.getAbilities().instabuild) {
                if (!player.addItem(new ItemStack(Items.SADDLE))) target.spawnAtLocation(Items.SADDLE);
            }
            target.level().playSound(null, target, SoundEvents.HORSE_SADDLE, SoundSource.NEUTRAL, 0.5F, 0.8F);
        } else {
            if (target.isVehicle() || player.isPassenger()) return;
            if (player.startRiding(target, true)) {
                ((Mob) target).setTarget(null);
                player.displayClientMessage(Component.translatable("message.crazypiece.fish_riding.mounted"), true);
            }
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    /** Steers a saddled creature from its rider's input, before its own AI runs this tick. */
    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || mob.level().isClientSide) return;
        if (!(mob.getFirstPassenger() instanceof ServerPlayer rider)) return;
        if (!isSaddled(mob)) return;

        // Pause the creature's own movement and targeting while it is ridden.
        pauseAi(mob);
        mob.setTarget(null);
        mob.getNavigation().stop();
        mob.getMoveControl().setWantedPosition(mob.getX(), mob.getY(), mob.getZ(), 0.0);

        float yaw = rider.getYRot();
        mob.setYRot(yaw);
        mob.yRotO = yaw;
        mob.setYBodyRot(yaw);
        mob.setYHeadRot(yaw);

        float forward = rider.zza;
        float strafe = rider.xxa * 0.5F;
        boolean inWater = mob.isInWater();
        Vec3 current = mob.getDeltaMovement();
        Vec3 wanted;
        if (inWater) {
            Vec3 look = rider.getLookAngle();
            Vec3 right = new Vec3(-look.z, 0, look.x).normalize();
            wanted = look.scale(forward).add(right.scale(-strafe)).scale(WATER_SPEED);
            // Stay just under the surface instead of jumping out of the water.
            if (wanted.y > 0 && !mob.isUnderWater()) wanted = new Vec3(wanted.x, 0.0, wanted.z);
            mob.setDeltaMovement(current.lerp(wanted, 0.5));
        } else {
            double rad = Math.toRadians(yaw);
            Vec3 dirF = new Vec3(-Math.sin(rad), 0, Math.cos(rad));
            Vec3 dirR = new Vec3(-Math.cos(rad), 0, -Math.sin(rad));
            wanted = dirF.scale(forward).add(dirR.scale(strafe)).scale(LAND_SPEED);
            mob.setDeltaMovement(wanted.x, current.y, wanted.z);
        }
        mob.hasImpulse = true;

        if (rider.isEyeInFluidType(net.minecraftforge.common.ForgeMod.WATER_TYPE.get())) {
            rider.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 60, 0, false, false, false));
        }
    }

    private static void pauseAi(Mob mob) {
        try {
            if (GOAL_SELECTOR != null) {
                GoalSelector goals = (GoalSelector) GOAL_SELECTOR.get(mob);
                goals.disableControlFlag(Goal.Flag.MOVE);
                goals.disableControlFlag(Goal.Flag.LOOK);
                goals.disableControlFlag(Goal.Flag.JUMP);
            }
            if (TARGET_SELECTOR != null) {
                ((GoalSelector) TARGET_SELECTOR.get(mob)).disableControlFlag(Goal.Flag.TARGET);
            }
        } catch (IllegalAccessException ignored) {
        }
    }

    /** A ridden creature never hurts its own rider. */
    @SubscribeEvent
    public static void onAttack(LivingAttackEvent event) {
        Entity attacker = event.getSource().getEntity();
        if (attacker instanceof Mob mob && isSaddled(mob) && event.getEntity().getVehicle() == mob) {
            event.setCanceled(true);
        }
    }

    /** Gives the saddle back when the creature dies. */
    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        Entity dead = event.getEntity();
        if (!dead.level().isClientSide && isSaddled(dead)) {
            dead.getPersistentData().remove(SADDLED);
            dead.spawnAtLocation(Items.SADDLE);
        }
    }
}
