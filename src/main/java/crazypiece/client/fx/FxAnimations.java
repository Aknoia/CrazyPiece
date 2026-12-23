package crazypiece.client.fx;

import com.zigythebird.playeranim.animation.PlayerAnimResources;
import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranim.api.PlayerAnimationAccess;
import com.zigythebird.playeranim.api.PlayerAnimationFactory;
import com.zigythebird.playeranimcore.animation.Animation;
import com.zigythebird.playeranimcore.animation.RawAnimation;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonConfiguration;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonMode;
import com.zigythebird.playeranimcore.enums.PlayState;
import crazypiece.CrazyPiece;
import crazypiece.fx.FxPhase;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/** Muove il corpo del giocatore con l'animazione che ha lo stesso nome dell'effetto. */
public final class FxAnimations {
    private static final ResourceLocation LAYER = CrazyPiece.id("fx");
    private static final int PRIORITY = 1500;

    private FxAnimations() {}

    public static void register() {
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(LAYER, PRIORITY, player -> {
            var controller = new PlayerAnimationController(player, (self, state, setter) -> PlayState.STOP);
            controller.setFirstPersonMode(FirstPersonMode.THIRD_PERSON_MODEL);
            controller.setFirstPersonConfiguration(new FirstPersonConfiguration(true, true, true, true));
            controller.setFirstPersonFollowsCamera(true);
            return controller;
        });
    }

    static void play(AbstractClientPlayer player, ResourceLocation animation) {
        if (PlayerAnimResources.hasAnimation(animation)) {
            controller(player).triggerAnimation(animation);
        }
    }

    /**
     * Posa di un effetto continuo: {@code nome.windup} una volta, poi {@code nome.loop} finché dura.
     *
     * @return da passare a {@link #stop}; nullo se l'effetto non muove il corpo
     */
    static @Nullable RawAnimation hold(AbstractClientPlayer player, ResourceLocation cue, FxPhase phase) {
        Animation loop = PlayerAnimResources.getAnimation(cue.withSuffix("." + FxPhase.LOOP.section()));
        if (loop == null) return null;
        Animation windup = PlayerAnimResources.getAnimation(cue.withSuffix("." + FxPhase.WINDUP.section()));
        RawAnimation pose = RawAnimation.begin();
        if (phase == FxPhase.WINDUP && windup != null) pose.thenPlay(windup);
        pose.thenLoop(loop);
        controller(player).triggerAnimation(pose);
        return pose;
    }

    static void resume(AbstractClientPlayer player, RawAnimation pose) {
        var controller = controller(player);
        if (controller.getTriggeredAnimation() == null) controller.triggerAnimation(pose);
    }

    /** Ferma la posa solo se è ancora lei a muovere il corpo: la mossa lanciata può averla già sostituita. */
    static void stop(AbstractClientPlayer player, RawAnimation pose) {
        var controller = controller(player);
        if (controller.getTriggeredAnimation() == pose) controller.stopTriggeredAnimation();
    }

    private static PlayerAnimationController controller(AbstractClientPlayer player) {
        return (PlayerAnimationController) PlayerAnimationAccess.getPlayerAnimationLayer(player, LAYER);
    }
}
