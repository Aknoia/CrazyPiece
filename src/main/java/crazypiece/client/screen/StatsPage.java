package crazypiece.client.screen;

import crazypiece.client.gui.Area;
import crazypiece.client.gui.Brush;
import crazypiece.client.gui.Glide;
import crazypiece.client.gui.Ink;
import crazypiece.level.SpendPoints;
import crazypiece.level.Stat;
import crazypiece.level.StatPoints;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** Le statistiche: quanti TP dare per volta, un pulsante per ognuna e che cosa cambierebbe. */
final class StatsPage implements Page {
    private static final int GAP = 7;
    private static final int SELECTOR = 22;
    private static final int EFFECTS_MIN = 100;

    /** Quanti TP dà un pulsante. Non si tolgono più, quindi oltre uno bisogna tenerlo premuto. */
    private enum Amount {
        ONE("x1", 1), TEN("x10", 10), ALL("MAX", Integer.MAX_VALUE);

        private final Component label;
        private final int points;

        Amount(String label, int points) {
            this.label = Component.literal(label);
            this.points = points;
        }
    }

    private final LocalPlayer player = Texts.player();
    private Amount amount = Amount.ONE;
    private List<Row> rows = List.of();

    @Override
    public List<KeyHint> keys() {
        return List.of(KeyHint.of("↑↓", "choose"), new KeyHint(Component.translatable("screen.crazypiece.key.enter"),
                Component.translatable("screen.crazypiece.key.raise")));
    }

    @Override
    public List<AbstractWidget> layout(Area content, Size size) {
        var widgets = new ArrayList<AbstractWidget>();
        if (size != Size.COMPACT) {
            int figure = size == Size.FULL ? 280 : 150;
            widgets.add(new Stage(content.left(figure), Texts::self));
            content = content.afterLeft(figure + GAP);
        }
        int x = content.x();
        for (Amount each : Amount.values()) {
            widgets.add(new ActionButton(new Area(x, content.y(), 38, ActionButton.HEIGHT), each.label, ActionButton.Look.PLAIN,
                    () -> amount == each, () -> amount = each));
            x += 42;
        }
        widgets.add(new Decoration(new Area(x + 4, content.y(), content.right() - x - 4, ActionButton.HEIGHT), (brush, area) ->
                brush.fit(text(amount == Amount.ONE ? "click" : "hold"), area.x(), area.y() + 4, area.width(), Ink.OFF)));

        content = content.afterTop(SELECTOR);
        int wanted = size == Size.FULL ? 362 : size == Size.MEDIUM ? content.width() : 250;
        boolean effects = content.width() - wanted - GAP >= EFFECTS_MIN;
        rows = Arrays.stream(Stat.values()).map(stat -> new Row(stat, size != Size.COMPACT)).toList();
        widgets.add(new Panel(effects ? content.left(wanted) : content, true, text("title"),
                () -> text("points", StatPoints.free(player))).show(List.copyOf(rows)));
        if (effects) {
            widgets.add(new Panel(content.afterLeft(wanted + GAP), false, text("effects")).show(effects()));
        }
        return widgets;
    }

    private int spendable(Stat stat) {
        return Math.min(amount.points, StatPoints.room(player, stat));
    }

    /** La statistica sotto il mouse o scelta con la tastiera. */
    private @Nullable Stat previewed() {
        return rows.stream().filter(row -> row.hovered || row.button.isHoveredOrFocused()).map(row -> row.stat).findFirst().orElse(null);
    }

    private List<Block> effects() {
        var blocks = new ArrayList<Block>();
        for (Stat stat : Stat.values()) {
            for (Stat.Growth growth : stat.growths()) {
                String id = growth.attribute().getRegisteredName();
                Component name = text("effect." + id.substring(Math.max(id.lastIndexOf('.'), id.lastIndexOf(':')) + 1));
                blocks.add(Blocks.fixed(15, (brush, area) -> {
                    int points = StatPoints.of(player).in(stat);
                    int end = area.right();
                    int added = stat == previewed() ? spendable(stat) : 0;
                    if (added > 0) {
                        Component after = Component.literal(format(growth, points + added));
                        brush.right(after, end, area.y() + 2, Ink.GOOD);
                        end -= brush.font().width(after) + 10;
                        brush.text(Component.literal(">"), end, area.y() + 2, Ink.OFF);
                        end -= 4;
                    }
                    Component now = Component.literal(format(growth, points));
                    brush.right(now, end, area.y() + 2, Ink.TEXT);
                    brush.fit(name, area.x(), area.y() + 2, end - brush.font().width(now) - 6 - area.x(), Ink.MUTED);
                }));
            }
        }
        return blocks;
    }

    private static String format(Stat.Growth growth, int points) {
        double value = growth.at(points);
        if (growth.operation() != Operation.ADD_VALUE) return String.format(Locale.ROOT, "+%.0f%%", value * 100);
        return String.format(Locale.ROOT, Math.abs(value - Math.rint(value)) < 1e-6 ? "+%.0f" : "+%.1f", value);
    }

    private static Component text(String name, Object... arguments) {
        return Component.translatable("screen.crazypiece.stats." + name, arguments);
    }

    /** Una statistica con quanto vale, che cosa dà e il pulsante per alzarla. */
    private final class Row implements Block {
        private static final int BUTTON_WIDTH = 32;

        private final Stat stat;
        private final boolean described;
        private final Glide glide = new Glide();
        private final StyledButton button;
        private boolean hovered;

        /** @param described vero se c'è spazio per scrivere che cosa dà */
        private Row(Stat stat, boolean described) {
            this.stat = stat;
            this.described = described;
            this.button = new StyledButton(new Area(0, 0, BUTTON_WIDTH, ActionButton.HEIGHT), text("add", Texts.stat(stat)),
                    () -> PacketDistributor.sendToServer(new SpendPoints(stat, Math.max(spendable(stat), 1)))) {
                @Override
                boolean needsHold() {
                    return amount != Amount.ONE;
                }

                @Override
                void draw(Brush brush, Area area) {
                    active = StatPoints.room(player, stat) > 0;
                    int color = active ? brush.accent() : Ink.OFF;
                    boolean lit = active && isHoveredOrFocused();
                    brush.plate(area, 4, lit ? Ink.TEXT : Ink.mix(color, Ink.BASE, active ? 0 : 0.5f), lit ? Ink.mix(Ink.PANEL, color, 0.4f) : Ink.PANEL);
                    if (held() > 0) brush.fill(area.x() + 2, area.y() + 2, (area.width() - 4) * held(), area.height() - 4, Ink.GOLD);
                    int x = area.x() + area.width() / 2;
                    int y = area.y() + area.height() / 2;
                    int ink = held() > 0.5f ? Ink.BASE : active ? Ink.TEXT : Ink.OFF;
                    brush.fill(x - 3, y - 1, 7, 1, ink);
                    brush.fill(x, y - 4, 1, 7, ink);
                }
            };
        }

        @Override
        public int height(Font font, int width) {
            return described ? 34 : 24;
        }

        @Override
        public List<AbstractWidget> widgets() {
            return List.of(button);
        }

        @Override
        public void place(Area area) {
            button.setPosition(area.right() - BUTTON_WIDTH, area.y() + 2);
        }

        @Override
        public void draw(Brush brush, Area area, int mouseX, int mouseY) {
            hovered = area.contains(mouseX, mouseY);
            int color = Texts.color(stat);
            int points = StatPoints.of(player).in(stat);
            int right = area.right() - BUTTON_WIDTH - 9;
            if (stat == previewed()) {
                brush.across(area.x(), area.y() - 2, area.width() - BUTTON_WIDTH - 4, area.height() - 3, Ink.mix(Ink.PANEL, color, 0.22f), Ink.PANEL);
            }
            brush.down(area.x(), area.y() - 2, 2, area.height() - 3, color, Ink.mix(color, Ink.PANEL, 0.8f));
            brush.icon("icon/" + stat.getSerializedName(), area.x() + 5, area.y() - 1, color);
            Component value = Component.literal(points + " / " + StatPoints.max());
            brush.right(value, right, area.y() + 2, points > 0 ? Ink.GOLD : Ink.OFF);
            int left = area.x() + 25;
            brush.fit(Texts.stat(stat), left, area.y() + 2, right - left - brush.font().width(value) - 4, Ink.TEXT);
            int barTop = area.y() + 13;
            if (described) {
                Object[] amounts = stat.growths().stream().map(growth -> format(growth, points)).toArray();
                brush.fit(Component.translatable("stat.crazypiece." + stat.getSerializedName() + ".effect", amounts), left, area.y() + 12, right - left, Ink.OFF);
                barTop += 10;
            }
            brush.bar(left, barTop, right - left, glide.to((float) points / StatPoints.max()), color);
        }
    }
}
