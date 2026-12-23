package crazypiece.client.screen;

import crazypiece.client.gui.Area;
import crazypiece.client.gui.Brush;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;

import java.util.List;

/** Un pezzo di pannello. Non sa dove si trova né se il pannello scorre. */
interface Block {
    int height(Font font, int width);

    void draw(Brush brush, Area area, int mouseX, int mouseY);

    /** I suoi pulsanti. Il pannello li disegna dopo il blocco. */
    default List<AbstractWidget> widgets() {
        return List.of();
    }

    /** Porta i pulsanti dove il blocco si trova adesso. */
    default void place(Area area) {}
}
