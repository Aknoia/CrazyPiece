package crazypiece.combat;

import crazypiece.CrazyPiece;
import crazypiece.faction.Crews;
import crazypiece.people.Resident;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

/** Chi ha visto un'impresa. Se tutti i testimoni cadono entro dieci secondi, nessuno la racconta. */
public final class Witnesses {
    /** I marine del gioco: {@code data/crazypiece/tags/entity_type/marines.json}. */
    public static final TagKey<EntityType<?>> MARINES = TagKey.create(Registries.ENTITY_TYPE, CrazyPiece.id("marines"));
    private static final double RANGE = 32;
    private static final int SILENCE_TICKS = 200;

    /** @param alive i testimoni ancora in piedi */
    private record Case(ServerPlayer actor, Set<LivingEntity> alive, long closes, BiConsumer<ServerPlayer, Boolean> verdict) {
        private void close() {
            // Chi intanto è caduto e rinato ha un corpo nuovo.
            ServerPlayer now = actor.server.getPlayerList().getPlayer(actor.getUUID());
            verdict.accept(now == null ? actor : now, !alive.isEmpty());
        }
    }

    private static final List<Case> OPEN = new ArrayList<>();

    private Witnesses() {}

    public static void register(IEventBus gameBus) {
        gameBus.addListener(EventPriority.LOWEST, (LivingDeathEvent event) -> silence(event.getEntity()));
        Defeats.addListener(defeat -> silence(defeat.loser()));
        gameBus.addListener((ServerTickEvent.Post event) -> {
            if (!OPEN.isEmpty()) close(each -> each.alive.isEmpty() || event.getServer().overworld().getGameTime() >= each.closes);
        });
        // Uscire o spegnere non cancella i testimoni: si decide subito, prima che il giocatore venga salvato.
        gameBus.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> close(each -> each.actor.getUUID().equals(event.getEntity().getUUID())));
        gameBus.addListener((ServerStoppingEvent event) -> close(each -> true));
    }

    /** Chi è stato sconfitto non racconta più nulla. */
    private static void silence(LivingEntity fallen) {
        if (!fallen.level().isClientSide) OPEN.forEach(each -> each.alive.remove(fallen));
    }

    private static void close(Predicate<Case> ready) {
        var closing = OPEN.stream().filter(ready).toList();
        // Tolti prima: la sentenza può aprirne altri.
        OPEN.removeAll(closing);
        closing.forEach(Case::close);
    }

    /** @param verdict riceve il giocatore e vero se qualcuno lo ha visto. Senza testimoni la risposta è immediata, altrimenti arriva dopo dieci secondi */
    public static void judge(ServerPlayer actor, LivingEntity victim, BiConsumer<ServerPlayer, Boolean> verdict) {
        var seen = new HashSet<>(actor.level().getEntitiesOfClass(LivingEntity.class, actor.getBoundingBox().inflate(RANGE),
                each -> each != actor && each != victim && each.isAlive() && canTell(each) && !(each instanceof Player mate && Crews.areMates(actor, mate))
                        && each.distanceToSqr(actor) <= RANGE * RANGE && each.hasLineOfSight(actor)));
        var opened = new Case(actor, seen, actor.server.overworld().getGameTime() + SILENCE_TICKS, verdict);
        if (seen.isEmpty()) opened.close();
        else OPEN.add(opened);
    }

    private static boolean canTell(LivingEntity who) {
        return who instanceof AbstractVillager || who instanceof Resident || who instanceof Player player && !player.isSpectator()
                || who.getType().is(MARINES);
    }
}
