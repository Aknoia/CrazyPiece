package com.aknoia.crazypiece.integration.ability;

import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public record AbilityView(String id, String source, boolean passive, Component name,
        IconRef icon, List<Component> description, List<Component> stats,
        boolean unlocked, Component lockReason)
{
	/** The id as the original mod knows it, without the source prefix. */
    public String rawId() {
        String prefix = source + ":";
        return id.startsWith(prefix) ? id.substring(prefix.length()) : id;
    }
}