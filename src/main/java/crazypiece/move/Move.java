package crazypiece.move;

import crazypiece.fx.FxCue;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

/** Una mossa, di qualunque origine. Decide i suoi tempi; quando parte e quando finisce lo gestisce {@link MoveUse}. */
public abstract class Move {
    private final String name;
    private final int cooldown;
    private final @Nullable FxCue holdCue;
    private final int windup;

    /**
     * @param name     nome in minuscolo, unico in tutta la mod: la riconosce in rete, nei salvataggi e nelle traduzioni
     * @param cooldown tick di ricarica dopo l'uso
     * @param holdCue  effetto acceso mentre il tasto è premuto, se c'è
     * @param windup   tick per arrivare alla carica piena o all'inizio della mossa continua
     */
    private Move(String name, int cooldown, @Nullable FxCue holdCue, int windup) {
        this.name = name;
        this.cooldown = cooldown;
        this.holdCue = holdCue;
        this.windup = windup;
    }

    public final String name() {
        return name;
    }

    /** Tick di ricarica dopo l'uso. */
    public final int cooldown() {
        return cooldown;
    }

    final @Nullable FxCue holdCue() {
        return holdCue;
    }

    /** Vero se è questa la mossa che tiene acceso quell'effetto. */
    public final boolean isHeldWith(ResourceLocation cue) {
        return holdCue != null && holdCue.id().equals(cue);
    }

    /** Tick per arrivare alla carica piena o all'inizio della mossa continua. */
    public final int windup() {
        return windup;
    }

    /** Parte appena si preme il tasto. */
    public abstract static class Quick extends Move {
        protected Quick(String name, int cooldown) {
            super(name, cooldown, null, 0);
        }

        protected abstract void cast(LivingEntity caster);
    }

    /** Si carica tenendo premuto e parte al rilascio. */
    public abstract static class Charged extends Move {
        protected Charged(String name, int cooldown, FxCue holdCue, int fullCharge) {
            super(name, cooldown, holdCue, fullCharge);
        }

        /** @param charge da 0, un tocco, a 1, carica piena */
        protected abstract void cast(LivingEntity caster, float charge);
    }

    /** Dura finché il tasto è premuto, fino a un massimo. */
    public abstract static class Sustained extends Move {
        private final int maxTicks;

        protected Sustained(String name, int cooldown, FxCue holdCue, int windup, int maxTicks) {
            super(name, cooldown, holdCue, windup);
            this.maxTicks = maxTicks;
        }

        public final int maxTicks() {
            return maxTicks;
        }

        /** @param tick conta da 0, dopo la preparazione */
        protected abstract void sustain(LivingEntity caster, int tick);
    }
}
