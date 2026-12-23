package crazypiece.mixin;

import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.injection.At;
import crazypiece.client.haki.BlackArms;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import crazypiece.client.kira.DiamondView;
import org.spongepowered.asm.mixin.injection.Inject;
import crazypiece.client.body.LimbView;
import org.spongepowered.asm.mixin.Mixin;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import crazypiece.client.doku.DemonView;
import crazypiece.client.doru.WaxArmor;
import crazypiece.client.sculpture.Costumes;
import crazypiece.client.sculpture.SculptedModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Unique;

/**
 * Mette il corpo scolpito al posto della skin, solo mentre quel giocatore viene disegnato. In prima persona mette il braccio scolpito, o
 * aggiunge quello nero o a molla: Minecraft lo disegna da solo, senza gli strati del corpo.
 */
@Mixin(PlayerRenderer.class)
abstract class PlayerRendererMixin extends LivingEntityRenderer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    @Unique
    private static final String CRAZYPIECE$RENDER = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V";

    @Unique
    private PlayerModel<AbstractClientPlayer> crazypiece$skin;

    private PlayerRendererMixin(EntityRendererProvider.Context context, PlayerModel<AbstractClientPlayer> model, float shadow) {
        super(context, model, shadow);
    }

    @Inject(method = CRAZYPIECE$RENDER, at = @At("HEAD"))
    private void crazypiece$dress(AbstractClientPlayer player, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers,
                                  int light, CallbackInfo info) {
        crazypiece$skin = model;
        var costume = Costumes.of(player);
        if (costume != null) model = costume;
    }

    @Inject(method = CRAZYPIECE$RENDER, at = @At("RETURN"))
    private void crazypiece$undress(AbstractClientPlayer player, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers,
                                    int light, CallbackInfo info) {
        model = crazypiece$skin;
    }

    @Inject(method = "scale(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;F)V", at = @At("TAIL"))
    private void crazypiece$resize(AbstractClientPlayer player, PoseStack pose, float partialTick, CallbackInfo info) {
        if (model instanceof SculptedModel<?> costume) pose.scale(costume.size(), costume.size(), costume.size());
    }

    @Inject(method = "getTextureLocation(Lnet/minecraft/client/player/AbstractClientPlayer;)Lnet/minecraft/resources/ResourceLocation;",
            at = @At("HEAD"), cancellable = true)
    private void crazypiece$paint(AbstractClientPlayer player, CallbackInfoReturnable<ResourceLocation> texture) {
        if (model instanceof SculptedModel<?> costume) texture.setReturnValue(costume.texture());
    }

    @Inject(method = "renderHand", at = @At("HEAD"), cancellable = true)
    private void crazypiece$reshape(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                                    ModelPart arm, ModelPart sleeve, CallbackInfo info) {
        var costume = Costumes.of(player);
        if (costume != null) {
            pose.pushPose();
            ModelPart sculpted = costume.poseFirstPersonArm(player, arm == model.rightArm ? HumanoidArm.RIGHT : HumanoidArm.LEFT, pose);
            sculpted.render(pose, buffers.getBuffer(RenderType.entityCutout(costume.texture())), light, OverlayTexture.NO_OVERLAY);
            BlackArms.drawSculptedArm(pose, buffers, light, player, sculpted);
            pose.popPose();
            info.cancel();
        } else if (LimbView.beforeArm(pose, buffers, light, player, arm, sleeve)) info.cancel();
    }

    @Inject(method = "renderHand", at = @At("TAIL"))
    private void crazypiece$blacken(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                                    ModelPart arm, ModelPart sleeve, CallbackInfo info) {
        DiamondView.drawArm(pose, buffers, light, player, arm);
        WaxArmor.drawArm(pose, buffers, light, player, arm);
        DemonView.drawArm(pose, buffers, light, player, arm);
        BlackArms.drawArm(pose, buffers, light, player, arm, sleeve);
    }
}
