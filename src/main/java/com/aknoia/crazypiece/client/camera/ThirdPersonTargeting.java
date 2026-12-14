package com.aknoia.crazypiece.client.camera;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.config.CrazyConfig;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.List;

/**
 * Third-person soft lock-on.
 * <p>
 * Every client tick, picks the closest valid living entity in front of the player (within
 * {@link #MAX_RANGE}) while in third person. The camera matrices captured during level
 * rendering are used to project that target onto the screen, so the crosshair can be moved
 * onto it (see {@code CrosshairMixin}) and attacks redirected to it (see {@code MinecraftAttackMixin}).
 */
@Mod.EventBusSubscriber(modid = CrazyPiece.MODID, value = Dist.CLIENT)
public final class ThirdPersonTargeting {

    /** Maximum lock-on distance, in blocks. */
    public static final double MAX_RANGE = 5.0;
    /** Minimum dot product between look direction and target direction (about 37 degrees cone). */
    private static final double MIN_FRONT_DOT = 0.80;
    /** Height of the aim point on the target, as a fraction of its bounding box height. */
    private static final double AIM_HEIGHT_FACTOR = 0.55;
    /** Height of the target center used for the front check, as a fraction of its bounding box height. */
    private static final double CENTER_HEIGHT_FACTOR = 0.5;
    /** Below this clip-space w the point is considered behind the camera. */
    private static final float MIN_CLIP_W = 1.0E-4f;
    /** Below this distance the target direction cannot be computed reliably. */
    private static final double MIN_DISTANCE = 1.0E-4;
    private static final float DEG_TO_RAD = (float) Math.PI / 180.0f;

    private static final Matrix4f PROJECTION = new Matrix4f();
    private static final Matrix4f VIEW = new Matrix4f();
    private static Vec3 cameraPos = Vec3.ZERO;
    private static boolean matricesReady = false;

    @Nullable
    private static LivingEntity currentTarget = null;

    private ThirdPersonTargeting() {
    }

    @Nullable
    public static LivingEntity getCurrentTarget() {
        return currentTarget;
    }

    public static boolean hasTargetInFront() {
        return currentTarget != null && currentTarget.isAlive();
    }

    /** Center of the target's body, used for every range and direction check. */
    private static Vec3 targetCenter(LivingEntity target) {
        return target.position().add(0.0, target.getBbHeight() * CENTER_HEIGHT_FACTOR, 0.0);
    }

    /**
     * Whether the target is within {@link #MAX_RANGE}, measured from the player's eyes to the
     * target's center. Shared by the lock-on search and the attack redirect, so a locked target
     * is always attackable.
     */
    public static boolean isInRange(LocalPlayer player, LivingEntity target) {
        return player.getEyePosition(1.0f).distanceToSqr(targetCenter(target)) <= MAX_RANGE * MAX_RANGE;
    }

    /** Forgets the target and the camera matrices (e.g. when leaving a world). */
    private static void reset() {
        currentTarget = null;
        matricesReady = false;
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        reset();
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) {
            return;
        }
        Camera camera = event.getCamera();
        PROJECTION.set((Matrix4fc) event.getProjectionMatrix());
        VIEW.identity()
                .rotateX(camera.getXRot() * DEG_TO_RAD)
                .rotateY((camera.getYRot() + 180.0f) * DEG_TO_RAD);
        cameraPos = camera.getPosition();
        matricesReady = true;
    }

    /**
     * Returns the (dx, dy) offset in GUI coordinates from the screen center to the center
     * of the current target, or {@code null} if it cannot be projected.
     */
    @Nullable
    public static float[] getTargetScreenOffset(int guiWidth, int guiHeight, float partialTick) {
        if (!matricesReady) {
            return null;
        }
        LivingEntity target = currentTarget;
        if (target == null || !target.isAlive()) {
            return null;
        }

        Vec3 aimWorld = target.getPosition(partialTick).add(0.0, target.getBbHeight() * AIM_HEIGHT_FACTOR, 0.0);
        Vector4f clip = new Vector4f(
                (float) (aimWorld.x - cameraPos.x),
                (float) (aimWorld.y - cameraPos.y),
                (float) (aimWorld.z - cameraPos.z),
                1.0f
        );

        VIEW.transform(clip);
        PROJECTION.transform(clip);

        // Behind the camera
        if (clip.w <= MIN_CLIP_W) {
            return null;
        }

        float ndcX = Mth.clamp(clip.x / clip.w, -1.0f, 1.0f);
        float ndcY = Mth.clamp(clip.y / clip.w, -1.0f, 1.0f);

        float dx = ndcX * (guiWidth * 0.5f);
        float dy = -ndcY * (guiHeight * 0.5f);

        // Snap to the physical pixel grid
        Minecraft mc = Minecraft.getInstance();
        double scale = mc.getWindow().getGuiScale();
        return new float[]{
                (float) (Math.round(dx * scale) / scale),
                (float) (Math.round(dy * scale) / scale)
        };
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || player.level() == null) {
            reset();
            return;
        }
        if (player.isSpectator()) {
            currentTarget = null;
            return;
        }

        if (mc.options.getCameraType().isFirstPerson()) {
            currentTarget = null;
            return;
        }

        currentTarget = findClosestTargetInFront(player);
    }

    @Nullable
    private static LivingEntity findClosestTargetInFront(LocalPlayer player) {
        Vec3 eyePos = player.getEyePosition(1.0f);
        Vec3 lookDir = player.getViewVector(1.0f).normalize();

        AABB searchBox = player.getBoundingBox().inflate(MAX_RANGE);
        List<LivingEntity> candidates = player.level().getEntitiesOfClass(
                LivingEntity.class,
                searchBox,
                entity -> entity != player
                        && entity.isAlive()
                        && !entity.isSpectator()
                        && !(entity instanceof ArmorStand)
                        && isValidTarget(player, entity)
        );

        return candidates.stream()
                .filter(target -> {
                    Vec3 toTarget = targetCenter(target).subtract(eyePos);
                    double dist = toTarget.length();
                    if (dist < MIN_DISTANCE || dist > MAX_RANGE) {
                        return false;
                    }
                    double dot = lookDir.dot(toTarget.scale(1.0 / dist));
                    return dot >= MIN_FRONT_DOT;
                })
                .min(Comparator.comparingDouble(target -> target.distanceToSqr(player)))
                .orElse(null);
    }

    /**
     * Not allied, hittable with the crosshair (technique entities such as MinePiece's slashes are not)
     * and not in the config's exclusion list. Never the player's own pets, the mount or its
     * passengers, villagers, or what the player cannot see.
     */
    private static boolean isValidTarget(LocalPlayer player, Entity entity) {
        if (player.isAlliedTo(entity) || !entity.isPickable() || isExcluded(entity)) return false;
        if (entity.isInvisibleTo(player)) return false;
        if (entity instanceof OwnableEntity ownable && player.getUUID().equals(ownable.getOwnerUUID())) return false;
        if (entity instanceof AbstractVillager) return false;
        return !player.isPassengerOfSameVehicle(entity) && !entity.hasPassenger(player) && !player.hasPassenger(entity);
    }

    private static boolean isExcluded(Entity entity) {
        List<String> exclusions = CrazyConfig.autoTargetExclusions;
        if (exclusions.isEmpty()) return false;
        ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        if (key == null) return false;
        String id = key.toString();
        for (String pattern : exclusions) {
            if (pattern.endsWith("*") ? id.startsWith(pattern.substring(0, pattern.length() - 1)) : id.equals(pattern)) {
                return true;
            }
        }
        return false;
    }
}
