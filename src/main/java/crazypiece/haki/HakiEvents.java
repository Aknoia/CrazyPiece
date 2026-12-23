package crazypiece.haki;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import crazypiece.move.Moves;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** Collega l'Ambizione al gioco. */
public final class HakiEvents {
    private HakiEvents() {}

    public static void register(IEventBus gameBus) {
        Haki.load();
        Moves.addSource(new HakiMoves());
        // L'ordine conta: prima il corpo di un Rogia, poi la schivata, e solo un colpo che arriva scontra l'Armatura.
        gameBus.addListener(EventPriority.LOW, Observation::avoidProjectile);
        gameBus.addListener(EventPriority.LOW, Observation::avoid);
        gameBus.addListener(EventPriority.LOWEST, Armament::strike);
        gameBus.addListener(Observation::feelWound);
        gameBus.addListener(EventPriority.LOWEST, Awakening::afterFight);
        gameBus.addListener((EntityTickEvent.Post event) -> {
            if (!(event.getEntity() instanceof LivingEntity owner) || owner.level().isClientSide) return;
            Haki.tick(owner);
            if (owner instanceof ServerPlayer player) Observation.foresee(player);
        });
    }

    public static LiteralArgumentBuilder<CommandSourceStack> command() {
        return Awakening.command();
    }
}
