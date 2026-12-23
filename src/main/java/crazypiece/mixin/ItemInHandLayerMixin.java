package crazypiece.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import crazypiece.client.bara.BaraView;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Una mano che non c'è non impugna niente, anche nella vista in prima persona delle pose. */
@Mixin(ItemInHandLayer.class)
abstract class ItemInHandLayerMixin {
    @Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
    private void crazypiece$noHand(LivingEntity body, ItemStack item, ItemDisplayContext context, HumanoidArm arm, PoseStack pose,
                                   MultiBufferSource buffers, int light, CallbackInfo info) {
        if (BaraView.lacksHand(body, arm)) info.cancel();
    }
}
