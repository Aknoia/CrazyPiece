package com.aknoia.crazypiece.integration.minepiece;

import com.aknoia.crazypiece.integration.SharedStyle;

import net.mcreator.minepiece.network.MinepieceModVariables;
import net.mcreator.minepiece.procedures.SelectFighterProcedure;
import net.mcreator.minepiece.procedures.SelectGunmanProcedure;
import net.mcreator.minepiece.procedures.SelectSwordsmanProcedure;
import net.minecraft.server.level.ServerPlayer;

/**
 * MinePiece's generic Fighter, Swordsman and Gunman, the ones Void Century's styles stand for.
 * <p>
 * This class imports MinePiece classes: use it ONLY after checking
 * {@code Mods.isLoaded(Mods.MINE_PIECE)}.
 */
public final class MinePieceStyle {
    // Values of MinePiece's PlayerSkill1 variable
    private static final double NO_CHARACTER = 0.0;
    private static final double SWORDSMAN = 30.0;
    private static final double FIGHTER = 31.0;
    private static final double GUNMAN = 32.0;

    private MinePieceStyle() {}

    /**
     * Selects the style with MinePiece's own procedure, which also gives its weapon. That procedure
     * removes the current character and the eaten fruit, so it is used only when the player has
     * neither a fruit nor a character other than these three.
     *
     * @return false if the player keeps a different MinePiece character
     */
    /** Whether the player has neither a MinePiece character nor a MinePiece fruit. */
    public static boolean hasNothing(ServerPlayer player) {
        MinepieceModVariables.PlayerVariables vars =
                player.getCapability(MinepieceModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElse(null);
        return vars != null && vars.PlayerSkill1 == NO_CHARACTER && vars.PlayerDevilFruit.isEmpty();
    }

    public static boolean set(ServerPlayer player, SharedStyle style) {
        double skill = switch (style) {
            case FIGHTER -> FIGHTER;
            case SWORDSMAN -> SWORDSMAN;
            case SNIPER -> GUNMAN;
            default -> NO_CHARACTER;
        };
        MinepieceModVariables.PlayerVariables vars =
                player.getCapability(MinepieceModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElse(null);
        if (skill == NO_CHARACTER || vars == null) return false;
        double current = vars.PlayerSkill1;
        if (current == skill) return true;
        boolean replaceable = current == NO_CHARACTER || current == SWORDSMAN || current == FIGHTER || current == GUNMAN;
        if (!replaceable || !vars.PlayerDevilFruit.isEmpty()) return false;

        if (skill == FIGHTER) {
            SelectFighterProcedure.execute(player.level(), player);
        } else if (skill == SWORDSMAN) {
            SelectSwordsmanProcedure.execute(player.level(), player);
        } else {
            SelectGunmanProcedure.execute(player.level(), player);
        }
        return true;
    }
}