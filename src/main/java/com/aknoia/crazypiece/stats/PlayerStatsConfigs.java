package com.aknoia.crazypiece.stats;

/**
 * Balancing constants for the CrazyPiece player stats: limits, level curve, how each stat
 * scales, training-point costs, combat/regen rules and kill/death rewards.
 */
public class PlayerStatsConfigs {
    // Limits
    public static final int MAX_PER_STAT = 200;
    public static final int MAX_LEVEL = 100;

    // Level and experience
    public static final double EXP_BASE     = 100;   // Experience needed for the first level
    public static final double EXP_EXPONENT = 1.6;   // 1.0 = linear, 2.0 = steep
    public static final int    TP_PER_LEVEL = 5;     // Training points gained per level

    // Vitality -> max health
    public static final double VIT_SCALING_MIN = 1.0;   // Starting health per point
    public static final double VIT_SCALING_MAX = 2.5;   // Max health per point
    public static final double VIT_KNEE        = 100;   // Points at which the max scaling is reached

    // Strength -> damage
    public static final double STR_SCALING = 0.4;       // Extra damage per point

    // Defense -> damage reduction
    public static final double DEF_SCALING           = 1.0;  // Defense per point
    public static final double DEF_SOFTCAP           = 100;  // Defense at the soft cap
    public static final double DEF_SOFTCAP_REDUCTION = 0.50; // 50% reduction at the soft cap
    public static final double DEF_REDUCTION_CAP     = 0.80; // Max reduction

    // Agility -> dodge chance
    public static final double AGI_SCALING = 1.0;  // Agility per point
    public static final double AGI_HALF    = 150;  // Agility needed for half of the max dodge chance
    public static final double DODGE_CAP   = 0.40; // Max dodge chance

    // Training point cost: the same for every stat point
    public static final int STAT_POINT_COST = 1;

    // Vanilla attribute base values forced on the player (other mods may change them)
    public static final double BASE_MAX_HEALTH     = 20.0;
    public static final double BASE_ATTACK_DAMAGE  = 1.0;
    public static final double BASE_MOVEMENT_SPEED = 0.1;

    // Effects longer than this (in ticks, 1 hour) count as "infinite" passive buffs and are blocked
    public static final int PERSISTENT_EFFECT_THRESHOLD_TICKS = 72000;

    // Periodic server-side maintenance (passive buff cleanup + regen), in ticks
    public static final int MAINTENANCE_INTERVAL_TICKS = 20;

    // Out-of-combat regeneration
    public static final long  OUT_OF_COMBAT_TICKS        = 200L;  // 10 seconds without combat
    public static final float OUT_OF_COMBAT_HEAL_PERCENT = 0.05f; // Of max health, per maintenance run
    public static final float OUT_OF_COMBAT_MIN_HEAL     = 1.0f;

    // Death and kill rewards
    public static final double DEATH_BOUNTY_LOSS_FRACTION  = 0.15; // Bounty lost on death
    public static final double KILL_EXP_MIN                = 5.0;
    public static final double KILL_EXP_PER_MAX_HEALTH     = 1.5;  // Exp per point of the victim's max health
    public static final double KILL_EXP_HOSTILE_MULTIPLIER = 1.25; // Extra exp for hostile mobs
    public static final double KILL_BOUNTY_PER_EXP         = 10;   // Bounty gained per exp point
}
