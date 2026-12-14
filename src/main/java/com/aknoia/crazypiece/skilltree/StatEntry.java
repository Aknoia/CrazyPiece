package com.aknoia.crazypiece.skilltree;

/** One label/value row of a skill node's stats table (from the skill JSON {@code stats} array). */
public class StatEntry {
    public final String label;
    public final String value;

    public StatEntry(String label, String value) {
        this.label = label;
        this.value = value;
    }
}
