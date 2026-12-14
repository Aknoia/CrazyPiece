package com.aknoia.crazypiece.integration.minepiece;

import java.util.ArrayList;
import java.util.List;

import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.voidcentury.VoidCenturyHaki;
import com.aknoia.crazypiece.stats.haki.HakiProgress;
import com.aknoia.crazypiece.stats.haki.HakiRequirement;
import com.aknoia.crazypiece.stats.haki.HakiStep;
import com.aknoia.crazypiece.stats.haki.HakiType;

import net.mcreator.minepiece.init.MinepieceModAttributes;
import net.mcreator.minepiece.network.MinepieceModVariables;
import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;

/**
 * Reads the haki level and exp of MinePiece, which its addons share: HakMinePiece's items raise the same
 * levels and Void Century adds the advanced Haki. Server only (the Haoshoku is an advancement). Imports
 * MinePiece classes: call it only if the mod is loaded.
 */
public final class MinePieceHakiProgress {
    public static final int MAX_LEVEL = 10;

    /** Exp needed for a level in {@code GainHakiEXPProcedure}; after it part of the exp is kept. */
    private static final float ARMAMENT_EXP = 3000.0f;
    private static final float OBSERVATION_EXP = 300.0f;

    /** MinePiece stores the bounty in thousands. */
    private static final double BOUNTY_UNIT = 1000.0;

    private static final ResourceLocation HAOSHOKU =
            ResourceLocation.fromNamespaceAndPath(Mods.MINE_PIECE, "skill_haoshoku_haki");

    private MinePieceHakiProgress() {}

    public static void read(ServerPlayer player, List<HakiProgress> out) {
        MinepieceModVariables.PlayerVariables vars =
                player.getCapability(MinepieceModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElse(null);
        if (vars == null) return;
        boolean voidCentury = Mods.isLoaded(Mods.VOID_CENTURY);
        double bounty = vars.PlayerBounty * BOUNTY_UNIT;

        int observation = observationLevel(player);
        List<HakiStep> observationSteps = levelSteps(player, observation);
        if (voidCentury) observationSteps.add(VoidCenturyHaki.futureSightStep(player, bounty, observation));
        out.add(new HakiProgress(Mods.MINE_PIECE, HakiType.OBSERVATION, observation,
                (float) vars.ExpObservation, OBSERVATION_EXP, true, observationSteps));

        int armament = armamentLevel(player);
        List<HakiStep> armamentSteps = levelSteps(player, armament);
        if (voidCentury) armamentSteps.add(VoidCenturyHaki.ryuoStep(player, bounty));
        out.add(new HakiProgress(Mods.MINE_PIECE, HakiType.ARMAMENT, armament,
                (float) vars.ExpArmament, ARMAMENT_EXP, true, armamentSteps));

        boolean haoshoku = hasHaoshoku(player);
        List<HakiStep> haoshokuSteps = new ArrayList<>();
        if (!haoshoku) {
            haoshokuSteps.add(new HakiStep("haoshoku", List.of(HakiRequirement.described(
                    Mods.isLoaded(Mods.HAK_MINE_PIECE) ? "haoshoku_luck_or_item" : "haoshoku_luck"))));
        }
        if (voidCentury) haoshokuSteps.add(VoidCenturyHaki.infusionStep(player, bounty));
        out.add(new HakiProgress(Mods.MINE_PIECE, HakiType.CONQUEROR, HakiProgress.NO_RANK, 0.0f, 0.0f,
                haoshoku, haoshokuSteps));
    }

    /** The next level needs only exp, or an item of HakMinePiece; Void Century can stop the exp for a while. */
    private static List<HakiStep> levelSteps(ServerPlayer player, int level) {
        List<HakiStep> steps = new ArrayList<>();
        if (level >= MAX_LEVEL) return steps;

        List<HakiRequirement> requirements = new ArrayList<>();
        requirements.add(HakiRequirement.described(Mods.isLoaded(Mods.HAK_MINE_PIECE) ? "exp_or_item" : "exp"));
        if (Mods.isLoaded(Mods.VOID_CENTURY) && VoidCenturyHaki.isHistoryMode(player)) {
            requirements.add(HakiRequirement.described("marineford"));
        }
        steps.add(new HakiStep("level", requirements));
        return steps;
    }

    public static int observationLevel(ServerPlayer player) {
        return level(player, (Attribute) MinepieceModAttributes.OBSERVATION_HAKI_LEVEL.get());
    }

    public static int armamentLevel(ServerPlayer player) {
        return level(player, (Attribute) MinepieceModAttributes.ARMAMENT_HAKI_LEVEL.get());
    }

    public static boolean hasHaoshoku(ServerPlayer player) {
        Advancement haoshoku = player.server.getAdvancements().getAdvancement(HAOSHOKU);
        return haoshoku != null && player.getAdvancements().getOrStartProgress(haoshoku).isDone();
    }

    private static int level(ServerPlayer player, Attribute attribute) {
        AttributeInstance instance = player.getAttribute(attribute);
        return instance == null ? 0 : (int) instance.getBaseValue();
    }
}
