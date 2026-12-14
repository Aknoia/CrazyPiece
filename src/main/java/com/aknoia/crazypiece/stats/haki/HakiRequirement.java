package com.aknoia.crazypiece.stats.haki;

/**
 * One condition of a {@link HakiStep}.
 *
 * @param key     last part of the lang key {@code gui.crazypiece.haki.requirement.*}
 * @param current value the player has now
 * @param needed  value to reach; 0 for a condition that is only described, without progress
 */
public record HakiRequirement(String key, double current, double needed) {

    public static HakiRequirement described(String key) {
        return new HakiRequirement(key, 0.0, 0.0);
    }

    public boolean hasProgress() {
        return needed > 0.0;
    }

    public boolean isMet() {
        return hasProgress() && current >= needed;
    }
}
