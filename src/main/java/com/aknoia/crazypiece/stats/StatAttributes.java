package com.aknoia.crazypiece.stats;

import java.util.UUID;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * Turns {@link PlayerStats} into vanilla attribute modifiers (Vitality -> max health,
 * Strength -> attack damage), forces the vanilla base values and removes obsolete or
 * suppressed modifiers. Defense and Agility are not attributes: see {@link CombatStatsEvents}.
 */
final class StatAttributes {
    // Active modifiers
    private static final UUID VIT_HEALTH_UUID = UUID.fromString("c07b7b25-0726-44c1-a20c-033100234471");
    private static final UUID STR_DAMAGE_UUID = UUID.fromString("e5743265-5be8-4d51-9ef2-5a507851d20f");

    // Modifiers of the old version: no longer added, but they must be REMOVED from players that
    // already have them saved ("permanent" modifiers end up in the player's NBT)
    private static final UUID DEF_ARMOR_UUID = UUID.fromString("9352e6f4-c276-4be4-a823-38822f77e641");
    private static final UUID DEF_TOUGHNESS_UUID = UUID.fromString("f42cb91b-e5a9-4673-9a3d-3df793cfbca5");
    private static final UUID DEF_KNOCKBACK_UUID = UUID.fromString("260f8f90-1c9f-43fb-b09e-73c35b5e7d91");
    private static final UUID AGI_SPEED_UUID = UUID.fromString("87858c42-8f19-45d6-bd0b-46823c932782");

    // Mine Mine no Mi passive (Doriki) modifiers that are suppressed
    static final UUID MMNM_PASSIVE_HEALTH_UUID = UUID.fromString("89dda1d0-be5b-4d7b-8375-bec92df55f78");
    static final UUID MMNM_PASSIVE_TOUGHNESS_UUID = UUID.fromString("18837309-bfc8-483d-8c40-44ab292e6776");

    private StatAttributes() {}

    /** Applies the stat-driven attribute modifiers to the player (server side). */
    static void apply(ServerPlayer player, PlayerStats stats) {
        // 1. Vitality -> max health (curve: PlayerStats.getHealthBonus)
        AttributeInstance healthAttr = player.getAttribute(Attributes.MAX_HEALTH);
        if (healthAttr != null) {
            // Clean vanilla base (20 HP = 10 hearts)
            if (healthAttr.getBaseValue() != PlayerStatsConfigs.BASE_MAX_HEALTH) {
                healthAttr.setBaseValue(PlayerStatsConfigs.BASE_MAX_HEALTH);
            }
            healthAttr.removeModifier(VIT_HEALTH_UUID);
            healthAttr.removeModifier(MMNM_PASSIVE_HEALTH_UUID); // Suppress the MMNM Doriki passive bonus

            double bonusHealth = stats.getHealthBonus();
            if (bonusHealth > 0) {
                healthAttr.addPermanentModifier(new AttributeModifier(VIT_HEALTH_UUID, "OP Vitality Bonus", bonusHealth, AttributeModifier.Operation.ADDITION));
            }
            if (player.getHealth() > healthAttr.getValue()) {
                player.setHealth((float) healthAttr.getValue());
            }
        }

        // 2. Strength -> physical damage (linear: PlayerStats.getDamageBonus)
        AttributeInstance attackAttr = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attackAttr != null) {
            if (attackAttr.getBaseValue() != PlayerStatsConfigs.BASE_ATTACK_DAMAGE) {
                attackAttr.setBaseValue(PlayerStatsConfigs.BASE_ATTACK_DAMAGE);
            }
            attackAttr.removeModifier(STR_DAMAGE_UUID);
            double bonusAttack = stats.getDamageBonus();
            if (bonusAttack > 0) {
                attackAttr.addPermanentModifier(new AttributeModifier(STR_DAMAGE_UUID, "OP Strength Bonus", bonusAttack, AttributeModifier.Operation.ADDITION));
            }
        }

        // 3. Defense -> percentage damage reduction, handled in CombatStatsEvents (no attribute).
        //    Clean up the old armor/toughness/knockback modifiers.
        removeIfPresent(player.getAttribute(Attributes.ARMOR), DEF_ARMOR_UUID);
        removeIfPresent(player.getAttribute(Attributes.ARMOR_TOUGHNESS), DEF_TOUGHNESS_UUID);
        removeIfPresent(player.getAttribute(Attributes.ARMOR_TOUGHNESS), MMNM_PASSIVE_TOUGHNESS_UUID); // Suppress the MMNM Doriki passive bonus
        removeIfPresent(player.getAttribute(Attributes.KNOCKBACK_RESISTANCE), DEF_KNOCKBACK_UUID);

        // 4. Agility -> dodge chance, handled in CombatStatsEvents (no attribute).
        //    Clean up the old speed bonus.
        AttributeInstance speedAttr = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) {
            if (speedAttr.getBaseValue() != PlayerStatsConfigs.BASE_MOVEMENT_SPEED) {
                speedAttr.setBaseValue(PlayerStatsConfigs.BASE_MOVEMENT_SPEED);
            }
            speedAttr.removeModifier(AGI_SPEED_UUID);
        }
    }

    private static void removeIfPresent(AttributeInstance attr, UUID uuid) {
        if (attr != null && attr.getModifier(uuid) != null) {
            attr.removeModifier(uuid);
        }
    }
}
