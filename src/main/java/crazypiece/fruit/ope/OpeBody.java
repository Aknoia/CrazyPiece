package crazypiece.fruit.ope;

import net.neoforged.bus.api.IEventBus;

/** Law non ha un corpo speciale: ciò che dura è la sua stanza e ciò che ha tolto agli altri. */
public final class OpeBody {
    private OpeBody() {}

    public static void register(IEventBus gameBus) {
        Room.load();
        Operated.register(gameBus);
    }
}
