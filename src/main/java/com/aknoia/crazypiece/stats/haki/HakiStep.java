package com.aknoia.crazypiece.stats.haki;

import java.util.List;

/**
 * Something to reach in a Haki type (next level, advanced technique) and what it needs.
 *
 * @param key          last part of the lang key {@code gui.crazypiece.haki.step.*}
 * @param requirements what is needed; empty if the player already has it
 */
public record HakiStep(String key, List<HakiRequirement> requirements) {

    public static HakiStep reached(String key) {
        return new HakiStep(key, List.of());
    }

    public boolean isReached() {
        return requirements.isEmpty();
    }
}
