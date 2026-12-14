package com.aknoia.crazypiece.integration.ability;

import java.util.List;

import net.minecraft.world.entity.player.Player;

public interface AbilityProvider {
	 String source();                                   // "mmnm", "tpp"
	 List<AbilityView> getAll(Player p);                // tutte, con unlocked true/false
	 default List<AbilityView> getUnlocked(Player p) {
	     return getAll(p).stream().filter(AbilityView::unlocked).toList();
	 }
	 void equip(Player p, AbilityView a, int slot);     // lato client: manda il pacchetto
	}