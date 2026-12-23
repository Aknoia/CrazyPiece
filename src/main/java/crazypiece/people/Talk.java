package crazypiece.people;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.Optional;

/** Ciò che un personaggio offre a un giocatore, deciso dal server ogni volta. Chi aggiunge un sistema lo registra in {@link People}. */
public interface Talk {
    default List<Choice> choices(ServerPlayer player, Resident resident) {
        return List.of();
    }

    default List<Good> goods(ServerPlayer player, Resident resident) {
        return List.of();
    }

    /** Come accoglie quel giocatore, se non con il saluto del suo lavoro. */
    default Optional<Component> greeting(ServerPlayer player, Resident resident) {
        return Optional.empty();
    }
}
