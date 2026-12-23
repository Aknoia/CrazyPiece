package crazypiece.client.sculpture;

import crazypiece.client.leopard.LeopardGait;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import net.minecraft.client.player.AbstractClientPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/** Quale corpo mostra ogni forma. Nessuna riga: resta la skin. */
public final class Costumes {
    /** Il giocatore da leopardo intero è dimezzato: il corpo no, così resta grande quanto un animale vero e grosso. */
    private static final float BEAST_SIZE = 1.75f;

    private static Map<Form, SculptedModel<AbstractClientPlayer>> bodies = Map.of();

    private Costumes() {}

    /** Si rilegge a ogni F3+T: una scultura modificata si vede senza riavviare. */
    public static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.AddLayers event) -> {
            var resources = event.getContext().getResourceManager();
            var leopard = new SculptedModel<AbstractClientPlayer>(Sculpture.load(resources, "leopard_hybrid"), 1,
                    Motion.sway("tail"), Motion.hang("mane"), Motion.hang("side_right"), Motion.hang("side_left"));
            var beast = new SculptedModel<AbstractClientPlayer>(Sculpture.load(resources, "leopard_beast"), BEAST_SIZE,
                    Motion.sway("tail"), new LeopardGait());
            bodies = Map.of(Form.LEOPARD_HYBRID, leopard, Form.LEOPARD_SLIM, leopard, Form.LEOPARD_BEAST, beast);
        });
    }

    public static @Nullable SculptedModel<AbstractClientPlayer> of(AbstractClientPlayer player) {
        return bodies.get(Forms.of(player));
    }
}
