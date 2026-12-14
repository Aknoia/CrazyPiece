package com.aknoia.crazypiece.registry;

import com.aknoia.crazypiece.CrazyPiece;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Adds the mod items to the vanilla creative tabs.
 */
@Mod.EventBusSubscriber(modid = CrazyPiece.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModCreativeTabs {
    private ModCreativeTabs() {}

    @SubscribeEvent
    public static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.ARENA_KEY);
            event.accept(ModItems.SKYPIEA_PASS);
            event.accept(ModItems.DRESSROSA_PASS);
            event.accept(ModItems.WHOLE_CAKE_PASS);
            event.accept(ModItems.ELBAPH_PASS);
            event.accept(ModItems.ENIES_LOBBY_PASS);
            event.accept(ModItems.THRILLER_BARK_PASS);
            event.accept(ModItems.SABAODY_PASS);
        }
    }
}
