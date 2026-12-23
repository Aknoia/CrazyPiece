package crazypiece.fruit.beta;

import net.neoforged.neoforge.attachment.AttachmentType;
import crazypiece.combat.Blows;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.tags.DamageTypeTags;
import net.neoforged.neoforge.registries.DeferredHolder;
import crazypiece.fruit.DevilFruit;
import crazypiece.combat.Heat;
import crazypiece.combat.Hits;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import crazypiece.combat.PerBody;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import crazypiece.data.SavedData;

import java.util.Map;

/**
 * Il finto Rogia, capitolo 782. I colpi finiscono in uno strato di muco che ha un limite: finito quello c'è un uomo magro che prende tutto.
 * L'Ambizione non aiuta a passarlo. Il fuoco sì: lo fa esplodere.
 */
public final class BetaBody {
    public static final float LAYER = 30;
    private static final int REST_BEFORE_GROWING = 100, TICKS_FOR_ONE = 8;
    /** Quanto ne resta, da 0 a {@link #LAYER}: lo vede chiunque, perché il corpo cambia. */
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Float>> LEFT = SavedData.registerVisible("beta_layer", () -> 0f, ByteBufCodecs.FLOAT);
    private static final Map<LivingEntity, Long> LAST_BLOW = PerBody.map();

    private BetaBody() {}

    public static float layer(LivingEntity owner) {
        return owner.getExistingData(LEFT).orElse(0f);
    }

    static void set(LivingEntity owner, float left) {
        owner.setData(LEFT, left);
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener((LivingIncomingDamageEvent event) -> {
            LivingEntity owner = event.getEntity();
            if (owner.level().isClientSide || DevilFruit.of(owner) != DevilFruit.BETA || !DevilFruit.isActive(owner)
                    || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
            float left = layer(owner);
            if (left <= 0) return;
            DamageSource source = event.getSource();
            if (source.is(Heat.DAMAGE)) {
                burst(owner);
                return;
            }
            if (source.getDirectEntity() == null && !source.is(DamageTypeTags.IS_EXPLOSION)) return;
            LAST_BLOW.put(owner, owner.level().getGameTime());
            float taken = Math.min(left, event.getAmount());
            set(owner, left - taken);
            Blows.burst(owner, taken < left ? BetaFx.LAYER_HIT : BetaFx.LAYER_GONE, null, 1);
            if (taken >= event.getAmount()) event.setCanceled(true);
            else event.setAmount(event.getAmount() - taken);
        });
        gameBus.addListener((PlayerTickEvent.Post event) -> {
            Player owner = event.getEntity();
            if (owner.level().isClientSide) return;
            if (DevilFruit.of(owner) != DevilFruit.BETA) {
                if (layer(owner) > 0) set(owner, 0);
                return;
            }
            if (!DevilFruit.isActive(owner)) return;
            float left = layer(owner);
            if (left > 0 && (owner.isOnFire() || Heat.isHot(Hits.level(owner), owner.getBoundingBox()))) {
                burst(owner);
                return;
            }
            long now = owner.level().getGameTime();
            if (left < LAYER && now % TICKS_FOR_ONE == 0 && now - LAST_BLOW.getOrDefault(owner, 0L) > REST_BEFORE_GROWING) set(owner, Math.min(left + 1, LAYER));
        });
    }

    /** Lo strato scoppia in una volta: ferisce chi è intorno e anche lui. */
    static void burst(LivingEntity owner) {
        float left = layer(owner);
        if (left <= 0) return;
        set(owner, 0);
        LAST_BLOW.put(owner, owner.level().getGameTime());
        float share = left / LAYER;
        Mucus.explode(owner, Blows.centerOf(owner), 2.5 + 2.5 * share, 6 + 14 * share, true);
        owner.invulnerableTime = 0;
        owner.hurt(owner.level().damageSources().source(BetaMoves.BLAST), 2 + 5 * share);
    }
}
