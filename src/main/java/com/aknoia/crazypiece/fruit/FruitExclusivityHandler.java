package com.aknoia.crazypiece.fruit;

import java.util.Set;

import org.jetbrains.annotations.Nullable;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.util.CapabilityNbt;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * "One devil fruit only" rule across mods: a player who already has a fruit from one mod
 * (Mine Mine no Mi, MinePiece, True Prime Piece, HakMinePiece) cannot eat a fruit from another one.
 * Fruits are recognized by item id: {@code *_no_mi} (Mine Mine no Mi), {@code item_devil_fruit_*}
 * (MinePiece, HakMinePiece), {@code *nomi} (True Prime Piece); ids checked in the jars on 2026-12-12.
 * MinePiece's void fruit ({@link VoidFruitHandler}) is exempt.
 * <p>
 * Other mods' data is read through item ids, effects and NBT string keys only, so this class
 * is safe without any of those mods installed.
 */
@Mod.EventBusSubscriber(modid = CrazyPiece.MODID)
public final class FruitExclusivityHandler {
    /** Mods with devil fruits. Void Century has none of its own (6.52: it uses MinePiece's). */
    private static final Set<String> FRUIT_MODS = Set.of(Mods.MINE_MINE_NO_MI, Mods.MINE_PIECE, Mods.TRUE_PRIME_PIECE,
            Mods.HAK_MINE_PIECE);
    /** HakMinePiece player variables capability, as stored under {@code ForgeCaps}. */
    private static final String HMP_VARIABLES = Mods.HAK_MINE_PIECE + ":player_variables";
    /** Number of the HakMinePiece fruit eaten; 0 = none (the key {@link VoidFruitHandler} clears). */
    private static final String HMP_FRUIT_KEY = "DevilFruitNum";
    /** Mine Mine no Mi devil fruit capability, as stored under {@code ForgeCaps}. */
    private static final String MMNM_FRUIT_CAP = Mods.MINE_MINE_NO_MI + ":devil_fruit";
    /** True Prime Piece player variables capability, as stored under {@code ForgeCaps}. */
    private static final String TPP_VARIABLES = Mods.TRUE_PRIME_PIECE + ":player_variables";
    /** Fruit name in TPP's variables: all lowercase, unlike MMNM's {@code devilFruit}. */
    static final String TPP_FRUIT_KEY = "devilfruit";
    /** What TPP stores when the player has no fruit: two quote characters, not an empty string. */
    static final String TPP_NO_FRUIT = "\"\"";

    private FruitExclusivityHandler() {}

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRightClick(PlayerInteractEvent.RightClickItem e) {
        if (!e.getLevel().isClientSide() && isBlocked(e.getEntity(), e.getItemStack())) {
            e.setCanceled(true);
            e.setCancellationResult(InteractionResult.FAIL);
            e.getEntity().displayClientMessage(Component.translatable("message.crazypiece.fruit.second_fruit_rejected"), true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onUseStart(LivingEntityUseItemEvent.Start e) {
        if (e.getEntity() instanceof Player p && !p.level().isClientSide() && isBlocked(p, e.getItem())) {
            e.setCanceled(true);
        }
    }

    private static boolean isBlocked(Player player, ItemStack stack) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (!isFruit(id) || VoidFruitHandler.isVoidFruit(stack)) {
            return false;
        }
        String fruitFamily = family(id.getNamespace());
        // Read once, and only for fruits: other items never get here
        CompoundTag caps = CapabilityNbt.read(player);
        for (String other : FRUIT_MODS) {
            if (!family(other).equals(fruitFamily) && hasFruitOf(player, caps, other)) {
                return true;
            }
        }
        return false;
    }

    /**
     * HakMinePiece is an addon of MinePiece and its fruit system works with MinePiece's (two fruit
     * slots): the two count as one mod here, and only MinePiece and HakMinePiece decide between them.
     */
    private static String family(String modId) {
        return modId.equals(Mods.HAK_MINE_PIECE) ? Mods.MINE_PIECE : modId;
    }

    static boolean isFruit(ResourceLocation id) {
        if (id == null || !FRUIT_MODS.contains(id.getNamespace())) return false;
        String path = id.getPath();
        return path.contains("_no_mi") || path.contains("devil_fruit") || path.contains("nomi");
    }

    /** {@code caps}: the player's capability data ({@link CapabilityNbt#read}). */
    private static boolean hasFruitOf(Player player, CompoundTag caps, String modId) {
        if (modId.equals(Mods.MINE_PIECE)) {
            MobEffect fx = ForgeRegistries.MOB_EFFECTS.getValue(
                    ResourceLocation.fromNamespaceAndPath(Mods.MINE_PIECE, "devil_fruit_user"));
            return fx != null && player.hasEffect(fx);
        }

        if (modId.equals(Mods.TRUE_PRIME_PIECE)) {
            return hasTppFruit(caps);
        }

        if (modId.equals(Mods.MINE_MINE_NO_MI)) {
            return hasMmnmFruit(caps);
        }

        if (modId.equals(Mods.HAK_MINE_PIECE)) {
            return caps.getCompound(HMP_VARIABLES).getDouble(HMP_FRUIT_KEY) > 0.0d;
        }
        return false;
    }

    /** Whether the player's capability data ({@code ForgeCaps}) holds a True Prime Piece fruit. */
    static boolean hasTppFruit(CompoundTag caps) {
        String fruit = caps.getCompound(TPP_VARIABLES).getString(TPP_FRUIT_KEY);
        return !fruit.isEmpty() && !fruit.equals(TPP_NO_FRUIT) && !fruit.equalsIgnoreCase("none");
    }

    /** The True Prime Piece fruit name in the player's capability data ({@code ForgeCaps}), or null if none. */
    @Nullable
    static String tppFruitName(CompoundTag caps) {
        return hasTppFruit(caps) ? caps.getCompound(TPP_VARIABLES).getString(TPP_FRUIT_KEY) : null;
    }

    /** Whether the player's capability data ({@code ForgeCaps}) holds a Mine Mine no Mi fruit. */
    static boolean hasMmnmFruit(CompoundTag caps) {
        if (!caps.contains(MMNM_FRUIT_CAP)) return false;
        CompoundTag mmnm = caps.getCompound(MMNM_FRUIT_CAP);
        String fruitId = mmnm.getString("devilFruit");
        if (!fruitId.isEmpty() && !fruitId.equals("minecraft:air")) {
            return true;
        }
        return mmnm.getBoolean("hasYomiPower") || mmnm.getBoolean("hasYamiPower");
    }
}
