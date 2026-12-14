package com.aknoia.crazypiece.integration.mmnm;

import com.aknoia.crazypiece.fruit.FruitLimitData;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import xyz.pixelatedw.mineminenomi.config.AbilitiesConfig;
import xyz.pixelatedw.mineminenomi.config.ServerConfig;

/**
 * Turns on Mine Mine no Mi's "One Fruit per World" (SIMPLE) the first time a world is opened with
 * this mod. Only once per world: if it is set back to NONE in the world's server config, it stays so.
 * <p>
 * This class imports MMNM classes: register it ONLY if {@code Mods.isLoaded(Mods.MINE_MINE_NO_MI)}.
 */
public final class MmnmOneFruitDefault {
    private MmnmOneFruitDefault() {}

    /** Server configs are loaded by now, and the worlds exist. */
    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent e) {
        FruitLimitData data = FruitLimitData.get(e.getServer());
        if (data.isMmnmDefaultApplied()) return;
        ForgeConfigSpec.ConfigValue<ServerConfig.OneFruitPerWorldLogic> option = AbilitiesConfig.ONE_FRUIT_PER_WORLD.getValue();
        if (option.get() == ServerConfig.OneFruitPerWorldLogic.NONE) {
            option.set(ServerConfig.OneFruitPerWorldLogic.SIMPLE);
            option.save();
        }
        data.setMmnmDefaultApplied();
    }
}