package com.aknoia.crazypiece.client.input;

import com.aknoia.crazypiece.client.hud.AbilityHotbarOverlay;
import net.minecraftforge.client.settings.IKeyConflictContext;
import net.minecraftforge.client.settings.KeyConflictContext;

/**
 * Key conflict context for the ability bar keys.
 * <p>
 * Active only in game while the ability bar is shown, so the ability keys (1..0 by default)
 * do not conflict with the vanilla hotbar keys bound to the same physical keys.
 */
public enum AbilityKeyContext implements IKeyConflictContext {
    ABILITY_BAR;

    @Override
    public boolean isActive() {
        return KeyConflictContext.IN_GAME.isActive() && AbilityHotbarOverlay.isActive();
    }

    @Override
    public boolean conflicts(IKeyConflictContext other) {
        return this == other;
    }
}
