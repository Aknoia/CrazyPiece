package com.aknoia.crazypiece.faction;

import java.util.Map;
import java.util.WeakHashMap;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.faction.FactionTargets.Side;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * NPCs of the same side ({@link FactionTargets#classify}) that come from DIFFERENT mods do not
 * fight each other: a MinePiece Marine and a Mine Mine no Mi Marine are allies, and so are pirates
 * (and revolutionaries) of two mods. Pairs from the same mod are left to that mod's own rules, and
 * Marines still fight pirates.
 * <p>
 * Three layers, because each mod picks targets differently:
 * <ul>
 * <li>target search: {@code mixin.vanilla.TargetingConditionsMixin} hides allies from
 * {@code NearestAttackableTargetGoal} / {@code HurtByTargetGoal}, so the goal moves on to a real
 * enemy instead of picking the nearest ally again and again;</li>
 * <li>{@link LivingChangeTargetEvent}: any other {@code setTarget} (MCreator procedures, alerts)
 * to an ally is cancelled;</li>
 * <li>{@link LivingAttackEvent}: hits, projectiles and area attacks between allies do nothing, so
 * no retaliation starts.</li>
 * </ul>
 * Mobs that already have an ally as target (old saves) drop it on their next check.
 */
@Mod.EventBusSubscriber(modid = CrazyPiece.MODID)
public final class NpcFactionTruce {
    /** How long (in ticks of the entity) a computed side is reused. */
    private static final int SIDE_CACHE_TICKS = 100;
    /** How often (in ticks) a mob checks that its current target is not an ally. */
    private static final int TARGET_CHECK_INTERVAL = 20;

    private record CachedSide(Side side, int expiresAt) {}

    /** Server thread only: sides are looked up very often by the target search. */
    private static final Map<LivingEntity, CachedSide> SIDES = new WeakHashMap<>();

    private NpcFactionTruce() {}

    /**
     * Whether {@code attacker} and {@code target} are two non-player entities of different mods
     * (entity type namespace) on the same side. Server side only; false on the client.
     */
    public static boolean isCrossModAlly(Entity attacker, Entity target) {
        if (!(attacker instanceof LivingEntity a) || !(target instanceof LivingEntity t)) return false;
        if (a == t || a instanceof Player || t instanceof Player) return false;
        if (a.level().isClientSide()) return false;
        if (sameNamespace(a.getType(), t.getType())) return false;
        Side side = sideOf(a);
        return side != Side.NONE && side == sideOf(t);
    }

    private static boolean sameNamespace(EntityType<?> first, EntityType<?> second) {
        if (first == second) return true;
        ResourceLocation a = EntityType.getKey(first);
        ResourceLocation b = EntityType.getKey(second);
        return a.getNamespace().equals(b.getNamespace());
    }

    private static Side sideOf(LivingEntity entity) {
        CachedSide cached = SIDES.get(entity);
        int now = entity.tickCount;
        if (cached != null && now < cached.expiresAt() && now >= cached.expiresAt() - SIDE_CACHE_TICKS) {
            return cached.side();
        }
        Side side = FactionTargets.classify(entity);
        SIDES.put(entity, new CachedSide(side, now + SIDE_CACHE_TICKS));
        return side;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onChangeTarget(LivingChangeTargetEvent event) {
        if (isCrossModAlly(event.getEntity(), event.getNewTarget())) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onAttack(LivingAttackEvent event) {
        // getEntity() of the source is the owner for projectiles and the caster for abilities
        if (isCrossModAlly(event.getSource().getEntity(), event.getEntity())) event.setCanceled(true);
    }

    /** Clears an ally kept as target (set before this truce existed, or by a path we do not see). */
    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || mob.tickCount % TARGET_CHECK_INTERVAL != 0) return;
        LivingEntity target = mob.getTarget();
        if (target != null && isCrossModAlly(mob, target)) {
            mob.setTarget(null);
            if (mob.getLastHurtByMob() == target) mob.setLastHurtByMob(null);
        }
    }
}
