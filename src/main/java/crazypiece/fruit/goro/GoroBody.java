package crazypiece.fruit.goro;

import com.mojang.serialization.Codec;
import crazypiece.combat.HitTrait;
import crazypiece.combat.Hits;
import crazypiece.combat.Ongoing;
import crazypiece.combat.Unconscious;
import crazypiece.data.SavedData;
import crazypiece.fruit.DevilFruit;
import crazypiece.fruit.RogiaBody;
import crazypiece.fx.Fx;
import crazypiece.fx.FxAnchor;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.EntityStruckByLightningEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/** Il corpo di fulmine. Se il cuore si ferma, una scossa lo fa ripartire: Enel contro Wiper, capitolo 275. */
public final class GoroBody {
    private static final int STOPPED_TICKS = 40;
    private static final int TICKS_BETWEEN_RESTARTS = 12000;
    private static final float HEALTH_AFTER = 0.4f;
    private static final double SHOCK_RADIUS = 4;

    /** Da quando il cuore può ripartire di nuovo. Resta dopo la morte, o morire lo ricaricherebbe. */
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> READY_AT =
            SavedData.register("heart_ready_at", () -> 0L, Codec.LONG, ByteBufCodecs.VAR_LONG);
    private static final Set<ServerPlayer> STOPPED = Collections.newSetFromMap(new WeakHashMap<>());

    private GoroBody() {}

    public static void register(IEventBus gameBus) {
        var body = new RogiaBody(DevilFruit.GORO, GoroFx.BODY, source -> false,
                source -> source.is(DamageTypeTags.IS_LIGHTNING));
        body.register(gameBus);
        gameBus.addListener((EntityStruckByLightningEvent event) -> {
            if (body.isMadeOfIt(event.getEntity())) event.setCanceled(true);
        });
        gameBus.addListener(EventPriority.HIGH, (LivingDeathEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player && body.isMadeOfIt(player)
                    && canRestart(player, event.getSource())) {
                event.setCanceled(true);
                stop(player);
            }
        });
        gameBus.addListener(EventPriority.HIGH, (LivingIncomingDamageEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player && STOPPED.contains(player)
                    && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) event.setCanceled(true);
        });
    }

    /** L'agalmatolite spegne il potere di chi tocca, quindi anche la scossa. */
    private static boolean canRestart(ServerPlayer player, DamageSource source) {
        return !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && !HitTrait.SEASTONE.touches(source)
                && player.level().getGameTime() >= player.getData(READY_AT);
    }

    private static void stop(ServerPlayer player) {
        player.setHealth(1);
        player.setData(READY_AT, player.level().getGameTime() + TICKS_BETWEEN_RESTARTS);
        STOPPED.add(player);
        // Cade sul posto: spinto via dal colpo, la scossa non arriverebbe a chi gliel'ha dato.
        player.setDeltaMovement(Vec3.ZERO);
        player.hurtMarked = true;
        // Si rialza con la scossa, non prima.
        Unconscious.knockOut(player, STOPPED_TICKS + 2);
        Ongoing.start(age -> {
            if (player.isRemoved() || !player.isAlive()) return STOPPED.remove(player) || true;
            if (age < STOPPED_TICKS) return false;
            STOPPED.remove(player);
            player.setHealth(player.getMaxHealth() * HEALTH_AFTER);
            Fx.burst(player.serverLevel(), GoroFx.HEART, new FxAnchor.Body(player.getId()), null, 1);
            for (LivingEntity near : Hits.targets(player, player.getBoundingBox().inflate(SHOCK_RADIUS))) {
                Lightning.strike(player, near, 6);
            }
            return true;
        });
    }
}
