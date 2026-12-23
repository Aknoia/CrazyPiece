package crazypiece.people;

import net.minecraft.network.chat.Component;

import java.util.Optional;

/**
 * Una cosa che si può chiedere a un personaggio.
 *
 * @param id     la richiesta del client contiene solo questo
 * @param about  spiega che cosa succede; può essere vuoto
 * @param button la scritta sul pulsante
 * @param locked che cosa manca per poterlo chiedere
 * @param hold   vero se non si torna indietro: il pulsante va tenuto premuto
 */
public record Choice(String id, Component about, Component button, Optional<Component> locked, boolean hold, Runnable action) {
    public Choice(String id, Component about, Component button, Runnable action) {
        this(id, about, button, Optional.empty(), false, action);
    }

    public Choice lockedBy(Optional<Component> reason) {
        return new Choice(id, about, button, reason, hold, action);
    }

    public Choice toHold() {
        return new Choice(id, about, button, locked, true, action);
    }
}
