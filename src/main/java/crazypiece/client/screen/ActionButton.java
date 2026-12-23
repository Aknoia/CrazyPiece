package crazypiece.client.screen;

import crazypiece.client.gui.Area;
import crazypiece.client.gui.Brush;
import crazypiece.client.gui.Ink;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;

/** Un pulsante con una scritta. Il suo aspetto dice a che cosa serve. */
class ActionButton extends StyledButton {
    static final int HEIGHT = 16;

    /** {@code CONFIRM} è quello oro. Uno spento, di qualunque tipo, è grigio con il lucchetto. */
    enum Look { PLAIN, CONFIRM }

    private final Look look;
    private final BooleanSupplier chosen;

    ActionButton(Area area, Component text, Look look, BooleanSupplier chosen, Runnable action) {
        super(area, text, action);
        this.look = look;
        this.chosen = chosen;
    }

    ActionButton(Component text, Look look, Runnable action) {
        this(new Area(0, 0, 0, HEIGHT), text, look, () -> false, action);
    }

    /** Uno oro che va tenuto premuto. */
    static ActionButton toHold(Component text, Runnable action) {
        return new ActionButton(text, Look.CONFIRM, action) {
            @Override
            boolean needsHold() {
                return true;
            }
        };
    }

    /** Un pulsante spento che dice che cosa manca. */
    static ActionButton locked(Component reason) {
        var button = new ActionButton(reason, Look.CONFIRM, () -> {});
        button.active = false;
        return button;
    }

    @Override
    void draw(Brush brush, Area area) {
        int accent = brush.accent();
        boolean lit = isHoveredOrFocused();
        int edge;
        int body;
        int ink = Ink.BASE;
        if (!active) {
            edge = Ink.mix(Ink.ROW, Ink.OFF, 0.35f);
            body = Ink.ROW;
            ink = Ink.OFF;
        } else if (look == Look.CONFIRM) {
            edge = Ink.mix(Ink.GOLD, Ink.TEXT, lit ? 0.9f : 0.5f);
            body = lit ? Ink.GOLD : Ink.mix(Ink.GOLD, Ink.FOOD, 0.4f);
        } else if (chosen.getAsBoolean()) {
            edge = Ink.mix(accent, Ink.TEXT, 0.5f);
            body = accent;
        } else {
            edge = lit ? Ink.TEXT : accent;
            body = lit ? Ink.mix(Ink.PANEL, accent, 0.4f) : Ink.PANEL;
            ink = Ink.TEXT;
        }
        brush.plate(area, 4, edge, body);
        if (held() > 0) brush.fill(area.x() + 2, area.y() + 2, (area.width() - 4) * held(), area.height() - 4, Ink.TEXT);
        int left = area.x() + 4;
        if (!active) {
            brush.lock(area.x() + 7, area.y() + 3, Ink.OFF);
            left += 14;
        }
        int room = area.right() - 4 - left;
        int width = Math.min(brush.font().width(getMessage()), room);
        brush.fit(getMessage(), left + (room - width) / 2, area.y() + (area.height() - 7) / 2, room, ink);
    }
}
