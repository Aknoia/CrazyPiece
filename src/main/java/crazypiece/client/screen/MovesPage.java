package crazypiece.client.screen;

import crazypiece.client.ClientMoves;
import crazypiece.client.gui.Area;
import crazypiece.client.gui.Brush;
import crazypiece.client.gui.Ink;
import crazypiece.fruit.DevilFruit;
import crazypiece.move.Move;
import crazypiece.move.QuickSlots;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/** Tutte le mosse conosciute, divise per origine: l'elenco, quella scelta e le sei caselle rapide. */
final class MovesPage implements Page {
    private static final int GAP = 7;
    private static final int STRIP = 18;
    private static final int SLOTS = 45;

    private enum Source { FRUIT, HAKI }

    private Source source = Source.FRUIT;
    private @Nullable Move selected;
    private @Nullable Panel detail;

    MovesPage() {
        this(ClientMoves.chosen().orElse(null));
    }

    MovesPage(@Nullable Move selected) {
        this.selected = selected;
        if (selected != null) source = sourceOf(selected);
    }

    private static Source sourceOf(Move move) {
        DevilFruit fruit = DevilFruit.of(Texts.player());
        return fruit != null && fruit.moves().contains(move) ? Source.FRUIT : Source.HAKI;
    }

    private static List<Move> movesOf(Source source) {
        return ClientMoves.all().stream().filter(move -> sourceOf(move) == source).toList();
    }

    @Override
    public Object watched() {
        return ClientMoves.all();
    }

    @Override
    public List<KeyHint> keys() {
        return List.of(KeyHint.of("↑↓", "choose"), KeyHint.of("1-6", "slot"));
    }

    @Override
    public void number(int number) {
        if (selected != null && number <= QuickSlots.COUNT) put(number - 1);
    }

    private void put(int slot) {
        ClientMoves.putInSlot(slot, Optional.of(selected));
        ClientMoves.chooseSlot(slot);
    }

    @Override
    public List<AbstractWidget> layout(Area content, Size size) {
        var widgets = new ArrayList<AbstractWidget>();
        if (ClientMoves.all().isEmpty()) {
            selected = null;
            return List.of(new Panel(content, true, text("title")).show(List.of(Blocks.paragraph(text("none"), Ink.MUTED))));
        }
        if (movesOf(source).isEmpty()) source = source == Source.FRUIT ? Source.HAKI : Source.FRUIT;
        List<Move> moves = movesOf(source);
        if (selected == null || !moves.contains(selected)) selected = moves.getFirst();

        if (size == Size.FULL) {
            widgets.add(new Stage(content.left(280), this::caption));
            content = content.afterLeft(280 + GAP);
        }
        if (!movesOf(Source.FRUIT).isEmpty() && !movesOf(Source.HAKI).isEmpty()) {
            int width = (content.width() - 4) / 2;
            for (Source each : Source.values()) {
                widgets.add(new SourceButton(each, new Area(content.x() + each.ordinal() * (width + 4), content.y(), width, STRIP)));
            }
            content = content.afterTop(STRIP + 5);
        }
        int slotsHeight = size == Size.COMPACT ? Brush.TILE + 4 : SLOTS;
        Area slots = content.afterTop(content.height() - slotsHeight);
        content = content.top(content.height() - slotsHeight - 6);

        int listWidth = size == Size.FULL ? 270 : size == Size.MEDIUM ? 220 : content.width() * 45 / 100;
        Component title = source == Source.FRUIT ? Texts.fruit() : Component.translatable("screen.crazypiece.page.haki");
        var list = new Panel(content.left(listWidth), false, title, () -> Component.literal("" + moves.size()));
        var rows = moves.stream().map(MoveButton::new).toList();
        list.show(rows.stream().map(row -> Blocks.of(row, 2)).toList());
        list.setFocused(rows.get(moves.indexOf(selected)));
        list.setFocused(null);
        widgets.add(list);
        detail = new Panel(content.afterLeft(listWidth + GAP), true, Component.empty(), () -> size == Size.COMPACT ? null : Brush.upper(state()));
        select(selected);
        widgets.add(detail);

        if (size != Size.COMPACT) {
            widgets.add(new Decoration(slots, (brush, area) -> brush.plate(area, 4, Ink.mix(brush.accent(), Ink.BASE, 0.3f), Ink.PANEL)));
        }
        int cell = slots.width() / QuickSlots.COUNT;
        for (int slot = 0; slot < QuickSlots.COUNT; slot++) {
            widgets.add(new SlotButton(slot, new Area(slots.x() + slot * cell + (cell > 70 ? 5 : (cell - Brush.TILE) / 2),
                    slots.y() + (slotsHeight - Brush.TILE) / 2, cell > 70 ? cell - 6 : Brush.TILE, Brush.TILE)));
        }
        return widgets;
    }

    private Stage.Caption caption() {
        return new Stage.Caption(ClientMoves.name(selected),
                source == Source.FRUIT ? Texts.fruit() : Component.translatable("screen.crazypiece.page.haki"), state());
    }

    private Component state() {
        int left = ClientMoves.cooldown(selected);
        return left == 0 ? text("ready") : Component.literal((left + 19) / 20 + " s");
    }

    private void select(Move move) {
        selected = move;
        String key = "move.crazypiece." + move.name();
        var blocks = new ArrayList<Block>();
        if (I18n.exists(key + ".description")) blocks.add(Blocks.paragraph(Component.translatable(key + ".description"), Ink.TEXT));
        if (I18n.exists(key + ".source")) blocks.add(Blocks.paragraph(Component.translatable(key + ".source"), Ink.OFF));
        blocks.add(Blocks.heading(text("use")));
        blocks.addAll(timing(move));
        blocks.add(Blocks.row(text("slot"), () -> {
            int slot = slotOf(move);
            return slot < 0 ? new Blocks.Value(text("no_slot"), Ink.OFF) : new Blocks.Value(Component.literal("" + (slot + 1)), Ink.GOLD);
        }));
        blocks.add(Blocks.gap(5));
        blocks.add(Blocks.of(new ActionButton(Component.empty(), ActionButton.Look.CONFIRM, this::confirm) {
            @Override
            public Component getMessage() {
                int slot = slotOf(move);
                return Brush.upper(slot < 0 ? text("put", targetSlot() + 1) : text("remove", slot + 1));
            }
        }, 0));
        detail.setMessage(ClientMoves.name(move));
        detail.show(blocks);
    }

    /** Come si usa e quanto si aspetta dopo. Serve anche alla pagina dell'Haki. */
    static List<Block> timing(Move move) {
        var rows = new ArrayList<Block>();
        String kind = switch (move) {
            case Move.Charged ignored -> "charged";
            case Move.Sustained ignored -> "sustained";
            default -> "quick";
        };
        rows.add(Blocks.row(text("kind"), () -> new Blocks.Value(text("kind." + kind), Ink.TEXT)));
        if (move instanceof Move.Charged) rows.add(Blocks.row(text("full_charge"), () -> new Blocks.Value(Texts.seconds(move.windup()), Ink.TEXT)));
        if (move instanceof Move.Sustained sustained) {
            rows.add(Blocks.row(text("lasts"), () -> new Blocks.Value(Texts.seconds(sustained.maxTicks()), Ink.TEXT)));
        }
        rows.add(Blocks.row(text("cooldown"), () -> new Blocks.Value(Texts.seconds(move.cooldown()), Ink.TEXT)));
        return rows;
    }

    private static int slotOf(Move move) {
        return ClientMoves.slots().indexOf(Optional.of(move));
    }

    /** La prima casella vuota o, se sono tutte piene, quella scelta. */
    private static int targetSlot() {
        var slots = ClientMoves.slots();
        return IntStream.range(0, slots.size()).filter(slot -> slots.get(slot).isEmpty()).findFirst().orElse(ClientMoves.chosenSlot());
    }

    private void confirm() {
        int slot = slotOf(selected);
        if (slot < 0) put(targetSlot());
        else ClientMoves.putInSlot(slot, Optional.empty());
    }

    private static Component text(String name, Object... arguments) {
        return Component.translatable("screen.crazypiece.moves." + name, arguments);
    }

    /** Da dove vengono le mosse dell'elenco. */
    private final class SourceButton extends StyledButton {
        private final Source target;

        private SourceButton(Source target, Area area) {
            super(area, target == Source.FRUIT ? Component.translatable("screen.crazypiece.page.fruit")
                    : Component.translatable("screen.crazypiece.page.haki"), () -> {
                if (source != target) PlayerScreen.goTo(new MovesPage(movesOf(target).getFirst()), "moves");
            });
            this.target = target;
        }

        @Override
        void draw(Brush brush, Area area) {
            boolean on = source == target;
            int accent = brush.accent();
            brush.fill(area.x(), area.y(), area.width(), area.height(), Ink.mix(Ink.ROW, accent, on ? 0.3f : isHoveredOrFocused() ? 0.15f : 0));
            brush.fill(area.x(), area.y(), area.width(), 1, Ink.mix(accent, Ink.BASE, on ? 0.2f : 0.6f));
            if (on) {
                brush.fill(area.x(), area.y(), 2, area.height(), Ink.GOLD);
                brush.fill(area.x(), area.bottom() - 2, area.width(), 2, Ink.GOLD);
            }
            brush.center(getMessage(), area.x(), area.y() + 5, area.width(), on ? Ink.TEXT : Ink.MUTED);
        }
    }

    private final class MoveButton extends StyledButton {
        private final Move move;

        private MoveButton(Move move) {
            super(new Area(0, 0, 0, 18), ClientMoves.name(move), () -> select(move));
            this.move = move;
        }

        /** Con le frecce basta arrivarci: il dettaglio segue. */
        @Override
        public void setFocused(boolean focused) {
            super.setFocused(focused);
            if (focused && move != selected) select(move);
        }

        @Override
        void draw(Brush brush, Area area) {
            boolean on = move == selected;
            int left = ClientMoves.cooldown(move);
            int slot = slotOf(move);
            Area shape = new Area(area.x() - 4, area.y(), area.width() + 6, 17);
            brush.slant(shape, on ? brush.accent() : isHovered() ? Ink.mix(Ink.ROW, brush.accent(), 0.25f) : Ink.ROW);
            if (on) brush.fill(shape.x() + 1, shape.bottom(), shape.width() - 5, 1, Ink.TEXT);
            brush.fill(area.x() + 3, area.y(), 18, 17, Ink.mix(Ink.PANEL, ClientMoves.color(move), 0.12f));
            brush.moveIcon(move, area.x() + 4, area.y());
            Component end = left > 0 ? Component.literal((left + 19) / 20 + " s") : slot >= 0 ? Component.literal("" + (slot + 1)) : Component.empty();
            brush.right(end, area.right() - 5, area.y() + 5, on ? Ink.BASE : left > 0 ? Ink.BAD : Ink.GOLD);
            brush.fit(getMessage(), area.x() + 26, area.y() + 5, area.width() - 36 - brush.font().width(end),
                    on ? Ink.BASE : left > 0 ? Ink.OFF : Ink.TEXT);
        }
    }

    /** Cliccarla ci mette la mossa scelta. */
    private final class SlotButton extends StyledButton {
        private final int slot;

        private SlotButton(int slot, Area area) {
            super(area, Component.empty(), () -> put(slot));
            this.slot = slot;
        }

        private Optional<Move> content() {
            var slots = ClientMoves.slots();
            return slots.isEmpty() ? Optional.empty() : slots.get(slot);
        }

        @Override
        public Component getMessage() {
            return Component.literal(slot + 1 + " ").append(content().map(ClientMoves::name).orElseGet(() -> text("slot_empty")));
        }

        @Override
        void draw(Brush brush, Area area) {
            boolean chosen = ClientMoves.chosenSlot() == slot;
            var content = content();
            brush.tile(content.orElse(null), slot + 1, area.x(), area.y(), chosen);
            if (isHoveredOrFocused()) brush.fill(area.x() + 4, area.bottom(), Brush.TILE - 8, 1, Ink.TEXT);
            if (area.width() == Brush.TILE) return;
            Component name = content.map(ClientMoves::name).orElseGet(() -> text("slot_empty"));
            brush.fit(name, area.x() + Brush.TILE + 4, area.y() + 10, area.width() - Brush.TILE - 6,
                    chosen ? Ink.GOLD : content.isEmpty() ? Ink.OFF : Ink.TEXT);
        }
    }
}
