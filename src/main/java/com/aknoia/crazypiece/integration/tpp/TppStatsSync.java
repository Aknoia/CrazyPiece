package com.aknoia.crazypiece.integration.tpp;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.stats.PlayerStats;

import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;

/**
 * Syncs the CrazyPiece bounty into True Prime Piece's player variables and neutralizes TPP's own
 * passive stats (via reflection only). Does nothing when TPP is not installed; failures are ignored.
 * The reflective handles are looked up once; when the bounty changes, TPP's own sync sends it to
 * the client, so the TPP screens show the new value at once.
 */
public final class TppStatsSync {
    private static final String VARIABLES_CLASS = "net.mcreator.trueprimepiecetwo.network.TrueprimepiecetwoModVariables";
    private static final String[] PASSIVE_STATS = {"Health", "Strength", "Toughness", "Agility"};

    /** Set once the lookup ran; after a failure everything stays null and sync does nothing. */
    private static boolean looked;
    private static Capability<Object> capability;
    private static Field bountyField;
    private static Field[] passiveFields;
    private static Method syncMethod;

    private TppStatsSync() {}

    public static void sync(Player player, PlayerStats stats) {
        if (!Mods.isLoaded(Mods.TRUE_PRIME_PIECE)) return;
        Capability<Object> cap = capability();
        if (cap == null) return;
        player.getCapability(cap, (Direction) null).ifPresent(targetVars -> {
            try {
                Field[] passive = fields(targetVars.getClass());
                if (passive == null) return;
                // Bounty is used by TPP for achievements, fruit masteries and Haki
                double bounty = (double) stats.getBounty();
                boolean changed = bountyField.getDouble(targetVars) != bounty;
                bountyField.setDouble(targetVars, bounty);

                // Neutralize TPP's passive stats by setting them to 0.0: at 0.0 its
                // Healthontick, Agilityontick and Toughnessontick procedures do NOT touch attributes
                for (Field f : passive) f.setDouble(targetVars, 0.0);

                if (changed && syncMethod != null && !player.level().isClientSide()) {
                    syncMethod.invoke(targetVars, player);
                }
            } catch (Exception ignored) {
                // Best effort: TPP layout changed or is unavailable
            }
        });
    }

    @SuppressWarnings("unchecked")
    private static synchronized Capability<Object> capability() {
        if (!looked) {
            looked = true;
            try {
                Class<?> varsClass = Class.forName(VARIABLES_CLASS);
                capability = (Capability<Object>) varsClass.getField("PLAYER_VARIABLES_CAPABILITY").get(null);
            } catch (Throwable ignored) {
                // Best effort: TPP layout changed or is unavailable
            }
        }
        return capability;
    }

    /** The passive stat fields of TPP's PlayerVariables class, looked up the first time. */
    private static synchronized Field[] fields(Class<?> varsClass) {
        if (passiveFields == null) {
            try {
                Field[] found = new Field[PASSIVE_STATS.length];
                for (int i = 0; i < PASSIVE_STATS.length; i++) found[i] = varsClass.getField(PASSIVE_STATS[i]);
                bountyField = varsClass.getField("bounty");
                try {
                    syncMethod = varsClass.getMethod("syncPlayerVariables", Entity.class);
                } catch (NoSuchMethodException e) {
                    syncMethod = null;
                }
                passiveFields = found;
            } catch (Exception ignored) {
                return null;
            }
        }
        return passiveFields;
    }
}
