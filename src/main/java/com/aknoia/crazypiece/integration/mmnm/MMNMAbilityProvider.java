package com.aknoia.crazypiece.integration.mmnm;

import java.util.ArrayList;
import java.util.List;

import com.aknoia.crazypiece.integration.ability.AbilityProvider;
import com.aknoia.crazypiece.integration.ability.AbilityView;
import com.aknoia.crazypiece.integration.ability.IconRef;

import net.minecraft.world.entity.player.Player;

public class MMNMAbilityProvider implements AbilityProvider {
    public static final String SOURCE = "mmnm";

    @Override
    public String source() {
        return SOURCE;
    }

    @Override
    public List<AbilityView> getAll(Player player) {
        List<AbilityView> out = new ArrayList<>();
        for (AbilityInfo info : AbilityInfo.getAbilitiesWithInfo(player)) {
            out.add(new AbilityView(
                    info.id(),   // already namespaced (mineminenomi:...): a second prefix makes it an invalid ResourceLocation
                    source(),
                    info.isPassive(),
                    info.name(),
                    info.icon() != null ? IconRef.single(info.icon()) : null,
                    info.description(),
                    info.stats(),
                    true,   // MMNM ti dà solo quelle già sbloccate
                    null
            ));
        }
        return out;
    }

    @Override
    public void equip(Player player, AbilityView ability, int slot) {
        // TODO: dipende da come equipaggi le abilità MMNM (vedi nota)
    }
}