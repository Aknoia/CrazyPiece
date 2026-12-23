package crazypiece.haki;

import crazypiece.level.Experience;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Le forme avanzate. Provvisorio: finché non esiste lo skill tree si sbloccano da sole a un livello. Quando ci sarà, cambia
 * solo {@link #isKnown}.
 */
public enum HakiForm {
    EMISSION(HakiType.ARMAMENT, 25),
    INTERNAL_DESTRUCTION(HakiType.ARMAMENT, 35),
    FUTURE_SIGHT(HakiType.OBSERVATION, 35),
    CONQUEROR_COAT(HakiType.CONQUEROR, 45);

    private final HakiType type;
    private final int level;

    HakiForm(HakiType type, int level) {
        this.type = type;
        this.level = level;
    }

    public HakiType type() {
        return type;
    }

    public int level() {
        return level;
    }

    /** Un mob non ha livello: gli basta il tipo. */
    public boolean isKnown(LivingEntity owner) {
        return Haki.knows(owner, type) && (!(owner instanceof Player player) || Experience.of(player).level() >= level);
    }
}
