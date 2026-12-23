package crazypiece.fruit.bara;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.ai.attributes.Attributes;
import crazypiece.combat.Blows;
import crazypiece.combat.Hits;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import crazypiece.combat.PerBody;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import crazypiece.combat.Wound;

import java.util.Comparator;
import java.util.Map;

/** La mano che vola: va, colpisce il primo che trova, torna. Uno scudo la ferma, e da lì Buggy può farla ripartire. */
final class BaraHand implements BaraPiece.Errand {
    private enum State { OUT, STOPPED, GRIPPING, BACK }

    private static final double OUT_SPEED = 1.7;
    private static final double CRAWL_SPEED = 1.1;
    private static final double BACK_SPEED = 2.2;
    private static final int STOPPED = 20;
    private static final int GRIP = 60;
    private static final int GRIP_ON_PLAYERS = 30;
    /** Una mano colpita non serve a niente per tre secondi. */
    private static final int NUMB = 60;
    private static final Map<LivingEntity, Integer> NUMB_UNTIL = PerBody.map();

    /** Corre a terra e afferra, invece di colpire. */
    private final boolean crawls;
    private boolean passesShields;
    private State state = State.OUT;
    private Vec3 target;
    private int since;
    private @Nullable LivingEntity gripped;

    BaraHand(Vec3 target, boolean crawls) {
        this.target = target;
        this.crawls = crawls;
    }

    static boolean isNumb(LivingEntity owner) {
        return owner.tickCount < NUMB_UNTIL.getOrDefault(owner, 0);
    }

    static Vec3 shoulder(LivingEntity owner) {
        return owner.position().add(0, owner.getBbHeight() * 0.7, 0).add(Blows.ahead(owner).yRot(-Mth.HALF_PI).scale(0.35));
    }

    boolean canGoAgain() {
        return state == State.OUT || state == State.STOPPED;
    }

    void goAgain(Vec3 to) {
        target = to;
        passesShields = true;
        enter(State.OUT);
    }

    private void enter(State next) {
        state = next;
        since = 0;
    }

    @Override
    public boolean tick(BaraPiece hand, LivingEntity owner) {
        since++;
        switch (state) {
            case OUT -> {
                Vec3 from = hand.position();
                boolean arrived = hand.fly(target, crawls ? CRAWL_SPEED : OUT_SPEED);
                LivingEntity victim = met(hand, owner, from);
                if (victim != null) touch(hand, owner, victim, from);
                else if (arrived || hand.isTooFar(owner)) enter(State.BACK);
            }
            case STOPPED -> {
                if (since > STOPPED) enter(State.BACK);
            }
            case GRIPPING -> {
                if (gripped == null || !gripped.isAlive() || gripped.level() != owner.level() || hand.isTooFar(owner)
                        || since > (gripped instanceof Player ? GRIP_ON_PLAYERS : GRIP)) {
                    letGo();
                } else {
                    Blows.pin(gripped, 4);
                    hand.setPos(gripped.position().add(0, 0.25, 0));
                }
            }
            case BACK -> {
                if (hand.fly(shoulder(owner), BACK_SPEED)) {
                    Blows.burst(owner, BaraFx.SNAP, null, 1);
                    return true;
                }
            }
        }
        return false;
    }

    private void letGo() {
        if (gripped != null) gripped.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        gripped = null;
        enter(State.BACK);
    }

    private static @Nullable LivingEntity met(BaraPiece hand, LivingEntity owner, Vec3 from) {
        AABB path = new AABB(from, hand.position()).inflate(0.45);
        return Hits.targets(owner, path).stream().filter(victim -> victim.getBoundingBox().inflate(0.35).contains(from)
                        || victim.getBoundingBox().inflate(0.35).clip(from, hand.position()).isPresent()
                        || victim.getBoundingBox().inflate(0.35).contains(hand.position()))
                .min(Comparator.comparingDouble(victim -> victim.distanceToSqr(from))).orElse(null);
    }

    private void touch(BaraPiece hand, LivingEntity owner, LivingEntity victim, Vec3 from) {
        if (!passesShields && !crawls && Blows.isGuarding(victim, from)) {
            Blows.burstAt(owner, BaraFx.PARRIED, hand.position(), 1);
            enter(State.STOPPED);
            return;
        }
        ItemStack weapon = owner.getMainHandItem();
        boolean armed = Wound.isBladed(weapon);
        // Senza lame è il Bara Bara Panchi, capitolo 9: fa meno male ed è un pugno.
        float damage = armed ? 3 + (float) owner.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.8f : 4.5f;
        if (passesShields) victim.stopUsingItem();
        boolean felt = Blows.hurt(owner, victim, armed ? BaraMoves.DAMAGE : BaraMoves.FIST, crawls ? 2 : damage);
        Blows.burstAt(owner, BaraFx.HAND_HIT, hand.position(), armed ? 1.2f : 0.9f);
        if (crawls && Blows.canHold(owner, victim)) {
            gripped = victim;
            enter(State.GRIPPING);
            return;
        }
        if (felt) Hits.push(victim, victim.position().subtract(from).multiply(1, 0, 1).normalize().scale(0.45).add(0, 0.12, 0));
        enter(State.BACK);
    }

    @Override
    public void hurt(BaraPiece hand, LivingEntity owner) {
        NUMB_UNTIL.put(owner, owner.tickCount + NUMB);
        letGo();
    }
}
