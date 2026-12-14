package com.aknoia.crazypiece.mixin.client;

import com.aknoia.crazypiece.client.camera.ThirdPersonTargeting;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Crosshair tweaks for the third-person lock-on ({@link ThirdPersonTargeting}).
 * <p>
 * Shows the crosshair in third person too and, while a target is locked, moves it onto the
 * target, makes it pulse and draws it in solid red instead of the vanilla inverted colors.
 */
@Mixin(Gui.class)
public class CrosshairMixin {
    /** Base scale of the crosshair while locked on. */
    @Unique
    private static final float CRAZYPIECE$PULSE_BASE = 1.45f;
    /** Pulse amplitude: the scale oscillates between 1.35x and 1.55x. */
    @Unique
    private static final float CRAZYPIECE$PULSE_AMPLITUDE = 0.10f;
    /** Pulse angular speed, in radians per millisecond. */
    @Unique
    private static final double CRAZYPIECE$PULSE_SPEED = 0.012;

    @Unique
    private boolean crazypiece$modifiedCrosshair = false;

    @Redirect(
            method = "renderCrosshair",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/CameraType;isFirstPerson()Z")
    )
    private boolean crazypiece$showCrosshairInThirdPerson(CameraType cameraType) {
        return true;
    }

    @Inject(method = "renderCrosshair", at = @At("HEAD"))
    private void crazypiece$moveAndHighlightCrosshair(GuiGraphics guiGraphics, CallbackInfo ci) {
        this.crazypiece$modifiedCrosshair = false;
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.getCameraType().isFirstPerson()) {
            return;
        }

        if (ThirdPersonTargeting.hasTargetInFront()) {
            float partialTick = mc.getFrameTime();
            int width = guiGraphics.guiWidth();
            int height = guiGraphics.guiHeight();
            float[] offset = ThirdPersonTargeting.getTargetScreenOffset(width, height, partialTick);

            guiGraphics.pose().pushPose();
            this.crazypiece$modifiedCrosshair = true;

            float centerX = width * 0.5f;
            float centerY = height * 0.5f;
            float dx = offset != null ? offset[0] : 0.0f;
            float dy = offset != null ? offset[1] : 0.0f;

            // Slight pulse effect
            float pulse = CRAZYPIECE$PULSE_BASE
                    + CRAZYPIECE$PULSE_AMPLITUDE * (float) Math.sin(System.currentTimeMillis() * CRAZYPIECE$PULSE_SPEED);

            // Move to the target center and scale the crosshair around its own center
            guiGraphics.pose().translate(centerX + dx, centerY + dy, 0.0f);
            guiGraphics.pose().scale(pulse, pulse, 1.0f);
            guiGraphics.pose().translate(-centerX, -centerY, 0.0f);
        }
    }

    /**
     * Intercepts the vanilla crosshair blend function: while a target is locked, uses normal
     * alpha blending instead of color inversion so the lock-on color stays bright.
     */
    @Redirect(
            method = "renderCrosshair",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/systems/RenderSystem;blendFuncSeparate(Lcom/mojang/blaze3d/platform/GlStateManager$SourceFactor;Lcom/mojang/blaze3d/platform/GlStateManager$DestFactor;Lcom/mojang/blaze3d/platform/GlStateManager$SourceFactor;Lcom/mojang/blaze3d/platform/GlStateManager$DestFactor;)V"
            )
    )
    private void crazypiece$solidLockOnColor(
            GlStateManager.SourceFactor srcFactor,
            GlStateManager.DestFactor dstFactor,
            GlStateManager.SourceFactor srcAlpha,
            GlStateManager.DestFactor dstAlpha
    ) {
        if (this.crazypiece$modifiedCrosshair) {
            RenderSystem.defaultBlendFunc();
            // Solid bright red (e.g. gold would be 1.0f, 0.85f, 0.1f, 1.0f)
            RenderSystem.setShaderColor(1.0f, 0.15f, 0.15f, 1.0f);
        } else {
            RenderSystem.blendFuncSeparate(srcFactor, dstFactor, srcAlpha, dstAlpha);
        }
    }

    @Inject(method = "renderCrosshair", at = @At("TAIL"))
    private void crazypiece$restoreCrosshair(GuiGraphics guiGraphics, CallbackInfo ci) {
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        if (this.crazypiece$modifiedCrosshair) {
            guiGraphics.pose().popPose();
            this.crazypiece$modifiedCrosshair = false;
        }
    }
}
