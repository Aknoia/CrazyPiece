package com.aknoia.crazypiece.integration.tpp;

import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.integration.SharedStyle;

import net.mcreator.trueprimepiecetwo.init.TrueprimepiecetwoModItems;
import net.mcreator.trueprimepiecetwo.network.TrueprimepiecetwoModVariables;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.items.ItemHandlerHelper;

/**
 * True Prime Piece's class ("role"). Its own procedures are not called because they also open TPP's
 * customization screen.
 * <p>
 * This class imports TPP classes: use it ONLY after checking
 * {@code Mods.isLoaded(Mods.TRUE_PRIME_PIECE)}.
 */
public final class TppStyle {
    private static final String NO_ROLE = "None";
    /** Combat mastery TPP gives to a new Fighter. */
    private static final double FIGHTER_MASTERY = 15.0;
    /** As True Prime Piece's class screen says ("Ammo (x30)"); its own procedure gives 25. */
    private static final int STARTING_BULLETS = 30;
    private static final int STARTING_POTIONS = 2;
    /** Classes whose starting items this player already received, in the persisted player data. */
    private static final String KITS_GIVEN = CrazyPiece.MODID + "_tpp_kits";

    private TppStyle() {}

    /** Whether True Prime Piece's class is this style's one. */
    public static boolean hasRole(ServerPlayer player, SharedStyle style) {
        TrueprimepiecetwoModVariables.PlayerVariables vars = variables(player);
        return vars != null && style.tppRole().equals(vars.role);
    }

    public static boolean hasRole(ServerPlayer player) {
        TrueprimepiecetwoModVariables.PlayerVariables vars = variables(player);
        return vars != null && !NO_ROLE.equals(vars.role);
    }

    /**
     * Sets the class and gives its starting items. The items of each class are given once per
     * player, so choosing the same class again (after a selection reset) does not give them twice.
     */
    public static void set(ServerPlayer player, SharedStyle style) {
        TrueprimepiecetwoModVariables.PlayerVariables vars = variables(player);
        if (vars == null) return;
        if (!style.tppRole().equals(vars.role)) {
            vars.role = style.tppRole();
            if (style == SharedStyle.FIGHTER) {
                vars.basecombatmastery = Math.max(vars.basecombatmastery, FIGHTER_MASTERY);
            }
            vars.syncPlayerVariables(player);
        }
        giveStartingItemsOnce(player, style);
    }

    private static void giveStartingItemsOnce(ServerPlayer player, SharedStyle style) {
        CompoundTag data = player.getPersistentData();
        CompoundTag persisted = data.getCompound(Player.PERSISTED_NBT_TAG);
        ListTag given = persisted.getList(KITS_GIVEN, Tag.TAG_STRING);
        StringTag role = StringTag.valueOf(style.tppRole());
        if (given.contains(role)) return;
        given.add(role);
        persisted.put(KITS_GIVEN, given);
        data.put(Player.PERSISTED_NBT_TAG, persisted);
        startingItems(style).forEach(stack -> ItemHandlerHelper.giveItemToPlayer(player, stack));
    }

    /**
     * Each class's starting items: what True Prime Piece's class screen lists, where the item exists
     * (Sniper Goggles, Rumble Pack and Medic Bag are not in the mod), plus what its procedure gives.
     */
    private static List<ItemStack> startingItems(SharedStyle style) {
        return switch (style) {
            case FIGHTER -> potions(Potions.STRENGTH);
            case SWORDSMAN -> List.of(
                    new ItemStack((ItemLike) TrueprimepiecetwoModItems.WEATHERED_KATANA.get()),
                    new ItemStack((ItemLike) TrueprimepiecetwoModItems.PIRATE_FIT_HELMET.get()));
            case SNIPER -> List.of(
                    new ItemStack((ItemLike) TrueprimepiecetwoModItems.FLINTLOCK.get()),
                    new ItemStack((ItemLike) TrueprimepiecetwoModItems.BULLET.get(), STARTING_BULLETS));
            case DOCTOR -> Stream.concat(Stream.of(new ItemStack(Items.TOTEM_OF_UNDYING)),
                    potions(Potions.REGENERATION).stream()).toList();
            case MUSICIAN -> List.of(new ItemStack((ItemLike) TrueprimepiecetwoModItems.UKELELE.get()));
        };
    }

    /** Potions do not stack: one stack each. */
    private static List<ItemStack> potions(Potion potion) {
        return IntStream.range(0, STARTING_POTIONS)
                .mapToObj(i -> PotionUtils.setPotion(new ItemStack(Items.POTION), potion)).toList();
    }

    private static TrueprimepiecetwoModVariables.PlayerVariables variables(ServerPlayer player) {
        return player.getCapability(TrueprimepiecetwoModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElse(null);
    }
}