package crazypiece.combat;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.minecraft.world.entity.LivingEntity;
import crazypiece.move.Move;
import crazypiece.move.MoveUse;

/** Le mosse tenute che un colpo ricevuto interrompe. */
public final class Focus {
    private Focus() {}

    public static void needs(IEventBus gameBus, Move move) {
        gameBus.addListener((LivingDamageEvent.Post event) -> {
            LivingEntity owner = event.getEntity();
            if (event.getNewDamage() > 0 && MoveUse.isUsing(owner, move)) MoveUse.interrupt(owner);
        });
    }
}
