package crazypiece.combat;

import net.minecraft.world.entity.LivingEntity;

import java.util.Map;

/** Ciò che un corpo ha addosso, e quanto. Sale con le mosse e se ne va da solo; che cosa succede quando è tanto lo decide il frutto. */
public enum Clinging {
    /** Il torpore della nebbia di Magellan. */
    NUMBNESS(2),
    /** L'acqua che Crocodile ha tolto. */
    DRYNESS(6),
    /** Il muco di Trebol. */
    MUCUS(40),
    /** Quanto è affondato nella palude di Caribou. */
    SUNK(4);

    private record Amount(double much, long since) {}

    private final int ticksToLoseOne;
    private final Map<LivingEntity, Amount> bodies = PerBody.map();

    Clinging(int ticksToLoseOne) {
        this.ticksToLoseOne = ticksToLoseOne;
    }

    public double of(LivingEntity body) {
        Amount amount = bodies.get(body);
        return amount == null ? 0 : Math.max(amount.much - (double) (body.level().getGameTime() - amount.since) / ticksToLoseOne, 0);
    }

    /** @return quanto ne ha adesso */
    public double add(LivingEntity body, double more, double most) {
        double now = Math.min(of(body) + more, most);
        bodies.put(body, new Amount(now, body.level().getGameTime()));
        return now;
    }

    public void clear(LivingEntity body) {
        bodies.remove(body);
    }
}
