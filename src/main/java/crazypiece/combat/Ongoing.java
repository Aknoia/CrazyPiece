package crazypiece.combat;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.List;

/** Ciò che una mossa lascia nel mondo dopo essere partita, e che dura più di un tick. */
public final class Ongoing {
    private static final List<Ongoing> RUNNING = new ArrayList<>();
    /** Una mossa può farne partire un'altra mentre l'elenco scorre. */
    private static final List<Ongoing> STARTED = new ArrayList<>();

    private final Effect effect;
    private int age;

    private Ongoing(Effect effect) {
        this.effect = effect;
    }

    @FunctionalInterface
    public interface Effect {
        /**
         * @param age conta da 0
         * @return vero quando è finito
         */
        boolean tick(int age);
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener((ServerTickEvent.Post event) -> {
            RUNNING.addAll(STARTED);
            STARTED.clear();
            RUNNING.removeIf(running -> running.effect.tick(running.age++));
        });
        gameBus.addListener((ServerStoppedEvent event) -> {
            RUNNING.clear();
            STARTED.clear();
        });
    }

    public static void start(Effect effect) {
        STARTED.add(new Ongoing(effect));
    }
}