package com.aknoia.crazypiece.stats;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.mmnm.MmnmAbilities;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Keeps other mods' stat boosts from stacking with CrazyPiece stats: blocks "infinite" Health
 * Boost / Resistance / Strength effects (e.g. the ones MinePiece commands give), the Speed / Jump
 * Boost / Haste / Night Vision given by other mods, and restores the vanilla attribute base values other mods
 * may force.
 */
@Mod.EventBusSubscriber(modid = CrazyPiece.MODID)
public final class PassiveBuffLimiter {

    /** From this level on Jump Boost keeps the player from jumping: mods use it to hold players still. */
    private static final int JUMP_LOCK_AMPLIFIER = 128;

    private PassiveBuffLimiter() {}

    /**
     * Blocks the buffs at the source, so the effect never reaches the player
     * (no recalculation, no add/remove ping-pong).
     */
    @SubscribeEvent
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (event.getEntity() instanceof Player player) {
            MobEffectInstance inst = event.getEffectInstance();
            if (inst != null && isBlocked(player, inst)) {
                event.setResult(Event.Result.DENY);
            }
        }
    }

    /**
     * Removes the blocked buffs that got through anyway and restores the vanilla base
     * values. Called periodically from {@link StatsSyncHandler}.
     */
    static void neutralizePassiveBuffs(ServerPlayer player) {
        // Remove the buffs from other mods (e.g. MinePiece)
        removeIfBlocked(player, MobEffects.HEALTH_BOOST);
        removeIfBlocked(player, MobEffects.DAMAGE_RESISTANCE);
        removeIfBlocked(player, MobEffects.DAMAGE_BOOST);
        removeIfBlocked(player, MobEffects.MOVEMENT_SPEED);
        removeIfBlocked(player, MobEffects.JUMP);
        removeIfBlocked(player, MobEffects.DIG_SPEED);
        removeIfBlocked(player, MobEffects.NIGHT_VISION);

        // Restore the vanilla base values in case TPP or other mods forced them
        AttributeInstance maxHp = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHp != null) {
            if (maxHp.getBaseValue() != PlayerStatsConfigs.BASE_MAX_HEALTH) {
                maxHp.setBaseValue(PlayerStatsConfigs.BASE_MAX_HEALTH);
            }
            if (maxHp.getModifier(StatAttributes.MMNM_PASSIVE_HEALTH_UUID) != null) {
                maxHp.removeModifier(StatAttributes.MMNM_PASSIVE_HEALTH_UUID);
            }
        }

        AttributeInstance spd = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (spd != null && spd.getBaseValue() != PlayerStatsConfigs.BASE_MOVEMENT_SPEED) {
            spd.setBaseValue(PlayerStatsConfigs.BASE_MOVEMENT_SPEED);
        }

        AttributeInstance atk = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (atk != null && atk.getBaseValue() != PlayerStatsConfigs.BASE_ATTACK_DAMAGE) {
            atk.setBaseValue(PlayerStatsConfigs.BASE_ATTACK_DAMAGE);
        }

        AttributeInstance tough = player.getAttribute(Attributes.ARMOR_TOUGHNESS);
        if (tough != null && tough.getModifier(StatAttributes.MMNM_PASSIVE_TOUGHNESS_UUID) != null) {
            tough.removeModifier(StatAttributes.MMNM_PASSIVE_TOUGHNESS_UUID);
        }
    }

    /** True for infinite or longer-than-threshold effects. */
    private static boolean isPersistent(MobEffectInstance inst) {
        return inst.isInfiniteDuration()
                || inst.getDuration() == -1
                || inst.getDuration() > PlayerStatsConfigs.PERSISTENT_EFFECT_THRESHOLD_TICKS;
    }

    /**
     * Health Boost, Resistance and Strength are blocked when (practically) infinite. Speed, Jump
     * Boost, Haste and Night Vision also when their particles are hidden: the other mods give them for a few
     * ticks at a time and renew them, always hidden, while potions and beacons show them.
     * Night Vision stays for the players with a Mine Mine no Mi passive that gives it.
     */
    private static boolean isBlocked(Player player, MobEffectInstance inst) {
        MobEffect effect = inst.getEffect();
        if (effect == MobEffects.HEALTH_BOOST
                || effect == MobEffects.DAMAGE_RESISTANCE
                || effect == MobEffects.DAMAGE_BOOST) {
            return isPersistent(inst);
        }
        if (effect == MobEffects.JUMP && inst.getAmplifier() >= JUMP_LOCK_AMPLIFIER) return false;
        if (effect == MobEffects.MOVEMENT_SPEED
                || effect == MobEffects.JUMP
                || effect == MobEffects.DIG_SPEED) {
            return !inst.isVisible() || isPersistent(inst);
        }
        if (effect == MobEffects.NIGHT_VISION) {
            if (isPersistent(inst)) return true;
            return !inst.isVisible()
                    && !(Mods.isLoaded(Mods.MINE_MINE_NO_MI) && MmnmAbilities.hasNightVisionPassive(player));
        }
        return false;
    }

    private static void removeIfBlocked(ServerPlayer player, MobEffect effect) {
        MobEffectInstance inst = player.getEffect(effect);
        if (inst != null && isBlocked(player, inst)) {
            player.removeEffect(effect);
        }
    }
}
