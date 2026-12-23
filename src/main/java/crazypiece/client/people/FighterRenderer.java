package crazypiece.client.people;

import com.mojang.blaze3d.vertex.PoseStack;
import crazypiece.CrazyPiece;
import crazypiece.people.Fighter;
import crazypiece.people.People;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

/** I combattenti: corpo da giocatore, un vestito per tipo e a volte più volti. */
public final class FighterRenderer extends HumanoidMobRenderer<Fighter, PlayerModel<Fighter>> {
    private static final float PLAYER_SCALE = 0.9375f;
    private static final Map<Fighter.Kind, List<ResourceLocation>> SKINS = new EnumMap<>(Fighter.Kind.class);

    static {
        for (Fighter.Kind kind : Fighter.Kind.values()) {
            SKINS.put(kind, IntStream.rangeClosed(1, kind.looks()).mapToObj(look -> CrazyPiece.id("textures/entity/person/" + kind.id() + "_" + look + ".png")).toList());
        }
    }

    private FighterRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5f);
    }

    public static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
            People.FIGHTERS.values().forEach(type -> event.registerEntityRenderer(type.get(), FighterRenderer::new));
            event.registerEntityRenderer(People.BULLET.get(), context -> new ThrownItemRenderer<>(context, 0.35f, false));
        });
    }

    @Override
    public void render(Fighter fighter, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        boolean aims = fighter.hasRifle() && fighter.isAggressive();
        model.rightArmPose = aims ? HumanoidModel.ArmPose.CROSSBOW_HOLD : HumanoidModel.ArmPose.ITEM;
        super.render(fighter, yaw, partialTick, pose, buffers, light);
    }

    @Override
    protected void scale(Fighter fighter, PoseStack pose, float partialTick) {
        pose.scale(PLAYER_SCALE, PLAYER_SCALE, PLAYER_SCALE);
    }

    /** La taglia di un pirata si legge guardandolo. */
    @Override
    protected boolean shouldShowName(Fighter fighter) {
        return Minecraft.renderNames() && fighter == entityRenderDispatcher.crosshairPickEntity && (fighter.bounty() > 0 || fighter.hasCustomName());
    }

    @Override
    public ResourceLocation getTextureLocation(Fighter fighter) {
        var skins = SKINS.get(fighter.kind());
        return skins.get(Math.floorMod(fighter.getUUID().hashCode(), skins.size()));
    }
}
