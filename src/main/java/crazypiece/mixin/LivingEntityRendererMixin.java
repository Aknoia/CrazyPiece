package crazypiece.mixin;

import net.minecraft.client.player.AbstractClientPlayer;
import crazypiece.client.ArmLayer;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.client.model.EntityModel;
import org.spongepowered.asm.mixin.Final;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonMode;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import crazypiece.fruit.Forms;
import crazypiece.fruit.hie.Frozen;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.client.model.HumanoidModel;
import org.spongepowered.asm.mixin.injection.Inject;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import net.minecraft.client.renderer.MultiBufferSource;
import crazypiece.client.ope.OperatedView;
import net.minecraft.client.model.PlayerModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import org.spongepowered.asm.mixin.Shadow;
import crazypiece.fruit.doru.Waxed;
import crazypiece.client.sculpture.SculptedModel;
import net.minecraft.client.renderer.RenderType;

import java.util.List;

/** Dà agli {@link ArmLayer} il loro posto intorno al disegno del corpo, ferma il respiro di chi è congelato e smonta chi è stato operato. */
@Mixin(LivingEntityRenderer.class)
abstract class LivingEntityRendererMixin<T extends LivingEntity, M extends EntityModel<T>> {
    @Shadow
    protected M model;
    @Shadow
    @Final
    protected List<RenderLayer<T, M>> layers;

    private static final String RENDER = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V";
    private static final String LAYER = "Lnet/minecraft/client/renderer/entity/layers/RenderLayer;render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/Entity;FFFFFF)V";
    private static final String BODY = "Lnet/minecraft/client/model/EntityModel;setupAnim(Lnet/minecraft/world/entity/Entity;FFFFF)V";

    /** Il respiro e le ali si fermano: una statua non dondola. */
    @Inject(method = "getBob", at = @At("HEAD"), cancellable = true)
    private void crazypiece$holdStill(T body, float partialTick, CallbackInfoReturnable<Float> bob) {
        if ((Frozen.isFrozen(body) || Waxed.isWaxed(body))) bob.setReturnValue((float) body.getId());
    }

    /** Una scultura è tutta piena: come trasparente, che è la regola per i giocatori, Minecraft ne riordinerebbe ogni faccia a ogni fotogramma. */
    @Inject(method = "getRenderType", at = @At("HEAD"), cancellable = true)
    private void crazypiece$drawSolid(T body, boolean visible, boolean ghost, boolean glowing, CallbackInfoReturnable<RenderType> type) {
        if (visible && !ghost && model instanceof SculptedModel<?> sculpted) type.setReturnValue(RenderType.entityCutout(sculpted.texture()));
    }

    /** Anche una zucca o una testa sta nel posto dell'elmo. */
    @WrapWithCondition(method = RENDER, at = @At(value = "INVOKE", target = LAYER))
    private boolean crazypiece$hideArmor(RenderLayer<?, ?> layer, PoseStack pose, MultiBufferSource buffers, int light, Entity body, float limbSwing,
                                         float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch) {
        return !(layer instanceof HumanoidArmorLayer || layer instanceof CustomHeadLayer)
                || !(body instanceof LivingEntity living) || !Forms.of(living).hidesArmor();
    }

    @SuppressWarnings("unchecked")
    @Inject(method = RENDER, at = @At(value = "INVOKE", target = BODY, shift = At.Shift.AFTER))
    private void crazypiece$drawArmLayers(T body, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers,
                                          int light, CallbackInfo info) {
        if (model instanceof SculptedModel<?> sculpted) sculpted.settle();
        if (model instanceof HumanoidModel<?> human) OperatedView.beforeBody(body, human, pose, buffers);
        if (!(body instanceof AbstractClientPlayer player) || !(model instanceof PlayerModel<?> shape)) return;
        for (RenderLayer<T, M> layer : layers) {
            if (!(layer instanceof ArmLayer arms)) continue;
            arms.beforeBody(player, (PlayerModel<AbstractClientPlayer>) shape);
            if (FirstPersonMode.isFirstPersonPass()) layer.render(pose, buffers, light, body, 0, 0, partialTick, 0, 0, 0);
        }
    }
}