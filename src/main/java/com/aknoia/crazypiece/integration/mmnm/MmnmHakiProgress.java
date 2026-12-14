package com.aknoia.crazypiece.integration.mmnm;

import java.util.List;

import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.stats.haki.HakiProgress;
import com.aknoia.crazypiece.stats.haki.HakiType;

import net.minecraft.server.level.ServerPlayer;
import xyz.pixelatedw.mineminenomi.abilities.haki.HakiHelper;
import xyz.pixelatedw.mineminenomi.abilities.haki.HaoshokuHakiAbility;
import xyz.pixelatedw.mineminenomi.api.abilities.AbilityCore;
import xyz.pixelatedw.mineminenomi.config.ServerConfig;
import xyz.pixelatedw.mineminenomi.data.entity.ability.AbilityCapability;
import xyz.pixelatedw.mineminenomi.data.entity.haki.HakiCapability;
import xyz.pixelatedw.mineminenomi.data.entity.haki.IHakiData;

/**
 * Reads the haki exp of Mine Mine no Mi, shown only without MinePiece. Server only: MMNM updates the client copy just when an
 * ability is unlocked. Imports MMNM classes: call it only if the mod is loaded.
 */
public final class MmnmHakiProgress {
    private MmnmHakiProgress() {}

    public static void read(ServerPlayer player, List<HakiProgress> out) {
        IHakiData data = HakiCapability.get(player).orElse(null);
        if (data == null) return;
        float limit = ServerConfig.getHakiExpLimit();

        out.add(new HakiProgress(Mods.MINE_MINE_NO_MI, HakiType.OBSERVATION,
                rank(player, xyz.pixelatedw.mineminenomi.api.enums.HakiType.KENBUNSHOKU),
                data.getKenbunshokuHakiExp(), limit, true, List.of()));
        out.add(new HakiProgress(Mods.MINE_MINE_NO_MI, HakiType.ARMAMENT,
                rank(player, xyz.pixelatedw.mineminenomi.api.enums.HakiType.BUSOSHOKU),
                data.getBusoshokuHakiExp(), limit, true, List.of()));
        // Haoshoku has no exp of its own: its power and its unlock look at the total of the other two
        out.add(new HakiProgress(Mods.MINE_MINE_NO_MI, HakiType.CONQUEROR, HakiProgress.NO_RANK,
                data.getTotalHakiExp(), data.getMaxHakiExp(),
                AbilityCapability.hasUnlockedAbility(player, (AbilityCore<?>) HaoshokuHakiAbility.INSTANCE.get()), List.of()));
    }

    private static int rank(ServerPlayer player, xyz.pixelatedw.mineminenomi.api.enums.HakiType type) {
        return HakiHelper.getHakiRank(type, player).ordinal();
    }
}
