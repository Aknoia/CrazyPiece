package crazypiece.client.screen;

import crazypiece.client.gui.Area;
import crazypiece.client.gui.Brush;
import crazypiece.client.gui.Glide;
import crazypiece.client.gui.Ink;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Supplier;

/** I blocchi che servono a più di una pagina. */
final class Blocks {
    private Blocks() {}

    /** Un testo con il suo colore, letto a ogni fotogramma. */
    record Value(Component text, int color) {
        static Value of(String text) {
            return new Value(Component.literal(text), Ink.TEXT);
        }
    }

    static Block paragraph(Component text, int color) {
        return new Block() {
            @Override
            public int height(Font font, int width) {
                return font.wordWrapHeight(text, width) / font.lineHeight * Brush.LINE + 4;
            }

            @Override
            public void draw(Brush brush, Area area, int mouseX, int mouseY) {
                brush.paragraph(text, area.x(), area.y(), area.width(), color);
            }
        };
    }

    /** Il titolo di una parte del pannello. */
    static Block heading(Component text) {
        return fixed(15, (brush, area) -> {
            brush.fill(area.x(), area.y() + 1, 2, 8, brush.accent());
            brush.text(text, area.x() + 5, area.y() + 1, Ink.TEXT);
            int from = area.x() + 10 + brush.font().width(text);
            brush.across(from, area.y() + 5, Math.max(area.right() - from, 0), 1, brush.accent(), Ink.PANEL);
        });
    }

    /** Nome a sinistra, valore a destra. */
    static Block row(Component name, Supplier<Value> value) {
        return fixed(12, (brush, area) -> drawRow(brush, area, 0, name, value.get()));
    }

    static Block row(Component name, Supplier<Value> value, int mark) {
        return fixed(12, (brush, area) -> {
            brush.diamond(area.x() + 3.5f, area.y() + 4.5f, 3, mark);
            drawRow(brush, area, 12, name, value.get());
        });
    }

    private static void drawRow(Brush brush, Area area, int indent, Component name, Value value) {
        int room = area.width() - indent - brush.font().width(value.text) - 6;
        brush.fit(name, area.x() + indent, area.y() + 1, room, Ink.MUTED);
        brush.right(value.text, area.right(), area.y() + 1, value.color);
    }

    /** Una riga con la sua barra. */
    static Block meter(Component name, Supplier<Value> value, Supplier<Float> fraction, int color) {
        var glide = new Glide();
        return fixed(22, (brush, area) -> {
            brush.diamond(area.x() + 3.5f, area.y() + 4.5f, 3, color);
            drawRow(brush, area, 12, name, value.get());
            brush.bar(area.x(), area.y() + 12, area.width(), glide.to(fraction.get()), color);
        });
    }

    static Block gap(int height) {
        return fixed(height, (brush, area) -> {});
    }

    /** Un pulsante largo quanto il pannello. */
    static Block of(AbstractWidget button, int below) {
        return new Block() {
            @Override
            public int height(Font font, int width) {
                return button.getHeight() + below;
            }

            @Override
            public void draw(Brush brush, Area area, int mouseX, int mouseY) {}

            @Override
            public List<AbstractWidget> widgets() {
                return List.of(button);
            }

            @Override
            public void place(Area area) {
                button.setPosition(area.x(), area.y());
                button.setWidth(area.width());
            }
        };
    }

    /** Una casella dove si scrive. */
    static Block input(EditBox box) {
        box.setBordered(false);
        box.setTextColor(Ink.TEXT);
        return new Block() {
            @Override
            public int height(Font font, int width) {
                return 21;
            }

            @Override
            public void draw(Brush brush, Area area, int mouseX, int mouseY) {
                brush.plate(area.top(17), 3, box.isFocused() ? Ink.TEXT : brush.accent(), Ink.ROW);
            }

            @Override
            public List<AbstractWidget> widgets() {
                return List.of(box);
            }

            @Override
            public void place(Area area) {
                box.setPosition(area.x() + 6, area.y() + 5);
                box.setWidth(area.width() - 12);
            }
        };
    }

    /** Le cifre di {@code Long.MAX_VALUE}. */
    private static final int DIGITS = 19;

    /** Una casella dove si scrive una somma in Belly, che si legge con {@link #amount}. */
    static EditBox moneyBox(Component hint) {
        var box = new EditBox(Minecraft.getInstance().font, 0, 0, 0, 9, hint);
        box.setMaxLength(DIGITS);
        box.setFilter(typed -> typed.chars().allMatch(letter -> letter >= '0' && letter <= '9'));
        box.setHint(hint.copy().withColor(Ink.OFF));
        return box;
    }

    /** 0 se non c'è scritto un numero che sta in un {@code long}. */
    static long amount(EditBox box) {
        try {
            return Long.parseLong(box.getValue());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** Un quadratino pieno se è già soddisfatto. */
    static Block requirement(Component text, boolean done) {
        Block words = paragraph(text, done ? Ink.TEXT : Ink.MUTED);
        return new Block() {
            @Override
            public int height(Font font, int width) {
                return words.height(font, width - 12);
            }

            @Override
            public void draw(Brush brush, Area area, int mouseX, int mouseY) {
                brush.fill(area.x(), area.y(), 7, 7, done ? Ink.GOOD : Ink.OFF);
                if (!done) brush.fill(area.x() + 1, area.y() + 1, 5, 5, Ink.ROW);
                words.draw(brush, area.afterLeft(12), mouseX, mouseY);
            }
        };
    }

    interface Drawing {
        void draw(Brush brush, Area area);
    }

    static Block fixed(int height, Drawing drawing) {
        return new Block() {
            @Override
            public int height(Font font, int width) {
                return height;
            }

            @Override
            public void draw(Brush brush, Area area, int mouseX, int mouseY) {
                drawing.draw(brush, area);
            }
        };
    }
}
