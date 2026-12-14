package com.aknoia.crazypiece.client.input;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.client.hud.AbilityHotbarOverlay;
import com.aknoia.crazypiece.client.screens.StatsScreen;
import com.aknoia.crazypiece.config.CrazyConfig;
import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.ability.AbilityView;
import com.aknoia.crazypiece.integration.minepiece.MinePieceAbilityProvider;
import com.aknoia.crazypiece.integration.mmnm.AbilityInfo;
import com.aknoia.crazypiece.integration.mmnm.MmnmAbilities;
import com.aknoia.crazypiece.integration.tpp.TPPAbilityProvider;
import com.aknoia.crazypiece.network.ModNetwork;
import com.aknoia.crazypiece.network.packets.PacketReleaseAbility;
import com.aknoia.crazypiece.network.packets.PacketUseAbility;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Client input handling for the CrazyPiece key mappings and the ability bar.
 * <p>
 * Consumes the clicks of the keys defined in {@link KeyBindings} every client tick and,
 * while the ability bar is active, hijacks the mouse wheel and the vanilla hotbar keys
 * to move the ability bar selection instead.
 */
@Mod.EventBusSubscriber(modid = CrazyPiece.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AbilityBarInput {

    /** Key that used a MinePiece technique and has not been released yet; null if none. */
    private static KeyMapping heldTechniqueKey = null;

    private AbilityBarInput() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        Minecraft mc = Minecraft.getInstance();

        while (KeyBindings.OPEN_STATS_KEY.consumeClick()) {
            if (mc.screen == null) mc.setScreen(new StatsScreen());
        }
        while (KeyBindings.START_BATTLE_MODE.consumeClick()) {
            if (mc.getConnection() != null) AbilityHotbarOverlay.toggle();
        }

        boolean barActive = AbilityHotbarOverlay.isActive();

        // Ability slot selection
        KeyMapping[] abilityKeys = KeyBindings.ABILITY_KEYS;
        for (int i = 0; i < abilityKeys.length; i++) {
            while (abilityKeys[i].consumeClick()) {
                if (barActive && mc.screen == null) {
                    AbilityHotbarOverlay.setSelected(i);
                    if (CrazyConfig.quickCast) useSelected(mc, abilityKeys[i]);
                }
            }
        }

        while (KeyBindings.USE_ABILITY_KEY.consumeClick()) {
            if (barActive && mc.screen == null) useSelected(mc, KeyBindings.USE_ABILITY_KEY);
        }

        // isDown() is also false when a screen opens or the bar is closed
        if (heldTechniqueKey != null && !heldTechniqueKey.isDown()) releaseTechnique(mc);

        // While the ability bar is open, swallow the vanilla hotbar slot keys
        if (barActive) {
            for (KeyMapping hotbarKey : mc.options.keyHotbarSlots) {
                while (hotbarKey.consumeClick()) {
                    // discard
                }
            }
        }
    }

    /** Uses the ability in the selected slot; {@code key} is the one the player pressed for it. */
    private static void useSelected(Minecraft mc, KeyMapping key) {
        if (mc.player == null) return;
        AbilityView entry = AbilityHotbarOverlay.getSlot(AbilityHotbarOverlay.getSelected());
        if (entry == null) return;

        // Only the full ability id is sent: the server validates that it is unlocked
        String id = entry.id();
        boolean minePiece = MinePieceAbilityProvider.SOURCE.equals(entry.source());
        // True Prime Piece and MinePiece cooldowns are checked by the server
        if (!minePiece && !TPPAbilityProvider.SOURCE.equals(entry.source())) {
            if (!Mods.isLoaded(Mods.MINE_MINE_NO_MI)) return;
            if (MmnmAbilities.isOnCooldown(mc.player, id)) return;
        }

        if (minePiece) {
            // Another key may still hold the previous technique: MinePiece has only one at a time
            if (heldTechniqueKey != null && heldTechniqueKey != key) releaseTechnique(mc);
            heldTechniqueKey = key;
        }
        ModNetwork.CHANNEL.sendToServer(new PacketUseAbility(id));
    }

    private static void releaseTechnique(Minecraft mc) {
        heldTechniqueKey = null;
        if (mc.getConnection() != null) ModNetwork.sendToServer(new PacketReleaseAbility());
    }

    /** Scrolling moves the ability bar selection instead of the vanilla hotbar. */
    @SubscribeEvent
    public static void onScroll(InputEvent.MouseScrollingEvent event) {
        if (!AbilityHotbarOverlay.isActive() || Minecraft.getInstance().screen != null) return;
        AbilityHotbarOverlay.setSelected(
                AbilityHotbarOverlay.getSelected() - (int) Math.signum(event.getScrollDelta()));
        event.setCanceled(true);
    }
}
