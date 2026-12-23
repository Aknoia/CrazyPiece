package crazypiece.fruit;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Il mare respinge chi ha mangiato un frutto: con l'acqua sopra la vita perde i poteri e affonda come un sasso. */
public final class Sea {
    /** Un blocco d'acqua è alto poco meno di così: guadarlo si può. */
    private static final double WAIST = 0.95;
    private static final double SINK_SPEED = -0.15;
    private static final double DRAG = 0.6;

    private Sea() {}

    static boolean weakens(LivingEntity owner) {
        return owner.getFluidTypeHeight(NeoForgeMod.WATER_TYPE.value()) > WAIST;
    }

    /** Il movimento di un giocatore lo calcola il suo client, quindi questo vale da entrambe le parti. */
    static void register(IEventBus gameBus) {
        gameBus.addListener((PlayerTickEvent.Post event) -> {
            Player player = event.getEntity();
            if (DevilFruit.of(player) == null || !weakens(player) || player.isPassenger()
                    || player.getAbilities().flying || player.isSpectator()) return;
            player.setSwimming(false);
            Vec3 speed = player.getDeltaMovement();
            player.setDeltaMovement(speed.x * DRAG, Math.min(speed.y, SINK_SPEED), speed.z * DRAG);
        });
    }
}
