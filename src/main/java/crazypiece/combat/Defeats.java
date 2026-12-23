package crazypiece.combat;

import crazypiece.data.SavedData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

/** Conta quanto ogni giocatore ha ferito qualcuno e, quando cade, lo dice a chi ascolta: XP, merito, taglie. */
public final class Defeats {
    /** Dopo l'ultimo colpo di un giocatore si può ancora morire bruciati o cadendo, e vale come sconfitta. */
    private static final int CREDIT_TICKS = 200;

    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Defeats>> TYPE =
            SavedData.registerTransient("defeats", Defeats::new);
    private static final List<Consumer<Defeat>> LISTENERS = new ArrayList<>();

    private final Map<UUID, Float> damage = new HashMap<>();
    private long lastHit;

    private Defeats() {}

    public static void register(IEventBus gameBus) {
        gameBus.addListener(EventPriority.LOWEST, (LivingDamageEvent.Pre event) -> {
            if (event.getEntity().level().isClientSide || !(event.getSource().getEntity() instanceof Player player)
                    || player == event.getEntity()) return;
            LivingEntity hurt = event.getEntity();
            Defeats tally = hurt.getData(TYPE);
            long now = hurt.level().getGameTime();
            // Un giocatore guarisce e vive a lungo: le ferite di uno scontro finito non contano in quello dopo.
            if (hurt instanceof Player && now - tally.lastHit > CREDIT_TICKS) tally.damage.clear();
            // Il danno oltre la vita rimasta non conta, altrimenti l'ultimo colpo varrebbe più di tutti gli altri.
            tally.damage.merge(player.getUUID(), Math.min(event.getNewDamage(), hurt.getHealth()), Float::sum);
            tally.lastHit = now;
        });
        gameBus.addListener(EventPriority.LOWEST, (LivingDeathEvent event) -> settle(event.getEntity(), event.getSource(), false));
    }

    public static void addListener(Consumer<Defeat> listener) {
        LISTENERS.add(listener);
    }

    /** Chiude il conto e lo annuncia. Lo chiama anche un arresto, dove la morte viene annullata. */
    public static void settle(LivingEntity loser, DamageSource last, boolean alive) {
        if (!(loser.level() instanceof ServerLevel level)) return;
        // Tolto prima di annunciare: chi muore due volte, come il drago, vale una volta.
        Defeats tally = loser.removeData(TYPE);
        if (tally == null || level.getGameTime() - tally.lastHit > CREDIT_TICKS) return;
        float total = 0;
        for (float part : tally.damage.values()) total += part;
        if (total <= 0) return;
        var shares = new HashMap<ServerPlayer, Float>();
        for (var part : tally.damage.entrySet()) {
            ServerPlayer player = find(level, part.getKey());
            if (player != null) shares.put(player, part.getValue() / total);
        }
        if (shares.isEmpty()) return;
        var defeat = new Defeat(loser, last, shares, alive);
        LISTENERS.forEach(listener -> listener.accept(defeat));
    }

    /** Anche chi intanto ha cambiato mondo. */
    private static ServerPlayer find(ServerLevel level, UUID id) {
        return level.getPlayerByUUID(id) instanceof ServerPlayer near ? near : level.getServer().getPlayerList().getPlayer(id);
    }
}