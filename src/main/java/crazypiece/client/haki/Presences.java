package crazypiece.client.haki;

import crazypiece.haki.Observation;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;

/** Ciò che la Percezione fa sentire al proprio giocatore. */
public final class Presences {
    private static final int CALM = 0xBFD8FF;
    private static final int HOSTILE = 0xFF3B30;

    private Presences() {}

    public static boolean isSensed(Entity entity) {
        var player = Minecraft.getInstance().player;
        if (player == null || entity == player || !(entity instanceof LivingEntity living) || !living.isAlive()
                || entity instanceof ArmorStand || entity.isSpectator()) return false;
        double range = Observation.range(player);
        return range > 0 && entity.distanceToSqr(player) <= range * range;
    }

    /** Ogni attacco porta con sé un'intenzione, spiega Rayleigh nel ricordo del capitolo 894. */
    public static int color(Entity entity) {
        return entity instanceof Mob mob && mob.isAggressive() ? HOSTILE : CALM;
    }
}
