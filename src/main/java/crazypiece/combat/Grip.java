package crazypiece.combat;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.Tags;

import java.util.Map;

/**
 * Tenere fermo qualcuno. Come ci si libera lo decide chi afferra; qui ci sono le regole uguali per tutti: i boss no, chi scivola no, e
 * un giocatore resta preso la metà del tempo e poi per un po' non lo si può riprendere.
 */
public final class Grip {
    private static final int PLAYER_SHARE = 2;
    private static final int PLAYER_PAUSE = 80;
    private static final Map<LivingEntity, Long> SAFE_UNTIL = PerBody.map();
    private static final Map<LivingEntity, Grip> HELD = PerBody.map();

    private boolean free;

    private Grip() {}

    @FunctionalInterface
    public interface Rule {
        /** @return falso per lasciarlo andare */
        boolean holds(LivingEntity victim, int age);
    }

    /** @return falso se non lo si può prendere */
    public static boolean take(LivingEntity caster, LivingEntity victim, int ticks, Rule rule) {
        long now = victim.level().getGameTime();
        if (victim.getType().is(Tags.EntityTypes.BOSSES) || HELD.containsKey(victim) || now < SAFE_UNTIL.getOrDefault(victim, 0L)
                || !Blows.canHold(caster, victim)) return false;
        var grip = new Grip();
        HELD.put(victim, grip);
        int longest = victim instanceof Player ? ticks / PLAYER_SHARE : ticks;
        Ongoing.start(age -> {
            if (!grip.free && age < longest && caster.isAlive() && victim.isAlive() && caster.level() == victim.level() && rule.holds(victim, age)) {
                Blows.pin(victim, 4);
                return false;
            }
            HELD.remove(victim, grip);
            if (victim instanceof Player) SAFE_UNTIL.put(victim, victim.level().getGameTime() + PLAYER_PAUSE);
            return true;
        });
        return true;
    }

    public static boolean isHeld(LivingEntity victim) {
        return HELD.containsKey(victim);
    }

    public static void free(LivingEntity victim) {
        Grip grip = HELD.get(victim);
        if (grip != null) grip.free = true;
    }
}
