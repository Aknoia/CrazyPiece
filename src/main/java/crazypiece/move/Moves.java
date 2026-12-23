package crazypiece.move;

import crazypiece.combat.Helpless;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.IEventBus;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Tutte le mosse che qualcuno conosce, da qualunque origine vengano. */
public final class Moves {
    private static final List<MoveSource> SOURCES = new ArrayList<>();

    private Moves() {}

    public static void register(IEventBus gameBus) {
        Cooldowns.load();
        QuickSlots.load();
        MoveUse.register(gameBus);
    }

    /** Da chiamare all'avvio, una volta per sistema. */
    public static void addSource(MoveSource source) {
        SOURCES.add(source);
    }

    public static List<Move> of(LivingEntity owner) {
        return SOURCES.stream().flatMap(source -> source.movesOf(owner).stream()).toList();
    }

    public static Optional<Move> find(LivingEntity owner, String name) {
        return of(owner).stream().filter(move -> move.name().equals(name)).findFirst();
    }

    static boolean canUse(LivingEntity owner, Move move) {
        return owner.isAlive() && !owner.isSpectator() && !Helpless.is(owner) && SOURCES.stream()
                .anyMatch(source -> source.movesOf(owner).contains(move) && !source.isBlocked(owner));
    }
}
