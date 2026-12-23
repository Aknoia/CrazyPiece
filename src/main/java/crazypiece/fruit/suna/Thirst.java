package crazypiece.fruit.suna;

import crazypiece.combat.Blows;
import crazypiece.combat.Clinging;
import net.minecraft.core.component.DataComponents;
import crazypiece.fruit.DevilFruit;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import crazypiece.combat.PerBody;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.UseAnim;

import java.util.Map;

/** Quanto un corpo è secco, a gradini, e quanto è bagnato Crocodile. Bere o bagnarsi annulla il lavoro. */
public final class Thirst {
    static final int MOST = 100;
    private static final int STILL_WET = 100, SPLASHED = 200;
    private static final double SPLASH = 4;
    private static final Map<LivingEntity, Long> WET_UNTIL = PerBody.map();

    private Thirst() {}

    static void register(IEventBus gameBus) {
        gameBus.addListener((PlayerTickEvent.Post event) -> {
            Player player = event.getEntity();
            if (!player.level().isClientSide && player.isInWaterRainOrBubble() && DevilFruit.of(player) == DevilFruit.SUNA) wet(player, STILL_WET);
        });
        gameBus.addListener((LivingEntityUseItemEvent.Finish event) -> {
            var how = event.getItem().getUseAnimation();
            if (how == UseAnim.DRINK) Clinging.DRYNESS.clear(event.getEntity());
        });
        gameBus.addListener((ProjectileImpactEvent event) -> {
            if (event.getProjectile().level().isClientSide || !(event.getProjectile() instanceof ThrownPotion potion)
                    || !potion.getItem().getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(Potions.WATER)) return;
            for (LivingEntity body : potion.level().getEntitiesOfClass(LivingEntity.class, potion.getBoundingBox().inflate(SPLASH))) wet(body, SPLASHED);
        });
    }

    public static void wet(LivingEntity body, int ticks) {
        long until = body.level().getGameTime() + ticks;
        WET_UNTIL.merge(body, until, Math::max);
        Clinging.DRYNESS.clear(body);
    }

    static boolean isWet(LivingEntity body) {
        return body.isInWaterRainOrBubble() || body.level().getGameTime() < WET_UNTIL.getOrDefault(body, 0L);
    }

    /** Chi è bagnato non si secca, e un Crocodile bagnato non secca nessuno. */
    static void dry(LivingEntity caster, LivingEntity victim, double much) {
        if (isWet(caster) || isWet(victim)) return;
        double dry = Clinging.DRYNESS.add(victim, much, MOST);
        if (dry < 30) return;
        int ticks = 60;
        victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, dry < 60 ? 0 : dry < 90 ? 1 : 2, false, false));
        if (dry >= 60) victim.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, ticks, 0, false, false));
        if (dry >= 90) victim.addEffect(new MobEffectInstance(MobEffects.HUNGER, ticks, 2, false, false));
        Blows.burst(victim, SunaFx.PARCHED, null, (float) (dry / MOST));
    }

    /** Chi è già secco si rompe più facilmente. */
    static float worse(LivingEntity victim, float damage) {
        return (float) (damage * (1 + 0.5 * Clinging.DRYNESS.of(victim) / MOST));
    }
}
