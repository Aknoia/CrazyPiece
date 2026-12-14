package com.aknoia.crazypiece.stats;

import com.aknoia.crazypiece.CrazyPiece;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Combat side of the stats: Agility dodge (on attack) and Defense damage reduction (on hurt).
 * Also reports combat activity to {@link OutOfCombatRegen}. Vitality and Strength are attribute
 * modifiers applied by {@link StatAttributes}.
 */
@Mod.EventBusSubscriber(modid = CrazyPiece.MODID)
public final class CombatStatsEvents {

    private CombatStatsEvents() {}

    /** AGILITY: the dodge is decided BEFORE the damage, cancelling the event. Only damage caused by an entity. */
    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        DamageSource src = event.getSource();
        if (src.getEntity() instanceof ServerPlayer attacker) {
            OutOfCombatRegen.markCombat(attacker);
        }
        if (!(event.getEntity() instanceof ServerPlayer victim)) return;
        if (src.getEntity() != null) {
            OutOfCombatRegen.markCombat(victim);
        }
        if (src.getEntity() == null || src.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;

        PlayerStatsProvider.get(victim).ifPresent(stats -> {
            if (victim.getRandom().nextDouble() < stats.getDodgeChance()) {
                event.setCanceled(true);
                victim.displayClientMessage(
                        Component.translatable("message.crazypiece.stats.dodged").withStyle(ChatFormatting.AQUA), true);
            }
        });
    }

    /** DEFENSE: percentage reduction, applied before vanilla armor (so it stacks with it). */
    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        DamageSource src = event.getSource();
        if (src.getEntity() instanceof ServerPlayer attacker) {
            OutOfCombatRegen.markCombat(attacker);
        }
        if (!(event.getEntity() instanceof ServerPlayer victim)) return;
        OutOfCombatRegen.markCombat(victim);

        if (src.is(DamageTypeTags.BYPASSES_ARMOR) || src.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;

        PlayerStatsProvider.get(victim).ifPresent(stats -> {
            double reduction = PlayerStats.damageReduction(stats.getDefense());
            event.setAmount((float) (event.getAmount() * (1.0 - reduction)));
        });
    }
}
