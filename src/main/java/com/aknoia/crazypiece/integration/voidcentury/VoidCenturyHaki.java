package com.aknoia.crazypiece.integration.voidcentury;

import java.util.ArrayList;
import java.util.List;

import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.stats.haki.HakiRequirement;
import com.aknoia.crazypiece.stats.haki.HakiStep;

import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;

/**
 * The advanced Haki of Void Century (Future Sight, Ryuo, Haoshoku Infusion), which are advancements.
 * Server only. Uses no Void Century class: without the mod the advancements do not exist.
 * <p>
 * The numbers are those of Void Century 6.5-fix (its in-game guide): check them when it is updated. Its
 * own counters (dodges, damage to the wall) have obfuscated keys, so they are described without progress.
 */
public final class VoidCenturyHaki {
    private static final ResourceLocation FUTURE_SIGHT = id("future_sight");
    private static final ResourceLocation RYUO = id("ryuo");
    private static final ResourceLocation INFUSION = id("haoshoku_infusion");

    private static final double FUTURE_SIGHT_BOUNTY = 500_000_000.0;
    private static final double RYUO_BOUNTY = 1_500_000_000.0;
    private static final double INFUSION_BOUNTY = 1_500_000_000.0;
    private static final int FUTURE_SIGHT_LEVEL = 10;

    private static final String HISTORY_MODE_RULE = "voidcenturyHistoryMode";

    private VoidCenturyHaki() {}

    public static boolean hasFutureSight(ServerPlayer player) {
        return hasAdvancement(player, FUTURE_SIGHT);
    }

    public static boolean hasRyuo(ServerPlayer player) {
        return hasAdvancement(player, RYUO);
    }

    public static boolean hasInfusion(ServerPlayer player) {
        return hasAdvancement(player, INFUSION);
    }

    public static HakiStep futureSightStep(ServerPlayer player, double bounty, int observationLevel) {
        if (hasFutureSight(player)) return HakiStep.reached("future_sight");
        return new HakiStep("future_sight", List.of(
                new HakiRequirement("bounty", bounty, FUTURE_SIGHT_BOUNTY),
                new HakiRequirement("observation_level", observationLevel, FUTURE_SIGHT_LEVEL),
                HakiRequirement.described("dodges")));
    }

    public static HakiStep ryuoStep(ServerPlayer player, double bounty) {
        if (hasRyuo(player)) return HakiStep.reached("ryuo");
        return new HakiStep("ryuo", List.of(
                new HakiRequirement("bounty", bounty, RYUO_BOUNTY),
                HakiRequirement.described("kairoseki_wall")));
    }

    public static HakiStep infusionStep(ServerPlayer player, double bounty) {
        if (hasInfusion(player)) return HakiStep.reached("infusion");
        return new HakiStep("infusion", List.of(
                new HakiRequirement("bounty", bounty, INFUSION_BOUNTY),
                HakiRequirement.described("near_death")));
    }

    /** In History Mode Void Century stops the haki exp of MinePiece until Marineford is over. */
    public static boolean isHistoryMode(ServerPlayer player) {
        GameRules rules = player.level().getGameRules();
        List<Boolean> values = new ArrayList<>(1);
        GameRules.visitGameRuleTypes(new GameRules.GameRuleTypeVisitor() {
            @Override
            public void visitBoolean(GameRules.Key<GameRules.BooleanValue> key, GameRules.Type<GameRules.BooleanValue> type) {
                if (key.getId().equals(HISTORY_MODE_RULE)) values.add(rules.getBoolean(key));
            }
        });
        return values.contains(Boolean.TRUE);
    }

    private static boolean hasAdvancement(ServerPlayer player, ResourceLocation id) {
        Advancement advancement = player.server.getAdvancements().getAdvancement(id);
        return advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone();
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Mods.VOID_CENTURY, path);
    }
}
