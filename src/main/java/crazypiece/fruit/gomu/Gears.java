package crazypiece.fruit.gomu;

import crazypiece.fruit.Form;
import crazypiece.haki.Haki;
import crazypiece.haki.HakiType;
import net.minecraft.world.entity.LivingEntity;

/** Quanto costano le marce di Rufy. */
public final class Gears {
    private static final int TICKS_BETWEEN_PAIN = 40;
    private static final float LAST_HEALTH = 4;

    /** Il corpo si consuma: Lucci lo nota al capitolo 388. Non uccide, si spegne prima. */
    public static final Form.Life SECOND = (owner, age) -> {
        if (age % TICKS_BETWEEN_PAIN != TICKS_BETWEEN_PAIN - 1) return true;
        if (owner.getHealth() <= LAST_HEALTH) return false;
        owner.setHealth(owner.getHealth() - 1);
        return true;
    };

    /** Vive dell'Armatura che indurisce i muscoli, e alla fine l'Ambizione resta esaurita, capitolo 786. */
    public static final Form.Life FOURTH = new Form.Life() {
        @Override
        public boolean goesOn(LivingEntity owner, int age) {
            return Haki.isActive(owner, HakiType.ARMAMENT);
        }

        @Override
        public void end(LivingEntity owner) {
            Haki.exhaust(owner);
        }
    };

    private Gears() {}
}
