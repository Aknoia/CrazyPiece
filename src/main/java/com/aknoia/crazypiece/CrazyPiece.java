package com.aknoia.crazypiece;

import com.aknoia.crazypiece.integration.voidcentury.VoidCenturyStartingItems;
import com.aknoia.crazypiece.config.CrazyConfig;
import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.minepiece.CrewTeamKeeper;
import com.aknoia.crazypiece.integration.minepiece.MinePieceAbilities;
import com.aknoia.crazypiece.integration.minepiece.MinePieceWorldDefaults;
import com.aknoia.crazypiece.integration.mmnm.MmnmHakiExpMultiplier;
import com.aknoia.crazypiece.integration.mmnm.MmnmHakiLink;
import com.aknoia.crazypiece.integration.mmnm.MmnmLoyaltyBlocker;
import com.aknoia.crazypiece.integration.mmnm.MmnmStyleLink;
import com.aknoia.crazypiece.integration.mmnm.MmnmOneFruitDefault;
import com.aknoia.crazypiece.fruit.TppFruitLimit;
import com.aknoia.crazypiece.config.OtherModDefaults;
import com.aknoia.crazypiece.integration.tpp.TppAbilities;
import com.aknoia.crazypiece.integration.valkyrienskies.ShipProtection;
import com.aknoia.crazypiece.network.ModNetwork;
import com.aknoia.crazypiece.registry.AbilityRegistry;
import com.aknoia.crazypiece.registry.ModFeatures;
import com.aknoia.crazypiece.registry.ModItems;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * Mod entry point. Keep it small: registries, config, network and the event handlers that
 * must be registered conditionally (optional mods). Everything else subscribes itself with
 * {@code @Mod.EventBusSubscriber}.
 */
@Mod(CrazyPiece.MODID)
public class CrazyPiece {
    public static final String MODID = "crazypiece";

    public CrazyPiece() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.register(modEventBus);
        ModFeatures.register(modEventBus);

        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, CrazyConfig.SPEC);
        ModNetwork.register();
        modEventBus.addListener(OtherModDefaults::onCommonSetup);
        MinecraftForge.EVENT_BUS.addListener(OtherModDefaults::onServerStarting);

        // Optional integrations whose handlers import the other mod's classes
        if (Mods.isLoaded(Mods.VOID_CENTURY)) {
            MinecraftForge.EVENT_BUS.register(VoidCenturyStartingItems.class);        }
        if (Mods.isLoaded(Mods.VALKYRIEN_SKIES)) {
            MinecraftForge.EVENT_BUS.register(ShipProtection.class);
        }
        if (Mods.isLoaded(Mods.MINE_MINE_NO_MI)) {
            MinecraftForge.EVENT_BUS.register(MmnmLoyaltyBlocker.class);
            MinecraftForge.EVENT_BUS.register(MmnmStyleLink.class);
            MinecraftForge.EVENT_BUS.register(MmnmOneFruitDefault.class);
            MmnmStyleLink.registerStyles(modEventBus);
            // With MinePiece the MMNM haki follows its levels, so there is no MMNM exp to multiply
            MinecraftForge.EVENT_BUS.register(MmnmHakiLink.isEnabled() ? MmnmHakiLink.class : MmnmHakiExpMultiplier.class);
        }
        if (Mods.isLoaded(Mods.TRUE_PRIME_PIECE)) {
            MinecraftForge.EVENT_BUS.register(TppAbilities.class);
            MinecraftForge.EVENT_BUS.register(TppFruitLimit.class);
        }
        if (Mods.isLoaded(Mods.MINE_PIECE)) {
            MinecraftForge.EVENT_BUS.register(MinePieceAbilities.class);
            MinecraftForge.EVENT_BUS.register(MinePieceWorldDefaults.class);
            MinecraftForge.EVENT_BUS.register(CrewTeamKeeper.class);
        }
        
        AbilityRegistry.init();
    }
}
