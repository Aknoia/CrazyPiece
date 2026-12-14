package com.aknoia.crazypiece.config;

import java.util.List;

import com.aknoia.crazypiece.CrazyPiece;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

/**
 * Client config of the mod. The values are copied into the public static fields on load so
 * they can be read cheaply anywhere.
 */
@Mod.EventBusSubscriber(modid = CrazyPiece.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class CrazyConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static boolean showExpAnnouncement = true;
    public static boolean showBountyAnnouncement = true;
    public static boolean hideVoidCenturyBattleHud = true;
    public static boolean quickCast = false;
    public static List<String> autoTargetExclusions = List.of();
    private static final ForgeConfigSpec.BooleanValue SHOW_EXP_ANNOUNCEMENT = BUILDER
            .comment("Show EXP and Level Progress in Chat")
            .define("showExpAnnouncement", true);

    private static final ForgeConfigSpec.BooleanValue SHOW_BOUNTY_ANNOUNCEMENT = BUILDER
            .comment("Show Bounty Progression in Chat")
            .define("showBountyAnnouncement", true);

    private static final ForgeConfigSpec.BooleanValue HIDE_VOID_CENTURY_BATTLE_HUD = BUILDER
            .comment("Hide the battle mode panels of Void Century (Belly, Haki energy and story stay)")
            .define("hideVoidCenturyBattleHud", true);

    private static final ForgeConfigSpec.BooleanValue QUICK_CAST = BUILDER
            .comment("Quick cast: in battle mode the number of a slot uses its ability at once, without the use key")
            .define("quickCast", false);

    /** MinePiece's technique entities (slashes, strikes, waves, thrown fists...) are mobs too. */
    private static final List<String> DEFAULT_AUTO_TARGET_EXCLUSIONS = List.of(
            "minepiece:entity_*", "minepiece:projectile_*", "minepiece:bullet", "minepiece:heart_bullet",
            "minepiece:vasco_shot", "minepiece:missile", "minepiece:meteor", "minepiece:tornado", "minepiece:fist",
            "minepiece:bonk_punch", "minepiece:bonk_punch_2", "minepiece:rock_fragment", "minepiece:tree_root",
            "minepiece:building_snake", "minepiece:building_snake_2", "minepiece:tot_musica_energy");

    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> AUTO_TARGET_EXCLUSIONS = BUILDER
            .comment("Entities the third-person auto-target ignores: ids such as \"minepiece:tornado\", or a prefix",
                    "ending in * such as \"minepiece:entity_*\". Entities that cannot be hit with the crosshair are always ignored.")
            .defineListAllowEmpty("autoTargetExclusions", DEFAULT_AUTO_TARGET_EXCLUSIONS, value -> value instanceof String);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    @SubscribeEvent
    static void onLoad(final ModConfigEvent event) {
        if (event.getConfig().getSpec() != SPEC) return;
        showExpAnnouncement = SHOW_EXP_ANNOUNCEMENT.get();
        showBountyAnnouncement = SHOW_BOUNTY_ANNOUNCEMENT.get();
        hideVoidCenturyBattleHud = HIDE_VOID_CENTURY_BATTLE_HUD.get();
        quickCast = QUICK_CAST.get();
        autoTargetExclusions = List.copyOf(AUTO_TARGET_EXCLUSIONS.get());
    }
}
