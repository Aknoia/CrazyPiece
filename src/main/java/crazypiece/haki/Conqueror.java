package crazypiece.haki;

import crazypiece.combat.Hits;
import crazypiece.combat.Unconscious;
import crazypiece.fx.Fx;
import crazypiece.fx.FxAnchor;
import crazypiece.move.MoveUse;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

import java.util.List;

/** L'Ambizione del Re conquistatore: fa perdere i sensi a chi è molto più debole. Nel capitolo 634 Rufy ne stende 50 000. */
final class Conqueror {
    private static final float MIN_RADIUS = 6;
    private static final float MAX_RADIUS = 24;
    private static final double COST = 30;
    private static final double CLASH_COST = 20;
    /** Quante volte più forte bisogna essere perché l'altro svenga. */
    private static final double FAR_STRONGER = 2;
    private static final int MOB_TICKS = 200;
    private static final int PLAYER_TICKS = 100;

    private Conqueror() {}

    static void burst(LivingEntity king, float charge) {
        if (!Haki.pay(king, COST)) return;
        ServerLevel level = Hits.level(king);
        float radius = Mth.lerp(charge, MIN_RADIUS, MAX_RADIUS);
        List<LivingEntity> near = Hits.targets(king, king.getBoundingBox().inflate(radius)).stream()
                .filter(victim -> victim.distanceTo(king) <= radius).toList();
        for (LivingEntity rival : near) {
            if (MoveUse.isUsing(rival, HakiMoves.HAOSHOKU) && !beats(king, rival)) return;
        }
        Fx.burst(level, HakiFx.CONQUEROR, new FxAnchor.Ground(king.getId()), null, radius / MAX_RADIUS);
        for (LivingEntity victim : near) {
            if (!victim.isAlliedTo(king) && !victim.getType().is(Tags.EntityTypes.BOSSES)
                    && Haki.strength(king) >= FAR_STRONGER * Haki.strength(victim)) {
                Unconscious.knockOut(victim, victim instanceof Player ? PLAYER_TICKS : MOB_TICKS);
            }
        }
    }

    /**
     * Due re che liberano la volontà insieme. Il più debole viene respinto e perde la sua mossa; se sono pari, tutti e due.
     *
     * @return vero se {@code king} vince
     */
    private static boolean beats(LivingEntity king, LivingEntity rival) {
        Vec3 middle = king.getEyePosition().lerp(rival.getEyePosition(), 0.5);
        Fx.burst(Hits.level(king), HakiFx.KING_CLASH, new FxAnchor.Point(middle, 0, 0), rival.getEyePosition(), 1);
        double difference = Haki.strength(king) - Haki.strength(rival);
        if (difference >= 0) giveWay(rival, king);
        if (difference <= 0) giveWay(king, rival);
        return difference > 0;
    }

    private static void giveWay(LivingEntity loser, LivingEntity winner) {
        MoveUse.interrupt(loser);
        Hits.push(loser, loser.position().subtract(winner.position()).multiply(1, 0, 1).normalize().scale(1.4).add(0, 0.35, 0));
        Haki.drain(loser, CLASH_COST);
    }
}
