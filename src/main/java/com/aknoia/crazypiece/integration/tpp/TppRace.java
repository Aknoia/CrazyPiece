package com.aknoia.crazypiece.integration.tpp;

import org.jetbrains.annotations.Nullable;

import com.aknoia.crazypiece.integration.voidcentury.VoidCenturyRace;

import net.mcreator.trueprimepiecetwo.network.TrueprimepiecetwoModVariables;
import net.minecraft.server.level.ServerPlayer;

/**
 * True Prime Piece's race (its {@code Race} variable), set from the race chosen in our selection.
 * True Prime Piece has Human, Fishman, Mink, Skypian, Giant, Buccaneer, Lunarian, Oni and Vampire;
 * a race it lacks (Mine Mine no Mi's Cyborg) becomes Human.
 * <p>
 * This class imports TPP classes: use it ONLY after checking
 * {@code Mods.isLoaded(Mods.TRUE_PRIME_PIECE)}.
 */
public final class TppRace {
    /** What True Prime Piece stores before its race spin: two quote characters. */
    private static final String NO_RACE = "\"\"";
    /** TPP gives Minks and Fishmen one of 7 variants. */
    private static final int VARIANTS = 7;

    private TppRace() {}

    /**
     * The True Prime Piece race for a Mine Mine no Mi race id (e.g. {@code mineminenomi:mink}) and,
     * when the player is a Mine Mine no Mi human, the Void Century race.
     */
    public static String of(String mmnmRaceId, @Nullable VoidCenturyRace voidCenturyRace) {
        if (voidCenturyRace != null) {
            return switch (voidCenturyRace) {
                case GIANT -> "Giant";
                case SKYPIEAN -> "Skypian";
                case BUCCANEER -> "Buccaneer";
            };
        }
        String path = mmnmRaceId.substring(mmnmRaceId.indexOf(':') + 1);
        if (path.startsWith("fishman")) return "Fishman";
        if (path.startsWith("mink")) return "Mink";
        if (path.startsWith("skypiea")) return "Skypian";
        return "Human";
    }

    public static boolean hasRace(ServerPlayer player) {
        TrueprimepiecetwoModVariables.PlayerVariables vars = variables(player);
        return vars != null && !vars.Race.isEmpty() && !NO_RACE.equals(vars.Race);
    }

    public static void set(ServerPlayer player, String race) {
        TrueprimepiecetwoModVariables.PlayerVariables vars = variables(player);
        if (vars == null || race.equals(vars.Race)) return;
        vars.Race = race;
        if ((race.equals("Mink") || race.equals("Fishman")) && vars.minktype == 0) {
            vars.minktype = 1 + player.getRandom().nextInt(VARIANTS);
        }
        vars.syncPlayerVariables(player);
    }

    private static TrueprimepiecetwoModVariables.PlayerVariables variables(ServerPlayer player) {
        return player.getCapability(TrueprimepiecetwoModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElse(null);
    }
}