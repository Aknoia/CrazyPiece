package com.aknoia.crazypiece.integration;

import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.LoadingModList;

/**
 * Mod ids of every external mod CrazyPiece integrates with, plus presence checks.
 * <p>
 * Always check {@link #isLoaded(String)} before touching a class that imports code from
 * one of these mods: none of them is guaranteed to be installed.
 */
public final class Mods {
    public static final String MINE_MINE_NO_MI = "mineminenomi";
    public static final String MMNM_AWAKEN_PATH = "mineminenomiawakenpath";
    public static final String MMNM_BLACKBLADES = "blackblades";
    public static final String MMNM_BLITZ_UTILITY = "blitzutility";
    public static final String MINE_PIECE = "minepiece";
    public static final String TRUE_PRIME_PIECE = "trueprimepiecetwo";
    public static final String HAK_MINE_PIECE = "hakminepiece";
    public static final String VOID_CENTURY = "voidcentury";
    public static final String VALKYRIEN_SKIES = "valkyrienskies";
    public static final String PLAYER_ANIMATOR = "playeranimator";
    public static final String PHOTON = "photon";

    private Mods() {}

    /**
     * Works both after mod loading ({@link ModList}) and during early loading, e.g. from the
     * mixin plugin ({@link LoadingModList}).
     */
    public static boolean isLoaded(String modId) {
        ModList list = ModList.get();
        if (list != null) {
            return list.isLoaded(modId);
        }
        LoadingModList loading = LoadingModList.get();
        return loading != null && loading.getModFileById(modId) != null;
    }
}
