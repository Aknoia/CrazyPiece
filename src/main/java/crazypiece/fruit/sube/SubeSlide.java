package crazypiece.fruit.sube;

import net.minecraft.world.entity.ai.attributes.Attributes;
import crazypiece.combat.Blows;
import net.minecraft.world.entity.EquipmentSlot;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.combat.Helpless;
import crazypiece.combat.Hits;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import crazypiece.combat.PerBody;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.Map;

/** La pelle senza attrito: le discese accelerano, le salite frenano, le curve sono larghe e nessuno la ferma. */
public final class SubeSlide implements Form.Life {
    public static final SubeSlide LIFE = new SubeSlide();
    private static final double START = 0.42;
    /** Dove arriva spingendosi in piano. Oltre ci porta solo una discesa. */
    private static final double PUSHED = 0.4;
    private static final double PUSH = 0.022;
    private static final double MAX = 1.25;
    /** Quanta velocità al quadrato rende un blocco di discesa. */
    private static final double SLOPE = 0.085;
    /** Sotto questa velocità non travolge nessuno. */
    private static final double HARMLESS = 0.2;
    private static final double CRASH = 0.6;
    private static final int TICKS_BETWEEN_HITS = 10;

    private static final Map<LivingEntity, Double> SPEED = PerBody.map();
    private static final Map<LivingEntity, Map<LivingEntity, Integer>> HIT = PerBody.map();

    private SubeSlide() {}

    static boolean isSliding(Form form) {
        return form == Form.SUBE_SLIDE || form == Form.SUBE_COAST;
    }

    static boolean isBarefoot(LivingEntity caster) {
        return caster.getItemBySlot(EquipmentSlot.FEET).isEmpty();
    }

    static void start(LivingEntity caster) {
        SPEED.remove(caster);
        HIT.remove(caster);
        Forms.set(caster, Form.SUBE_SLIDE);
        Vec3 way = Blows.ahead(caster).scale(START);
        caster.setDeltaMovement(way.x, caster.getDeltaMovement().y, way.z);
        caster.hurtMarked = true;
    }

    /** Il tick di movimento, sul client di chi scivola. */
    static void travel(Player who, Vec3 wish) {
        Vec3 speed = who.getDeltaMovement();
        Vec3 flat = speed.multiply(1, 0, 1);
        double before = flat.length();
        if (Forms.of(who) == Form.SUBE_SLIDE) {
            flat = flat.add(wish.scale(PUSH + before * 0.035));
            double limit = Math.max(before, PUSHED);
            if (flat.length() > limit) flat = flat.normalize().scale(limit);
        }
        double height = who.getY();
        who.setDeltaMovement(flat.x, speed.y, flat.z);
        who.move(MoverType.SELF, who.getDeltaMovement());
        Vec3 after = who.getDeltaMovement();
        double down = height - who.getY();
        double left = after.horizontalDistance();
        // Un salto da un dirupo non è una discesa: conta solo il terreno che la porta.
        double energy = left * left + (who.fallDistance < 2.5f || down < 0 ? down * SLOPE : 0);
        double next = energy <= 0 ? 0 : Math.min(Math.sqrt(energy), MAX) * 0.998;
        Vec3 way = left < 1.0E-4 ? Vec3.ZERO : after.multiply(1, 0, 1).scale(next / left);
        who.setDeltaMovement(way.x, (after.y - 0.08) * 0.98, way.z);
    }

    @Override
    public boolean goesOn(LivingEntity owner, int age) {
        if (Helpless.is(owner)) return false;
        if (!isBarefoot(owner)) {
            Blows.tell(owner, "sube.needs_bare_feet");
            return false;
        }
        double speed = owner.getKnownMovement().horizontalDistance(), before = SPEED.getOrDefault(owner, 0d);
        SPEED.put(owner, speed);
        if (before > CRASH && speed < before * 0.2) {
            owner.hurt(owner.damageSources().flyIntoWall(), (float) (before - 0.35) * 8);
            Blows.onGround(owner, SubeFx.CRASH, 1);
        }
        if (speed > HARMLESS) runOver(owner, speed);
        return true;
    }

    private static void runOver(LivingEntity owner, double speed) {
        var hit = HIT.computeIfAbsent(owner, body -> PerBody.map());
        Vec3 way = owner.getKnownMovement().multiply(1, 0, 1).normalize();
        double weapon = Math.max(owner.getAttributeValue(Attributes.ATTACK_DAMAGE) - 1, 0);
        for (LivingEntity victim : Hits.targets(owner, owner.getBoundingBox().inflate(0.45, 0, 0.45).expandTowards(way.scale(speed)))) {
            if (owner.tickCount - hit.getOrDefault(victim, -TICKS_BETWEEN_HITS) < TICKS_BETWEEN_HITS) continue;
            hit.put(victim, owner.tickCount);
            if (!Blows.hurt(owner, victim, SubeMoves.DAMAGE, (float) (3 + speed * 9 + weapon * Math.min(speed, 1)))) continue;
            Hits.push(victim, way.scale(0.5 + speed).add(0, 0.3 + speed * 0.2, 0));
            Blows.burstAt(owner, SubeFx.RUN_OVER, Blows.centerOf(victim), 1);
        }
    }
}
