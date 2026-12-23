package crazypiece.client.screen;

import crazypiece.client.gui.Area;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Il contenuto di una {@link FrameScreen}: divide lo spazio fra i suoi pannelli. Vive finché resta aperta. */
interface Page {
    /** Quanto spazio c'è. Le soglie sono larghezze dello schermo nella scala della schermata. */
    enum Size {
        COMPACT, MEDIUM, FULL;

        static Size of(int width) {
            return width >= 840 ? FULL : width >= 640 ? MEDIUM : COMPACT;
        }
    }

    record KeyHint(Component key, Component action) {
        static KeyHint of(String key, String action) {
            return new KeyHint(Component.literal(key), Component.translatable("screen.crazypiece.key." + action));
        }
    }

    /** Si richiama quando cambiano le dimensioni o ciò che dice {@link #watched}. */
    List<AbstractWidget> layout(Area content, Size size);

    /** I tasti da mostrare in fondo, oltre a quelli comuni a tutte. */
    default List<KeyHint> keys() {
        return List.of();
    }

    /** Un numero premuto, da 1. */
    default void number(int number) {}

    /** Ciò che cambia l'elenco dei pannelli o dei pulsanti: quando non è più uguale a prima, la pagina si rifà. */
    default Object watched() {
        return List.of();
    }
}
