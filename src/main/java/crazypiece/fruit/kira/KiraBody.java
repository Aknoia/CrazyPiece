package crazypiece.fruit.kira;

import crazypiece.combat.Blows;
import net.minecraft.world.damagesource.DamageSource;
import crazypiece.fruit.DevilFruit;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.EventPriority;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.combat.Helpless;
import crazypiece.combat.HitTrait;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.minecraft.world.entity.projectile.Projectile;
import crazypiece.level.Reserve;
import net.minecraft.server.level.ServerPlayer;
import crazypiece.fruit.Toughness;
import net.minecraft.world.phys.Vec3;
import crazypiece.combat.Wound;

/** Il corpo di Jozu. Da diamante quasi nessun colpo fisico lo scalfisce, capitolo 553; senza, è un corpo come gli altri. */
public final class KiraBody {
    private static final float DIAMOND = 0.1f;
    /** Contro l'Ambizione dell'Armatura: nessuna fonte dà una misura, è una scelta della mod. */
    private static final float AGAINST_HAKI = 0.4f;
    /** Vigore al tick: a riserva nuova dura una dozzina di secondi. */
    private static final double COST = 0.42;

    /** Finisce anche quando il ghiaccio lo ferma, come al 568 e 569. */
    public static final Form.Life LIFE = (owner, age) -> !Helpless.is(owner) && (KiraMoves.isBusy(owner) || Reserve.VIGOR.drain(owner, COST, 1));

    private KiraBody() {}

    public static void register(IEventBus gameBus) {
        new Toughness(DevilFruit.KIRA, KiraBody::passing, (player, source) -> Blows.burst(player, KiraFx.GLANCE, null, 1)).register(gameBus);
        // Se la connessione rallenta la caduta si conta tutta insieme: chi salta con un nemico in braccio non deve pagarla.
        gameBus.addListener((LivingFallEvent event) -> {
            if (KiraMoves.isBusy(event.getEntity())) event.setCanceled(true);
        });
        // Lo scudo vivente: il colpo diretto all'alleato lo prende lui, se arriva dalla sua parte.
        gameBus.addListener(EventPriority.HIGH, (LivingIncomingDamageEvent event) -> {
            LivingEntity guard = KiraMoves.guardOf(event.getEntity());
            Entity cause = event.getSource().getDirectEntity();
            if (guard == null || cause == null || cause == guard || event.getEntity().level().isClientSide) return;
            Entity from = cause instanceof Projectile && cause.getDeltaMovement().lengthSqr() > 0.01 ? null : cause;
            Vec3 ward = event.getEntity().position();
            Vec3 blow = from == null ? cause.getDeltaMovement().reverse() : from.position().subtract(ward);
            if (blow.multiply(1, 0, 1).normalize().dot(guard.position().subtract(ward).multiply(1, 0, 1).normalize()) <= 0) return;
            event.setCanceled(true);
            guard.invulnerableTime = 0;
            guard.hurt(event.getSource(), event.getAmount());
        });
    }

    private static float passing(ServerPlayer owner, DamageSource source, float amount) {
        if (Forms.of(owner) != Form.KIRA_DIAMOND || HitTrait.SEASTONE.touches(source)) return 1;
        if (HitTrait.HAKI.touches(source)) return AGAINST_HAKI;
        return Wound.of(source) == Wound.OTHER ? 1 : DIAMOND;
    }
}
