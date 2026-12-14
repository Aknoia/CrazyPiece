package com.aknoia.crazypiece.fruit;

import org.slf4j.Logger;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.tpp.TppAbilities;
import com.aknoia.crazypiece.util.CapabilityNbt;
import com.mojang.logging.LogUtils;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * MinePiece's void fruit ({@code minepiece:item_devil_fruit}) removes the devil fruit powers of
 * every other integrated mod when eaten: Mine Mine no Mi (through its {@code removedf} command),
 * True Prime Piece and HakMinePiece (by clearing their player variables in NBT).
 * <p>
 * Other mods are reached only through commands, item ids, NBT keys and adapters called after
 * {@code Mods.isLoaded}, so this class is safe without any of them installed. The TPP/HMP variables are written back with
 * {@link CapabilityNbt#write}, which reloads only the capabilities passed to it and leaves the
 * rest of the player untouched.
 */
@Mod.EventBusSubscriber(modid = CrazyPiece.MODID)
public class VoidFruitHandler {
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final String VOID_FRUIT_ID = Mods.MINE_PIECE + ":item_devil_fruit";
    private static final String TPP_VARIABLES = Mods.TRUE_PRIME_PIECE + ":player_variables";
    private static final String HMP_VARIABLES = Mods.HAK_MINE_PIECE + ":player_variables";
    /** Number of True Prime Piece ability slots ({@code Slot1AbilityType}..{@code Slot7AbilityType}). */
    private static final int TPP_ABILITY_SLOTS = 7;
    private static final int COMMAND_PERMISSION = 4;

    /** End of the eating animation. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onUseItemFinish(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        if (isVoidFruit(event.getItem())) {
            clearOtherModsFruits(player);
        }
    }

    public static boolean isVoidFruit(ItemStack stack) {
        if (stack.isEmpty()) return false;
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (id == null) return false;
        return id.toString().equals(VOID_FRUIT_ID);
    }

    public static void clearOtherModsFruits(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) return;

        CompoundTag caps = CapabilityNbt.read(player);
        boolean removed = false;

        // Removes the Mine Mine no Mi fruit through its official command
        if (Mods.isLoaded(Mods.MINE_MINE_NO_MI) && FruitExclusivityHandler.hasMmnmFruit(caps)) {
            server.getCommands().performPrefixedCommand(
                    server.createCommandSourceStack().withSuppressedOutput().withPermission(COMMAND_PERMISSION),
                    "removedf " + player.getGameProfile().getName()
            );
            removed = true;
        }

        // NBT cleanup for True Prime Piece 2 and HakMinePiece (MCreator mods): only the changed
        // capabilities are written back
        CompoundTag changed = new CompoundTag();

        if (caps.contains(TPP_VARIABLES)) {
            CompoundTag tpp2 = caps.getCompound(TPP_VARIABLES);
            if (tpp2.getBoolean("hasdevilfruit") || FruitExclusivityHandler.hasTppFruit(caps)) {
                tpp2.putBoolean("hasdevilfruit", false);
                tpp2.putString(FruitExclusivityHandler.TPP_FRUIT_KEY, FruitExclusivityHandler.TPP_NO_FRUIT);
                // Also clear the saved ability slots
                for (int slot = 1; slot <= TPP_ABILITY_SLOTS; slot++) {
                    tpp2.putString("Slot" + slot + "AbilityType", "");
                }
                changed.put(TPP_VARIABLES, tpp2);
            }
        }

        if (caps.contains(HMP_VARIABLES)) {
            CompoundTag hmp = caps.getCompound(HMP_VARIABLES);
            if (hmp.getDouble("DevilFruitNum") > 0.0d) {
                hmp.putDouble("DevilFruitNum", 0.0d);
                hmp.putBoolean("logic_PlayerDevilFruit", false);
                CompoundTag airItem = new CompoundTag();
                airItem.putString("id", "minecraft:air");
                airItem.putByte("Count", (byte) 1);
                hmp.put("PlayerDevilFruit1", airItem.copy());
                hmp.put("PlayerDevilFruit2", airItem);
                changed.put(HMP_VARIABLES, hmp);
            }
        }

        if (!changed.isEmpty()) {
            if (CapabilityNbt.write(player, changed)) {
                removed = true;
                // The client keeps its own copy, read by the ability panel
                if (changed.contains(TPP_VARIABLES) && Mods.isLoaded(Mods.TRUE_PRIME_PIECE)) {
                    TppAbilities.syncVariables(player);
                }
            } else {
                LOGGER.warn("Could not clear the TPP/HMP fruit of {}", player.getGameProfile().getName());
            }
        }

        if (removed) {
            player.sendSystemMessage(Component.translatable("message.crazypiece.fruit.void_powers_removed"));
        }
    }
}
