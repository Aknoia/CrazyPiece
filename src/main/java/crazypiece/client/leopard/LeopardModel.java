package crazypiece.client.leopard;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Un pezzo di coda, da tendere quanto serve. I corpi sono sculture. */
final class LeopardModel {
    private final ModelPart rope;

    LeopardModel() {
        var mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("rope", CubeListBuilder.create().texOffs(0, 0).addBox(-1, -1, 0, 2, 2, 8), PartPose.ZERO);
        rope = LayerDefinition.create(mesh, 64, 64).bakeRoot();
    }

    void drawRope(PoseStack pose, VertexConsumer buffer, int light) {
        rope.render(pose, buffer, light, OverlayTexture.NO_OVERLAY);
    }
}