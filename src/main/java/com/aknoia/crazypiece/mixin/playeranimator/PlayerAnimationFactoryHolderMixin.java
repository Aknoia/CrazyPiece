package com.aknoia.crazypiece.mixin.playeranimator;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationFactory;

/**
 * Makes {@code PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory} thread-safe.
 * <p>
 * PlayerAnimator keeps the factories in a plain static {@code ArrayList}. MCreator mods
 * (MinePiece, HakMinePiece, True Prime Piece) call {@code registerFactory} directly from
 * {@code FMLClientSetupEvent}, which Forge runs on several threads at once. Two concurrent
 * {@code add} calls on the empty list can throw
 * {@code ArrayIndexOutOfBoundsException: Index 1 out of bounds for length 0}, which aborts
 * the game during the sided_setup phase (intermittent, depends on thread timing).
 * <p>
 * The add is done under a lock; nothing else changes. Later reads happen on the main thread
 * after the setup phase has completed, so they see the full list.
 */
@Mixin(value = PlayerAnimationFactory.FactoryHolder.class, remap = false)
public abstract class PlayerAnimationFactoryHolderMixin {
    @Redirect(method = "registerFactory",
            at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z"),
            remap = false)
    @SuppressWarnings({"rawtypes", "unchecked"})
    private boolean crazypiece$addSynchronized(List list, Object factory) {
        synchronized (PlayerAnimationFactory.FactoryHolder.class) {
            return list.add(factory);
        }
    }
}
