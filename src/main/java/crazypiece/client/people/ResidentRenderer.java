package crazypiece.client.people;

import com.mojang.blaze3d.vertex.PoseStack;
import crazypiece.CrazyPiece;
import crazypiece.people.Job;
import crazypiece.people.People;
import crazypiece.people.Resident;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** I personaggi hanno il corpo di un giocatore e un vestito per ogni lavoro. */
public final class ResidentRenderer extends HumanoidMobRenderer<Resident, PlayerModel<Resident>> {
    private static final float PLAYER_SCALE = 0.9375f;
    private static final Map<Job, ResourceLocation> SKINS = Arrays.stream(Job.values()).collect(Collectors.toMap(Function.identity(),
            job -> CrazyPiece.id("textures/entity/person/" + job.shown().getSerializedName() + ".png"), (a, b) -> a, () -> new EnumMap<>(Job.class)));

    private ResidentRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5f);
    }

    public static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> event.registerEntityRenderer(People.RESIDENT.get(), ResidentRenderer::new));
    }

    @Override
    protected void scale(Resident resident, PoseStack pose, float partialTick) {
        pose.scale(PLAYER_SCALE, PLAYER_SCALE, PLAYER_SCALE);
    }

    /** Il lavoro si legge guardandolo, ma non sulla pedana della sua schermata. */
    @Override
    protected boolean shouldShowName(Resident resident) {
        return Minecraft.getInstance().screen == null && Minecraft.renderNames() && resident == entityRenderDispatcher.crosshairPickEntity;
    }

    @Override
    public ResourceLocation getTextureLocation(Resident resident) {
        return SKINS.get(resident.shownJob());
    }
}
