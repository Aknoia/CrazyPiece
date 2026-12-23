package crazypiece.combat;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;

import java.util.ArrayList;
import java.util.List;

/** L'aria: chi ne ha bisogno, e dove per il momento manca. */
public final class Breath {
    private static final int LASTS = 2;

    private record Void(ServerLevel level, AABB area, long until) {}

    private static final List<Void> VOIDS = new ArrayList<>();

    private Breath() {}

    /** Non morti, creature d'acqua e chi ha bevuto la pozione non soffocano. */
    public static boolean needsAir(LivingEntity body) {
        return !body.canBreatheUnderwater() && !MobEffectUtil.hasWaterBreathing(body)
                && !(body instanceof Player player && player.getAbilities().invulnerable);
    }

    /** Da chiamare a ogni tick in cui lì manca l'aria. */
    public static void remove(ServerLevel level, AABB area) {
        long now = level.getGameTime();
        VOIDS.removeIf(empty -> empty.until < now || empty.level != level);
        VOIDS.add(new Void(level, area, now + LASTS));
    }

    /** Vero dove nessuna fiamma può bruciare. */
    public static boolean isMissing(ServerLevel level, AABB area) {
        long now = level.getGameTime();
        for (Void empty : VOIDS) {
            if (empty.level == level && empty.until >= now && empty.area.intersects(area)) return true;
        }
        return false;
    }
}
