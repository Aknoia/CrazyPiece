package com.aknoia.crazypiece.registry;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.aknoia.crazypiece.integration.ability.AbilityProvider;
import com.aknoia.crazypiece.integration.ability.AbilityView;
import com.aknoia.crazypiece.integration.minepiece.MinePieceAbilityProvider;
import com.aknoia.crazypiece.integration.mmnm.MMNMAbilityProvider;
import com.aknoia.crazypiece.integration.tpp.TPPAbilityProvider;
import com.mojang.logging.LogUtils;

import net.minecraft.world.entity.player.Player;

public class AbilityRegistry {
	private static final List<AbilityProvider> PROVIDERS = new ArrayList<>();

    // cache: id -> view, ricostruita solo con refresh()
    private static Map<String, AbilityView> cache = new LinkedHashMap<>();

    private AbilityRegistry() {}

    /** Da chiamare una volta all'avvio (setup comune / client setup). */
    public static void init() {
        if (!PROVIDERS.isEmpty()) return;
        register(new MMNMAbilityProvider());
        register(new TPPAbilityProvider());
        register(new MinePieceAbilityProvider());
    }

    public static void register(AbilityProvider provider) {
        PROVIDERS.add(provider);
    }

    /** Ricalcola tutto. Chiamalo all'apertura del pannello, non a ogni frame. */
    public static void refresh(Player player) {
        Map<String, AbilityView> fresh = new LinkedHashMap<>();
        for (AbilityProvider p : PROVIDERS) {
            try {
                for (AbilityView v : p.getAll(player)) {
                    fresh.putIfAbsent(v.id(), v);
                }
            } catch (Exception e) {
                // un provider rotto (mod mancante, reflection fallita) non deve bloccare gli altri
                LogUtils.getLogger().error("Provider {} fallito", p.source(), e);
            }
        }
        cache = fresh;
    }

    public static List<AbilityView> getAll() {
        return new ArrayList<>(cache.values());
    }

    public static List<AbilityView> getUnlocked() {
        return cache.values().stream().filter(AbilityView::unlocked).toList();
    }

    public static List<AbilityView> getBySource(String source) {
        return cache.values().stream().filter(v -> v.source().equals(source)).toList();
    }

    public static Optional<AbilityView> getById(String id) {
        return Optional.ofNullable(cache.get(id));
    }

    /** Inoltra l'equip al provider giusto in base alla sorgente. */
    public static void equip(Player player, AbilityView ability, int slot) {
        if (!ability.unlocked()) return; // controllo estetico: quello vero va fatto lato server
        for (AbilityProvider p : PROVIDERS) {
            if (p.source().equals(ability.source())) {
                p.equip(player, ability, slot);
                return;
            }
        }
    }
}
