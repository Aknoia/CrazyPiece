package crazypiece.combat;

import crazypiece.CrazyPiece;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import org.jetbrains.annotations.Nullable;
import net.minecraft.core.registries.Registries;

/** Vista corta: la foschia di una tormenta o della sabbia. Lo schermo non diventa mai pieno di un colore, chi è vicino si vede. */
public final class Haze extends MobEffect {
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, CrazyPiece.ID);
    public static final DeferredHolder<MobEffect, Haze> SNOW = EFFECTS.register("snow_haze", () -> new Haze(0xB9C6D6));
    public static final DeferredHolder<MobEffect, Haze> SAND = EFFECTS.register("sand_haze", () -> new Haze(0xC9A566));
    public static final DeferredHolder<MobEffect, Haze> MUD = EFFECTS.register("mud_haze", () -> new Haze(0x2A2016));

    private Haze(int color) {
        super(MobEffectCategory.HARMFUL, color);
    }

    public static void register(IEventBus modBus) {
        EFFECTS.register(modBus);
    }

    /** Da ripetere finché ci sta dentro. */
    public static void over(LivingEntity victim, DeferredHolder<MobEffect, Haze> haze) {
        victim.addEffect(new MobEffectInstance(haze, 30, 0, false, false, false));
        if (victim instanceof Mob mob && mob.getTarget() != null && mob.distanceTo(mob.getTarget()) > 3) mob.setTarget(null);
    }

    /** La foschia che quel corpo ha davanti agli occhi, se c'è. */
    public static @Nullable MobEffectInstance of(LivingEntity who) {
        for (MobEffectInstance active : who.getActiveEffects()) {
            if (active.getEffect().value() instanceof Haze) return active;
        }
        return null;
    }
}
