package crazypiece.fruit.leopard;

import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;

/** Uno Zoo Zoo i colpi li prende tutti: del felino resta che cade in piedi. */
public final class LeopardBody {
    private static final float LANDS_WELL = 8;

    private LeopardBody() {}

    public static void register(IEventBus gameBus) {
        gameBus.addListener((LivingFallEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player && isTransformed(Forms.of(player))) {
                event.setDistance(Math.max(event.getDistance() - LANDS_WELL, 0));
            }
        });
    }

    public static boolean isTransformed(Form form) {
        return form == Form.LEOPARD_BEAST || isHybrid(form);
    }

    /** Metà uomo e metà leopardo, con i muscoli gonfi o compressi. */
    public static boolean isHybrid(Form form) {
        return form == Form.LEOPARD_HYBRID || form == Form.LEOPARD_SLIM;
    }
}
