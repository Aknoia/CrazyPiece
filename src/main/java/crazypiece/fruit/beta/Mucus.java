package crazypiece.fruit.beta;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.decoration.ArmorStand;
import crazypiece.combat.Blows;
import crazypiece.combat.BodyTrait;
import crazypiece.combat.Clinging;
import crazypiece.fruit.DevilFruit;
import crazypiece.combat.Heat;
import crazypiece.combat.Hits;
import net.minecraft.world.entity.LivingEntity;
import crazypiece.combat.Ongoing;
import crazypiece.combat.PerBody;
import net.neoforged.neoforge.common.Tags;
import net.minecraft.world.phys.Vec3;
import crazypiece.combat.Zone;

import java.util.List;
import java.util.Map;

/**
 * Il muco di Trebol, ovunque sia finito: addosso a qualcuno, in una chiazza per terra o teso in un filo. Resta lì e aspetta una scintilla,
 * di chiunque. Quando prende fuoco scoppia in proporzione a quanto ce n'era.
 */
final class Mucus {
    /** Oltre questo resta inchiodato, oltre il massimo non se ne attacca altro. */
    static final double PINS_AT = 8, MOST = 10;
    private static final double REACH_OF_FLAME = 26;
    /** Lo scoppio di cento grumi si vede con pochi effetti: gli altri feriscono e basta. */
    private static final int MOST_FLASHES = 8;
    private static final int TICKS_BETWEEN_LOOKS = 10;
    /** Chi è invischiato, e di chi è il muco. */
    private static final Map<LivingEntity, LivingEntity> STUCK = PerBody.map();

    private Mucus() {}

    static void stick(LivingEntity owner, LivingEntity victim, double much) {
        if (BodyTrait.SLIPPERY.isOf(victim) || victim instanceof ArmorStand || DevilFruit.of(victim) == DevilFruit.BETA) return;
        Clinging.MUCUS.add(victim, much, MOST);
        if (STUCK.put(victim, owner) == null) Ongoing.start(age -> cling(victim, age));
    }

    private static boolean cling(LivingEntity victim, int age) {
        double much = Clinging.MUCUS.of(victim);
        if (!victim.isAlive() || much <= 0) {
            STUCK.remove(victim);
            return true;
        }
        if (victim.isOnFire() || Heat.isHot(Hits.level(victim), victim.getBoundingBox())) {
            burst(victim, true);
            return true;
        }
        if (much >= PINS_AT && !victim.getType().is(Tags.EntityTypes.BOSSES)) Blows.pin(victim, 4);
        else Blows.slow(victim, 4, (int) (much / 3));
        if (age % TICKS_BETWEEN_LOOKS == 0) Blows.burst(victim, BetaFx.STUCK, null, (float) (much / MOST));
        return false;
    }

    /** Tutto il muco addosso a uno scoppia insieme. */
    private static void burst(LivingEntity victim, boolean seen) {
        LivingEntity owner = STUCK.remove(victim);
        float much = (float) Clinging.MUCUS.of(victim);
        Clinging.MUCUS.clear(victim);
        if (owner != null) explode(owner, Blows.centerOf(victim), 1.5 + much * 0.15, 4 + much * 1.6f, seen);
    }

    /** Uno scoppio è anche una fiamma: accende il gas, la cera e il muco che ha vicino. */
    static void explode(LivingEntity owner, Vec3 center, double radius, float damage, boolean seen) {
        Heat.spark(Hits.level(owner), AABB.ofSize(center, 0, 0, 0).inflate(radius * 0.7));
        if (seen) Blows.burstAt(owner, BetaFx.BLAST, center, (float) radius / 3);
        Blows.blast(owner, center, radius, BetaMoves.BLAST, damage, 0.6, 0.35);
    }

    /** L'accendino, capitolo 782: scoppia tutto il suo muco, compreso quello che ha addosso. */
    static void ignite(LivingEntity owner) {
        int flashes = 0;
        for (Puddle puddle : Zone.touching(Puddle.class, Hits.level(owner), owner.getBoundingBox().inflate(REACH_OF_FLAME))) {
            if (puddle.isOf(owner)) puddle.burst(flashes++ < MOST_FLASHES);
        }
        for (var stuck : List.copyOf(STUCK.entrySet())) {
            LivingEntity victim = stuck.getKey();
            if (stuck.getValue() == owner && victim.level() == owner.level() && victim.distanceTo(owner) < REACH_OF_FLAME) burst(victim, flashes++ < MOST_FLASHES);
        }
        Strand.burnOf(owner);
        BetaBody.burst(owner);
    }

    /** Una chiazza per terra. I grumi che cadono vicini si uniscono, così non ce ne sono mai cento da disegnare. */
    static void spill(LivingEntity owner, Vec3 near) {
        for (Puddle puddle : Zone.touching(Puddle.class, Hits.level(owner), AABB.ofSize(near, 0, 0, 0).inflate(1))) {
            if (puddle.isOf(owner)) {
                puddle.grow();
                return;
            }
        }
        new Puddle(owner, near).open();
    }

    private static final class Puddle extends Zone {
        private static final double WIDEST = 3;
        private int globs = 1;

        private Puddle(LivingEntity owner, Vec3 center) {
            super(owner, center.add(0, 0.06, 0), 1.1, 400, BetaFx.PUDDLE);
        }

        private boolean isOf(LivingEntity body) {
            return owner == body;
        }

        private void grow() {
            globs++;
            radius = Math.min(radius + 0.15, WIDEST);
        }

        private void burst(boolean seen) {
            close();
            explode(owner, center.add(0, 0.4, 0), radius + 1.2, 4 + Math.min(globs, 12), seen);
        }

        @Override
        protected boolean contains(LivingEntity body) {
            double x = body.getX() - center.x, z = body.getZ() - center.z;
            return x * x + z * z <= radius * radius && Math.abs(body.getY() - center.y) < 0.8;
        }

        @Override
        protected void pass(int age) {
            if (age > 2 && Heat.isHot(level, area().deflate(0, radius * 0.7, 0))) burst(true);
        }

        @Override
        protected void touch(LivingEntity body, int age) {
            if (body.isOnFire()) burst(true);
            else if (body != owner && age % 10 == 0) stick(owner, body, 0.8);
        }
    }
}
