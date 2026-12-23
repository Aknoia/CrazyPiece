package crazypiece.client.haki;

import com.mojang.blaze3d.vertex.VertexConsumer;
import crazypiece.haki.Haki;
import crazypiece.haki.HakiType;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Disegna un oggetto quasi nero, lasciando vedere la sua forma.
 *
 * @param red vero se sopra l'Armatura scorre la distruzione interna
 */
public record BlackWeapon(MultiBufferSource buffers, boolean red) implements MultiBufferSource {
    public static boolean isCoated(@Nullable LivingEntity holder, ItemStack stack, ItemDisplayContext context) {
        boolean inHand = context.firstPerson() || context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
                || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
        return holder != null && inHand && stack == holder.getMainHandItem() && Haki.isActive(holder, HakiType.ARMAMENT);
    }

    @Override
    public VertexConsumer getBuffer(RenderType type) {
        return new Black(buffers.getBuffer(type), red);
    }

    private record Black(VertexConsumer target, boolean isRed) implements VertexConsumer {
        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            target.addVertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            if (isRed) target.setColor(red * 62 / 100, green * 9 / 100, blue * 13 / 100, alpha);
            else target.setColor(red * 20 / 100, green * 17 / 100, blue * 25 / 100, alpha);
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            target.setUv(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            target.setUv1(u, v);
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            target.setUv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            target.setNormal(x, y, z);
            return this;
        }
    }
}
