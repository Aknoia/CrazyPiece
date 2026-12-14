package com.aknoia.crazypiece.integration.minepiece;

import java.util.List;

import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.ability.AbilityProvider;
import com.aknoia.crazypiece.integration.ability.AbilityView;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/**
 * MinePiece techniques for the ability panel. Only the server knows which ones are unlocked, so
 * this shows the last list it sent ({@code PacketSyncTechniques}): the usable techniques and, locked,
 * those that need a higher bounty. No MinePiece class is used here.
 */
public class MinePieceAbilityProvider implements AbilityProvider {
    /** Source name, also the namespace of the ability ids. */
    public static final String SOURCE = Mods.MINE_PIECE;

    /** Client side: last list received from the server. */
    private static List<MinePieceTechnique> techniques = List.of();

    public static void setTechniques(List<MinePieceTechnique> list) {
        techniques = List.copyOf(list);
    }

    /** The listed technique with the given full id, or null. */
    static MinePieceTechnique find(String id) {
        for (MinePieceTechnique technique : techniques) {
            if (technique.id().equals(id)) return technique;
        }
        return null;
    }

    @Override
    public String source() {
        return SOURCE;
    }

    @Override
    public List<AbilityView> getAll(Player player) {
        return techniques.stream().map(MinePieceAbilityProvider::toView).toList();
    }

    @Override
    public void equip(Player player, AbilityView ability, int slot) {
        // Nothing to do: the CrazyPiece hotbar saves its own slots
    }

    private static AbilityView toView(MinePieceTechnique technique) {
        Component cost = Component.translatable("gui.crazypiece.ability_hotbar.minepiece.cost", technique.cost());
        if (technique.usable()) {
            return new AbilityView(technique.id(), SOURCE, false, Component.literal(technique.name()), null,
                    List.of(), List.of(cost), true, null);
        }
        // Held back by MinePiece until the player's bounty reaches the grade: shown, but not usable
        Component reason = Component.translatable("gui.crazypiece.ability_hotbar.minepiece.requires_bounty",
                technique.requiredBountyMillions());
        return new AbilityView(technique.id(), SOURCE, false, Component.literal(technique.name()), null,
                List.of(reason), List.of(cost), false, reason);
    }
}
