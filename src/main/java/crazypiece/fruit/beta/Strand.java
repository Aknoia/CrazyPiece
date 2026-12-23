package crazypiece.fruit.beta;

import net.minecraft.world.phys.AABB;
import crazypiece.combat.Blows;
import crazypiece.combat.BodyTrait;
import crazypiece.fx.Fx;
import crazypiece.fx.FxAnchor;
import crazypiece.combat.Hits;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
import crazypiece.combat.Ongoing;
import crazypiece.combat.PerBody;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.Tags;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;

/** Un filo di muco fra due punti, capitoli 738 e 744: chi è legato non va più lontano della sua lunghezza. Una lama lo taglia. */
final class Strand {
    private static final int LASTS = 160, PLAYER_LASTS = 80;
    private static final double SHORTEST = 6;
    private static final Map<LivingEntity, Strand> TIED = PerBody.map();

    private final LivingEntity owner;
    private final LivingEntity victim;
    /** Il punto a cui è legato; assente se è legato al padrone. */
    private final @Nullable Vec3 post;
    private double length;
    private boolean cut;

    private Strand(LivingEntity owner, LivingEntity victim, @Nullable Vec3 post) {
        this.owner = owner;
        this.victim = victim;
        this.post = post;
        this.length = Math.max(victim.distanceTo(owner), SHORTEST);
        if (post != null) length = 3;
    }

    /** @return falso se non si attacca */
    static boolean tie(LivingEntity owner, LivingEntity victim, @Nullable Vec3 post) {
        if (victim.getType().is(Tags.EntityTypes.BOSSES) || !Blows.canHold(owner, victim)) return false;
        Strand before = TIED.get(victim);
        if (before != null) before.cut = true;
        var strand = new Strand(owner, victim, post);
        TIED.put(victim, strand);
        Ongoing.start(strand::tick);
        return true;
    }

    /** Chi ha legato a sé, se c'è. */
    static @Nullable LivingEntity heldBy(LivingEntity owner) {
        for (Strand strand : TIED.values()) if (strand.owner == owner && strand.post == null && !strand.cut) return strand.victim;
        return null;
    }

    static boolean isTied(LivingEntity victim) {
        return TIED.containsKey(victim);
    }

    static void burnOf(LivingEntity owner) {
        for (Strand strand : List.copyOf(TIED.values())) if (strand.owner == owner) strand.cut = true;
    }

    static void letGo(LivingEntity victim) {
        Strand strand = TIED.get(victim);
        if (strand != null) strand.cut = true;
    }

    private Vec3 anchor() {
        return post == null ? Blows.centerOf(owner) : post;
    }

    private boolean tick(int age) {
        if (cut || age >= (victim instanceof Player ? PLAYER_LASTS : LASTS) || !victim.isAlive() || !owner.isAlive() || victim.level() != owner.level()
                || isCutByBlade()) {
            TIED.remove(victim, this);
            return true;
        }
        Vec3 middle = Blows.centerOf(victim), toAnchor = anchor().subtract(middle);
        // Il filo si ritira fino alla misura più corta: è così che tira a sé.
        length = Math.max(length - 0.15, post == null ? SHORTEST : 3);
        double over = toAnchor.length() - length;
        if (over > 0) {
            Vec3 way = toAnchor.normalize();
            Vec3 speed = victim.getDeltaMovement();
            double away = speed.dot(way);
            // Toglie solo la parte di movimento che allontana, poi tira quanto serve a rientrare.
            if (away < 0) speed = speed.subtract(way.scale(away));
            victim.setDeltaMovement(speed.add(way.scale(Math.min(over * 0.25, 0.6))));
            victim.hurtMarked = true;
        }
        if (age % 4 == 0) Fx.burst(Hits.level(owner), BetaFx.STRAND, new FxAnchor.Point(anchor(), 0, 0), middle, 1);
        return false;
    }

    /** Chiunque ci passi una lama in mezzo, compreso chi è legato. */
    private boolean isCutByBlade() {
        Vec3 from = anchor(), to = Blows.centerOf(victim);
        for (LivingEntity body : victim.level().getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(1.5),
                body -> body != owner && body.swinging && body.swingTime <= 1)) {
            var item = body.getMainHandItem();
            if ((item.is(ItemTags.SWORDS) || item.is(ItemTags.AXES) || BodyTrait.SHARP_HANDED.isOf(body))
                    && (body == victim || body.getBoundingBox().inflate(1.5).clip(from, to).isPresent())) return true;
        }
        return false;
    }
}
