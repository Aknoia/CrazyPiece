package com.aknoia.crazypiece.client.input;

import com.aknoia.crazypiece.CrazyPiece;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

/**
 * Definitions of all CrazyPiece key mappings and their registration on the mod bus.
 * <p>
 * The per-tick handling of these keys lives in {@link AbilityBarInput}.
 */
public class KeyBindings {
    public static final String KEY_CATEGORY = "key.categories.crazypiece";
    public static final String KEY_OPEN_STATS = "key.crazypiece.open_stats";
    public static final String KEY_BATTLE_MODE = "key.crazypiece.battle_mode";
    public static final String KEY_USE_ABILITY = "key.crazypiece.use_ability";

    /** Opens the stats screen. */
    public static final KeyMapping OPEN_STATS_KEY = new KeyMapping(
            KEY_OPEN_STATS,
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_C,
            KEY_CATEGORY
    );

    /** Toggles the ability bar (battle mode). */
    public static final KeyMapping START_BATTLE_MODE = new KeyMapping(
            KEY_BATTLE_MODE,
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_LEFT_ALT,
            KEY_CATEGORY
    );

    /** Uses the ability in the selected ability bar slot. */
    public static final KeyMapping USE_ABILITY_KEY = new KeyMapping(
            KEY_USE_ABILITY,
            AbilityKeyContext.ABILITY_BAR,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            KEY_CATEGORY
    );

    // Ability bar slot keys
    public static final String KEY_ABILITY_1 = "key.crazypiece.ability_1";
    public static final String KEY_ABILITY_2 = "key.crazypiece.ability_2";
    public static final String KEY_ABILITY_3 = "key.crazypiece.ability_3";
    public static final String KEY_ABILITY_4 = "key.crazypiece.ability_4";
    public static final String KEY_ABILITY_5 = "key.crazypiece.ability_5";
    public static final String KEY_ABILITY_6 = "key.crazypiece.ability_6";
    public static final String KEY_ABILITY_7 = "key.crazypiece.ability_7";
    public static final String KEY_ABILITY_8 = "key.crazypiece.ability_8";
    public static final String KEY_ABILITY_9 = "key.crazypiece.ability_9";
    public static final String KEY_ABILITY_10 = "key.crazypiece.ability_10";

    private static final String[] ABILITY_KEY_NAMES = {
            KEY_ABILITY_1, KEY_ABILITY_2, KEY_ABILITY_3, KEY_ABILITY_4, KEY_ABILITY_5,
            KEY_ABILITY_6, KEY_ABILITY_7, KEY_ABILITY_8, KEY_ABILITY_9, KEY_ABILITY_10
    };

    private static final int[] ABILITY_DEFAULT_KEYS = {
            GLFW.GLFW_KEY_1, GLFW.GLFW_KEY_2, GLFW.GLFW_KEY_3, GLFW.GLFW_KEY_4, GLFW.GLFW_KEY_5,
            GLFW.GLFW_KEY_6, GLFW.GLFW_KEY_7, GLFW.GLFW_KEY_8, GLFW.GLFW_KEY_9, GLFW.GLFW_KEY_0
    };

    /** One key per ability bar slot (1..9, 0). */
    public static final KeyMapping[] ABILITY_KEYS = new KeyMapping[ABILITY_KEY_NAMES.length];

    static {
        for (int i = 0; i < ABILITY_KEYS.length; i++) {
            ABILITY_KEYS[i] = new KeyMapping(
                    ABILITY_KEY_NAMES[i],
                    AbilityKeyContext.ABILITY_BAR,
                    InputConstants.Type.KEYSYM,
                    ABILITY_DEFAULT_KEYS[i],
                    KEY_CATEGORY
            );
        }
    }

    /** Mod bus listener that registers the key mappings. */
    @Mod.EventBusSubscriber(modid = CrazyPiece.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ModClientEvents {
        @SubscribeEvent
        public static void registerKeys(RegisterKeyMappingsEvent event) {
            event.register(OPEN_STATS_KEY);
            event.register(START_BATTLE_MODE);
            event.register(USE_ABILITY_KEY);

            for (KeyMapping key : ABILITY_KEYS) {
                event.register(key);
            }
        }
    }
}
