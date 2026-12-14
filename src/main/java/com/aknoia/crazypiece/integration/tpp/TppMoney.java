package com.aknoia.crazypiece.integration.tpp;

import net.mcreator.trueprimepiecetwo.network.TrueprimepiecetwoModVariables;
import net.minecraft.server.level.ServerPlayer;

/**
 * True Prime Piece's Beli: the double {@code beli} of its player variables (its Beli items turn
 * into it when picked up). Server only. Call only when True Prime Piece is loaded.
 */
public final class TppMoney {
    private TppMoney() {}

    /** The Beli rounded down: fractions (TPP sometimes adds 1% of a value) are ignored. */
    public static long get(ServerPlayer player) {
        TrueprimepiecetwoModVariables.PlayerVariables vars = variables(player);
        return vars == null ? 0L : (long) Math.floor(Math.max(0.0d, vars.beli));
    }

    /** Sets the Beli and sends TPP's variables to the player. Returns the value now stored. */
    public static long set(ServerPlayer player, long value) {
        TrueprimepiecetwoModVariables.PlayerVariables vars = variables(player);
        if (vars == null) return 0L;
        vars.beli = (double) Math.max(0L, value);
        vars.syncPlayerVariables(player);
        return get(player);
    }

    private static TrueprimepiecetwoModVariables.PlayerVariables variables(ServerPlayer player) {
        return player.getCapability(TrueprimepiecetwoModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElse(null);
    }
}
