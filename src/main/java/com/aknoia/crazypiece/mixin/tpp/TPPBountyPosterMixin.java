package com.aknoia.crazypiece.mixin.tpp;

import java.text.NumberFormat;
import java.util.Locale;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.aknoia.crazypiece.stats.PlayerStatsProvider;
import com.aknoia.crazypiece.stats.StatsSyncHandler;

import net.mcreator.trueprimepiecetwo.init.TrueprimepiecetwoModItems;
import net.mcreator.trueprimepiecetwo.procedures.BountyposterRightclickedProcedure;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Replaces True Prime Piece's bounty poster procedure. TPP shrinks the used stack before checking
 * which poster is in the main hand, so the last poster of a stack (or one used from the off hand)
 * gave nothing; it also added to its own bounty, which our sync then overwrites. Here the poster
 * tier is read from the used stack itself and the same random amount TPP would give is added to
 * the CrazyPiece bounty (cap per chapter included), from where it reaches every mod.
 */
@Mixin(value = BountyposterRightclickedProcedure.class, remap = false)
public class TPPBountyPosterMixin {

    @Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
    private static void crazypiece$usePoster(Entity entity, ItemStack itemstack, CallbackInfo ci) {
        if (!(entity instanceof Player player) || itemstack == null || itemstack.isEmpty()) return;
        long[] range = crazypiece$range(itemstack.getItem());
        if (range == null) return; // unknown item: leave TPP's own logic alone
        ci.cancel();

        // Both sides consume the poster, so the client sees it go at once
        if (!player.getAbilities().instabuild) itemstack.shrink(1);
        if (!(player instanceof ServerPlayer serverPlayer)) return;

        long amount = Math.round(Mth.nextDouble(serverPlayer.getRandom(), range[0], range[1]));
        PlayerStatsProvider.get(serverPlayer).ifPresent(stats -> {
            long before = stats.getBounty();
            long pendingBefore = stats.getPendingBounty();
            stats.addBounty(amount);
            StatsSyncHandler.updateAndSync(serverPlayer);

            NumberFormat nf = NumberFormat.getInstance(Locale.ITALY);
            long gained = stats.getBounty() - before;
            long keptAside = stats.getPendingBounty() - pendingBefore;
            Component message = keptAside > 0
                    ? Component.translatable("message.crazypiece.bounty_poster.capped",
                            nf.format(gained), nf.format(keptAside), nf.format(stats.getBounty()))
                    : Component.translatable("message.crazypiece.bounty_poster.gained",
                            nf.format(gained), nf.format(stats.getBounty()));
            serverPlayer.displayClientMessage(message, true);
        });
    }

    /** Bounty range (min, max) TPP gives for each poster tier; null if the item is not a poster. */
    @Unique
    private static long[] crazypiece$range(Item item) {
        if (item == TrueprimepiecetwoModItems.BOUNTYPOSTER.get()) return new long[] {100L, 5_000L};
        if (item == TrueprimepiecetwoModItems.BOUNTYPOSTER_2.get()) return new long[] {100_000L, 1_000_000L};
        if (item == TrueprimepiecetwoModItems.BOUNTYPOSTER_3.get()) return new long[] {5_000_000L, 25_000_000L};
        if (item == TrueprimepiecetwoModItems.BOUNTYPOSTER_4.get()) return new long[] {50_000_000L, 150_000_000L};
        return null;
    }
}
