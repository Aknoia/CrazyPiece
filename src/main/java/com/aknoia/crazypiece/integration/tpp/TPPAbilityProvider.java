package com.aknoia.crazypiece.integration.tpp;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.ability.AbilityProvider;
import com.aknoia.crazypiece.integration.ability.AbilityView;
import com.aknoia.crazypiece.integration.ability.IconRef;
import com.aknoia.crazypiece.util.CapabilityNbt;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public class TPPAbilityProvider implements AbilityProvider {
	/** Source name, also the namespace of the ability ids ({@code tpp:combat/strike}). */
	public static final String SOURCE = "tpp";
	private static final String CAP_KEY = "trueprimepiecetwo:player_variables";
	private static final String BASE_MASTERY = "basecombatmastery";
	
    @Override
    public String source() {
        return SOURCE;
    }

    @Override
    public List<AbilityView> getAll(Player player) {
        List<AbilityView> out = new ArrayList<>();
        // Without TPP its Combat abilities would be listed anyway
        if (player == null || !Mods.isLoaded(Mods.TRUE_PRIME_PIECE)) return out;

        // Only the capabilities, read once for the whole list
        CompoundTag vars = CapabilityNbt.read(player, CAP_KEY);

        for (Map<String, String> a : TPPAbilitysList.ABILITIES) {
            String field = a.get("masteryField");
            if (!a.containsKey("move") || !isOwned(a.get("type"), vars)) continue;
            
            
            String name = a.get("name");
            String type = a.get("type");
            int req = parseInt(a.get("req"));

            double mastery = vars.getDouble(field);
            boolean unlocked = mastery >= req;

            Component lockReason = unlocked ? null
                    : Component.translatable("gui.crazypiece.ability_hotbar.tpp.requires_mastery", req, (int) mastery);

            out.add(new AbilityView(
                    makeId(type, name),
                    source(),
                    false,
                    Component.literal(name),
                    iconFor(a),
                    List.of(Component.literal(a.getOrDefault("description", ""))),
                    List.of(Component.translatable("gui.crazypiece.ability_hotbar.tpp.mastery_stat", type, req)),
                    unlocked,
                    lockReason
            ));
        }
        return out;
    }

    @Override
    public void equip(Player player, AbilityView ability, int slot) {
        // TODO: vedi nota sotto
    }
    
    private static IconRef iconFor(Map<String, String> a) {
    	String icon = a.get("icon");
        if (icon == null || icon.isBlank()) return null;
        return IconRef.single(
                new ResourceLocation(CrazyPiece.MODID, "textures/abilities/tpp/" + icon + ".png"),
                32);   // lato reale dei tuoi PNG
    }

    static String makeId(String type, String name) {
        // Locale.ROOT: with the Turkish locale "I" would become a dotless "ı" and the id would change
        String n = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "_").replaceAll("^_|_$", "");
        return SOURCE + ":" + type.toLowerCase(Locale.ROOT) + "/" + n;
    }

    private static int parseInt(String s) {
        try { return Integer.parseInt(s.trim()); }
        catch (Exception e) { return 0; }
    }
    
    static boolean isOwned(String type, CompoundTag vars) {
    	return "Combat".equals(type)
    			|| type.equals(vars.getString("devilfruit"))
    			|| type.equals(vars.getString("swordstyle"));
    }
}
