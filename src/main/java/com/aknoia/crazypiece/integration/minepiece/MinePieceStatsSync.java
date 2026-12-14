package com.aknoia.crazypiece.integration.minepiece;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import org.slf4j.Logger;

import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.stats.PlayerStats;
import com.mojang.logging.LogUtils;

import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;

/**
 * Pushes the CrazyPiece bounty into MinePiece's player variables (via reflection only, so no
 * MinePiece class is loaded). Does nothing when MinePiece is not installed; failures are ignored.
 * <p>
 * The CrazyPiece bounty is the only source: {@link #enforce} (once per second) writes it back
 * whenever MinePiece or an addon (Void Century: kill rewards, crew bounty, bounty pacing, its
 * commands) changed {@code PlayerBounty}.
 */
public final class MinePieceStatsSync {
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final String VARIABLES_CLASS = "net.mcreator.minepiece.network.MinepieceModVariables";
    private static final String PLAYER_VARIABLES_CLASS = VARIABLES_CLASS + "$PlayerVariables";

    /** MinePiece stores PlayerBounty in thousands (it multiplies it by 1000 when displaying it). */
    private static final double BOUNTY_UNIT = 1000.0d;
    /** Differences below this (in thousands) are rounding, not a change. */
    private static final double BOUNTY_EPSILON = 1.0e-6d;

    /** Reflective handles, looked up once. */
    private record Access(Capability<Object> capability, Field bounty, Method sync) {}

    private static volatile Access access;
    private static volatile boolean accessFailed;

    private MinePieceStatsSync() {}

    /** Writes the bounty and resyncs MinePiece's variables to the client (login, respawn, stat changes). */
    public static void sync(Player player, PlayerStats stats) {
        write(player, stats, true);
    }

    /** Writes the bounty only if {@code PlayerBounty} differs from the CrazyPiece one. */
    public static void enforce(Player player, PlayerStats stats) {
        write(player, stats, false);
    }

    private static void write(Player player, PlayerStats stats, boolean always) {
        if (!Mods.isLoaded(Mods.MINE_PIECE)) return;
        Access a = access();
        if (a == null) return;
        player.getCapability(a.capability(), (Direction) null).ifPresent(vars -> {
            try {
                double target = stats.getBounty() / BOUNTY_UNIT;
                if (!always && Math.abs(a.bounty().getDouble(vars) - target) < BOUNTY_EPSILON) return;
                a.bounty().setDouble(vars, target);
                a.sync().invoke(vars, player);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // Best effort: MinePiece layout changed
            }
        });
    }

    /** The reflective handles, or null if MinePiece's layout is not the expected one. */
    private static Access access() {
        Access a = access;
        if (a != null || accessFailed) return a;
        try {
            Field capField = Class.forName(VARIABLES_CLASS).getField("PLAYER_VARIABLES_CAPABILITY");
            @SuppressWarnings("unchecked")
            Capability<Object> cap = (Capability<Object>) capField.get(null);
            if (cap == null) return null; // Not registered yet: try again later
            Class<?> varsClass = Class.forName(PLAYER_VARIABLES_CLASS);
            a = new Access(cap, varsClass.getField("PlayerBounty"), varsClass.getMethod("syncPlayerVariables", Entity.class));
            access = a;
            return a;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            accessFailed = true;
            LOGGER.warn("Could not access MinePiece's PlayerBounty: the bounty will not be synced", e);
            return null;
        }
    }
}
