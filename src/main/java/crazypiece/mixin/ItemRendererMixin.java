package crazypiece.mixin;

import crazypiece.client.haki.BlackWeapon;
import crazypiece.haki.Haki;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** L'arma in mano a chi usa l'Armatura diventa nera, in prima e in terza persona. */
@Mixin(ItemRenderer.class)
abstract class ItemRendererMixin {
    @ModifyVariable(method = "renderStatic(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;"
            + "Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;"
            + "Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/level/Level;III)V",
            at = @At("HEAD"), argsOnly = true)
    private MultiBufferSource crazypiece$blacken(MultiBufferSource buffers, @Nullable LivingEntity holder, ItemStack stack,
                                                 ItemDisplayContext context) {
        return BlackWeapon.isCoated(holder, stack, context) ? new BlackWeapon(buffers, Haki.isInternal(holder)) : buffers;
    }
}
