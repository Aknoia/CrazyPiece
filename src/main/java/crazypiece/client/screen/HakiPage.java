package crazypiece.client.screen;

import crazypiece.client.ClientMoves;
import crazypiece.client.gui.Area;
import crazypiece.client.gui.Brush;
import crazypiece.client.gui.Ink;
import crazypiece.haki.Haki;
import crazypiece.haki.HakiForm;
import crazypiece.haki.HakiType;
import crazypiece.level.Experience;
import crazypiece.move.Move;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/** Le tre Ambizioni, la catena delle forme di quella scelta e che cosa chiede ogni forma. */
final class HakiPage implements Page {
    private static final int GAP = 7;
    private static final int LINK = 10;

    private final LocalPlayer player = Texts.player();
    private HakiType type;
    /** La forma scelta; {@code null} è il tipo stesso, il primo anello della catena. */
    private @Nullable HakiForm form;
    private Panel chain;
    /** Dove si legge la forma scelta. Nella disposizione compatta sta sotto la catena, nello stesso pannello. */
    private @Nullable Panel detail;

    HakiPage() {
        this(HakiType.OBSERVATION);
    }

    HakiPage(HakiType type) {
        this.type = type;
    }

    @Override
    public Object watched() {
        return List.of(ClientMoves.all(), Experience.of(player).level());
    }

    @Override
    public List<KeyHint> keys() {
        return List.of(KeyHint.of("↑↓", "form"), KeyHint.of("←→", "column"));
    }

    @Override
    public List<AbstractWidget> layout(Area content, Size size) {
        var widgets = new ArrayList<AbstractWidget>();
        int typesWidth = switch (size) {
            case FULL -> 215;
            case MEDIUM -> 165;
            case COMPACT -> content.width() * 38 / 100;
        };
        Area left = content.left(typesWidth);
        int typesHeight = size == Size.FULL ? 100 : left.height();
        var types = new Panel(left.top(typesHeight), false, text("types"));
        types.show(Arrays.stream(HakiType.values()).map(each -> Blocks.of(new TypeButton(each), 3)).toList());
        widgets.add(types);
        if (size == Size.FULL) widgets.add(new Stage(left.afterTop(typesHeight + GAP), this::caption));

        Area rest = content.afterLeft(typesWidth + GAP);
        int chainWidth = size == Size.FULL ? 252 : size == Size.MEDIUM ? 205 : rest.width();
        chain = new Panel(rest.left(chainWidth), size == Size.COMPACT, Component.empty());
        widgets.add(chain);
        detail = size == Size.COMPACT ? null : new Panel(rest.afterLeft(chainWidth + GAP), true, Component.empty(),
                () -> Brush.upper(isKnown(form) ? text(form == null ? "awake" : "known") : text("locked")));
        if (detail != null) widgets.add(detail);
        refresh();
        return widgets;
    }

    private Stage.Caption caption() {
        return new Stage.Caption(Texts.haki(type), text("style." + type.getSerializedName()),
                Haki.isActive(player, type) ? text("on") : Haki.knows(player, type) ? text("off") : null);
    }

    private boolean isKnown(@Nullable HakiForm wanted) {
        return wanted == null ? Haki.knows(player, type) : wanted.isKnown(player);
    }

    /** Rifà catena e dettaglio dopo una scelta. */
    private void refresh() {
        var links = new ArrayList<Block>();
        links.add(Blocks.of(new FormButton(null), LINK));
        for (HakiForm each : HakiForm.values()) {
            if (each.type() == type) links.add(Blocks.of(new FormButton(each), LINK));
        }
        // Il tratto fra due anelli lo disegna quello di sopra: sotto l'ultimo non c'è nulla.
        if (detail == null) links.addAll(describe());
        else {
            links.add(Blocks.paragraph(text("order"), Ink.OFF));
            detail.setMessage(name(form));
            detail.show(describe());
        }
        chain.setMessage(Texts.haki(type));
        chain.show(links);
    }

    private Component name(@Nullable HakiForm wanted) {
        return wanted == null ? Component.translatable("move.crazypiece." + moveName(null)) : Texts.haki(wanted);
    }

    /** La mossa che usa una forma; {@code null} se agisce da sola. */
    private @Nullable String moveName(@Nullable HakiForm wanted) {
        if (wanted == null) {
            return switch (type) {
                case OBSERVATION -> "kenbunshoku";
                case ARMAMENT -> "busoshoku_koka";
                case CONQUEROR -> "haoshoku";
            };
        }
        return switch (wanted) {
            case EMISSION -> "ryuo";
            case INTERNAL_DESTRUCTION -> "naibu_hakai";
            case FUTURE_SIGHT -> null;
            case CONQUEROR_COAT -> "haoshoku_coat";
        };
    }

    private List<Block> describe() {
        var blocks = new ArrayList<Block>();
        int level = Experience.of(player).level();
        String typeKey = "haki.crazypiece." + type.getSerializedName();
        String moveName = moveName(form);
        if (form == null) blocks.add(Blocks.paragraph(Component.translatable(typeKey + ".description"), Ink.TEXT));
        String use = moveName == null ? "haki.crazypiece.form.future_sight.description" : "move.crazypiece." + moveName + ".description";
        blocks.add(Blocks.paragraph(Component.translatable(use), form == null ? Ink.MUTED : Ink.TEXT));

        int wanted = form == null ? type.minLevel() : form.level();
        blocks.add(Blocks.heading(text("requirements")));
        blocks.add(Blocks.requirement(level >= wanted ? text("level", wanted) : text("level_now", wanted, level), level >= wanted));
        boolean awake = Haki.knows(player, type);
        blocks.add(Blocks.requirement(form == null ? Component.translatable(typeKey + ".awakening") : text("needs", Texts.haki(type)), awake));

        Optional<Move> move = ClientMoves.all().stream().filter(each -> each.name().equals(moveName)).findFirst();
        if (move.isPresent()) {
            blocks.add(Blocks.heading(Component.translatable("screen.crazypiece.moves.use")));
            blocks.addAll(MovesPage.timing(move.get()));
            blocks.add(Blocks.gap(5));
            blocks.add(Blocks.of(new ActionButton(Brush.upper(text("open_move")), ActionButton.Look.CONFIRM,
                    () -> PlayerScreen.goTo(new MovesPage(move.get()), "moves")), 0));
        } else if (!isKnown(form)) {
            blocks.add(Blocks.gap(5));
            blocks.add(Blocks.of(ActionButton.locked(Brush.upper(missing(form))), 0));
        }
        return blocks;
    }

    /** Che cosa manca per primo. */
    private Component missing(@Nullable HakiForm wanted) {
        int level = wanted == null ? type.minLevel() : wanted.level();
        if (wanted != null && !Haki.knows(player, type)) return text("needs_type");
        return Experience.of(player).level() < level ? text("needs_level", level) : text("needs_fight");
    }

    private static Component text(String name, Object... arguments) {
        return Component.translatable("screen.crazypiece.haki." + name, arguments);
    }

    private final class TypeButton extends StyledButton {
        private final HakiType target;

        private TypeButton(HakiType target) {
            super(new Area(0, 0, 0, 18), Texts.haki(target), () -> show(target));
            this.target = target;
        }

        @Override
        void draw(Brush brush, Area area) {
            boolean on = type == target;
            boolean known = Haki.knows(player, target);
            brush.fill(area.x() - 4, area.y(), area.width() + 8, 17, Ink.mix(Ink.ROW, brush.accent(), on ? 0.4f : isHoveredOrFocused() ? 0.2f : 0));
            if (on) brush.fill(area.x() - 4, area.y(), 2, 17, Ink.GOLD);
            brush.icon("icon/" + target.getSerializedName(), area.x(), area.y(), known ? Ink.HAKI : Ink.OFF);
            var forms = Arrays.stream(HakiForm.values()).filter(each -> each.type() == target).toList();
            long got = forms.stream().filter(each -> each.isKnown(player)).count() + (known ? 1 : 0);
            Component count = Component.literal(got + "/" + (forms.size() + 1));
            brush.right(count, area.right(), area.y() + 5, on ? Ink.GOLD : Ink.MUTED);
            brush.fit(getMessage(), area.x() + 20, area.y() + 5, area.width() - 26 - brush.font().width(count), known ? Ink.TEXT : Ink.OFF);
        }
    }

    private void show(HakiType wanted) {
        if (type == wanted) return;
        type = wanted;
        form = null;
        refresh();
    }

    /** Un anello della catena. */
    private final class FormButton extends StyledButton {
        private final @Nullable HakiForm target;

        private FormButton(@Nullable HakiForm target) {
            super(new Area(0, 0, 0, 28), name(target), () -> {
                form = target;
                refresh();
            });
            this.target = target;
        }

        @Override
        void draw(Brush brush, Area area) {
            boolean on = form == target;
            boolean known = isKnown(target);
            int body = on ? Ink.mix(Ink.ROW, brush.accent(), 0.45f) : known ? Ink.mix(Ink.ROW, Ink.GOOD, 0.12f) : Ink.mix(Ink.ROW, Ink.BASE, 0.5f);
            if (target != null) {
                brush.fill(area.x() + 9, area.y() - LINK, 1, LINK, Ink.OFF);
                brush.fill(area.x() + 12, area.y() - LINK, 1, LINK, Ink.OFF);
            }
            brush.slant(new Area(area.x() - 4, area.y(), area.width() + 8, 28), isHoveredOrFocused() && !on ? Ink.mix(body, brush.accent(), 0.2f) : body);
            if (on) brush.fill(area.x() - 3, area.bottom() - 2, area.width(), 2, Ink.GOLD);
            if (known) brush.diamond(area.x() + 11, area.y() + 14, 4.5f, Ink.GOOD);
            else brush.lock(area.x() + 7, area.y() + 9, on ? Ink.TEXT : Ink.OFF);
            brush.fit(getMessage(), area.x() + 24, area.y() + 5, area.width() - 28, known || on ? Ink.TEXT : Ink.OFF);
            Component state = known ? text(target == null ? "awake" : "known") : missing(target);
            brush.fit(state, area.x() + 24, area.y() + 16, area.width() - 28, known ? Ink.GOOD : on ? Ink.GOLD : Ink.OFF);
        }
    }
}
