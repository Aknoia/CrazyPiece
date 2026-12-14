package com.aknoia.crazypiece.skilltree;

/**
 * Enums used by the skill-tree JSON files. Each constant's {@code key} is the value accepted in
 * JSON (matched case/separator-insensitively by {@code CrazyUtils.parseEnumNormalized}).
 */
public class SkillTreeEnums {
    /** Point types an unlock option can cost. */
    public static enum PointType {
        ACCURACY("ACCURACY"),
        TECHNOLOGY("TECHNOLOGY"),
        MARTIAL("MARTIAL"),
        WEAPON_MASTERY("WEAPON_MASTERY");

        public final String key;
        PointType(String key) { this.key = key; }
    }

    /** What a skill does. */
    public static enum AbilityEffect {
        NONE("NONE"),
        SPECIAL_ATTACK("SPECIAL_ATTACK"),
        DODGE("DODGE"),
        MOVEMENT("MOVEMENT"),
        HEAL("HEAL"),
        DEFENSE("DEFENSE"),
        BUFF("BUFF"),
        DEBUFF("DEBUFF");

        public final String key;
        AbilityEffect(String key) { this.key = key; }
    }

    /** Skill-tree classes (one tab each). */
    public static enum SkillTreeClasses {
        AXE("AXE"),
        BISENTO("BISENTO"),
        BLACK_LEG("BLACKLEG"),
        BLUDGEON("BLUDGEON"),
        BRAWLER("BRAWLER"),
        CYBORG("CYBORG"),
        DOCTOR("DOCTOR"),
        ELECTRO("ELECTRO"),
        FISHMAN("FISHMAN"),
        HASSHOKEN("HASSHOKEN"),
        LUNARIAN("LUNARIAN"),
        NITORYU("NITORYU"),
        OKAMA("OKAMA"),
        ONI("ONI"),
        ROKUSHIKI("ROKUSHIKI"),
        SNIPER("SNIPER"),
        SWORDSMAN("SWORDSMAN"),
        TWIN_BARREL("TWIN_BARREL"),
        WEATHER("WEATHER");

        public final String key;
        SkillTreeClasses(String key) { this.key = key; }
    }

    /** Unlock state of a node. */
    public static enum AbilityStatus {
        UNLOCKED("UNLOCKED"),
        AVAILABLE("AVAILABLE"),
        LOCKED("LOCKED");

        public final String key;
        AbilityStatus(String key) { this.key = key; }
    }
}
