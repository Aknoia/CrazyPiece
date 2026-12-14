package com.aknoia.crazypiece.item;

import com.aknoia.crazypiece.arena.ArenaLayout;
import com.aknoia.crazypiece.arena.ArenaManager;
import com.aknoia.crazypiece.client.screens.ArenaClient;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

/**
 * Arena key: outside the arena it opens the raid selection screen, inside the arena it sends
 * the player back to where they came from.
 */
public class ArenaKeyItem extends Item {
    /** Cooldown after leaving the arena (2 seconds). */
    private static final int LEAVE_COOLDOWN_TICKS = 40;

    public ArenaKeyItem(Properties props) { super(props); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (level.dimension() == ArenaLayout.DIMENSION) {
            // Inside the arena: the key brings the player back
            if (!level.isClientSide && player instanceof ServerPlayer sp) {
                ArenaManager.leaveArena(sp);
                sp.getCooldowns().addCooldown(this, LEAVE_COOLDOWN_TICKS);
            }
        } else if (level.isClientSide) {
            // Outside the arena: open the raid panel (client only)
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> ArenaClient::openRaidScreen);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
