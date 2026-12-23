package crazypiece.client.doru;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.resources.PlayerSkin;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.resources.ResourceLocation;
import crazypiece.fruit.doru.WaxDouble;

/** Un sosia di cera ha la faccia e i vestiti del suo padrone. */
final class DoubleRenderer extends LivingEntityRenderer<WaxDouble, PlayerModel<WaxDouble>> {
    private final PlayerModel<WaxDouble> wide = model;
    private final PlayerModel<WaxDouble> slim;

    DoubleRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5f);
        slim = new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER_SLIM), true);
        addLayer(new HumanoidArmorLayer<>(this, new HumanoidArmorModel<>(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                new HumanoidArmorModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), context.getModelManager()));
        addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
    }

    @Override
    public void render(WaxDouble twin, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        model = skin(twin).model() == PlayerSkin.Model.SLIM ? slim : wide;
        model.rightArmPose = twin.getMainHandItem().isEmpty() ? HumanoidModel.ArmPose.EMPTY : HumanoidModel.ArmPose.ITEM;
        super.render(twin, yaw, partialTick, pose, buffers, light);
    }

    @Override
    protected void scale(WaxDouble twin, PoseStack pose, float partialTick) {
        pose.scale(0.9375f, 0.9375f, 0.9375f);
    }

    @Override
    public ResourceLocation getTextureLocation(WaxDouble twin) {
        return skin(twin).texture();
    }

    private static PlayerSkin skin(WaxDouble twin) {
        return twin.owner() instanceof AbstractClientPlayer owner ? owner.getSkin() : DefaultPlayerSkin.get(twin.getUUID());
    }
}
