package crazypiece.combat;

import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Ciò che un corpo ha di strano e che le mosse degli altri devono sapere. Ogni frutto dichiara il proprio: così chi afferra o
 * spinge non deve conoscere nessun frutto.
 */
public enum BodyTrait {
    /** Niente presa: mani, denti e code scivolano via. */
    SLIPPERY,
    /** Gonfio come un pallone: ciò che lo avvolge salta via. */
    SWOLLEN,
    /** A mani nude taglia. */
    SHARP_HANDED,
    /** Pesa quasi niente: ogni spinta vale il triplo. */
    LIGHT;

    public static final double LIGHT_PUSH = 3;

    private final List<Predicate<LivingEntity>> owners = new ArrayList<>();

    public void declare(Predicate<LivingEntity> owner) {
        owners.add(owner);
    }

    public boolean isOf(LivingEntity body) {
        for (var owner : owners) {
            if (owner.test(body)) return true;
        }
        return false;
    }
}
