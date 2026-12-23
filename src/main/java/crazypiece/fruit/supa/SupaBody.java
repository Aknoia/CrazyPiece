package crazypiece.fruit.supa;

import crazypiece.combat.Blows;
import crazypiece.combat.BodyTrait;
import net.minecraft.world.damagesource.DamageSource;
import crazypiece.fruit.DevilFruit;
import crazypiece.combat.HitTrait;
import crazypiece.combat.Hits;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import crazypiece.fruit.Toughness;
import crazypiece.combat.Wound;

/** Il corpo d'acciaio di Mr. 1: le lame rimbalzano, ma un taglio abbastanza forte lo apre, come quello di Zoro al 195. */
public final class SupaBody {
    /** Sotto questo danno un taglio non apre l'acciaio. */
    private static final float OPENS_STEEL = 12;
    private static final float DENTED = 0.5f;
    private static final int EXPOSED = 10;

    private SupaBody() {}

    public static void register(IEventBus gameBus) {
        BodyTrait.SHARP_HANDED.declare(body -> Toughness.has(body, DevilFruit.SUPA));
        new Toughness(DevilFruit.SUPA, SupaBody::passing, SupaBody::ring).register(gameBus);
    }

    private static float passing(ServerPlayer owner, DamageSource source, float amount) {
        if (HitTrait.reachesRogia(source)) return 1;
        return switch (Wound.of(source)) {
            case SHOT -> 0;
            case CUT, PIERCE -> amount < OPENS_STEEL || SupaMoves.isSpider(owner) ? 0 : 1;
            case BLUNT -> DENTED;
            default -> 1;
        };
    }

    /** Chi colpisce la guardia di Spider con un'arma resta scoperto. */
    private static void ring(ServerPlayer owner, DamageSource source) {
        Blows.burst(owner, SupaFx.CLANG, null, 1);
        if (!SupaMoves.isSpider(owner) || !Hits.isMelee(source)) return;
        LivingEntity attacker = (LivingEntity) source.getEntity();
        Blows.pin(attacker, EXPOSED);
        attacker.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, EXPOSED, 1, false, false));
        if (attacker instanceof Player player) player.resetAttackStrengthTicker();
    }
}
