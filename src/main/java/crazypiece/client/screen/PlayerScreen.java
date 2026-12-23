package crazypiece.client.screen;

import com.mojang.blaze3d.platform.InputConstants;
import crazypiece.client.gui.Area;
import crazypiece.client.gui.Brush;
import crazypiece.client.gui.Glide;
import crazypiece.client.gui.Ink;
import crazypiece.fruit.DevilFruit;
import crazypiece.fruit.DevilFruits;
import crazypiece.level.Experience;
import crazypiece.level.StatPoints;
import crazypiece.money.Belly;
import crazypiece.money.Wallet;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

import java.util.EnumMap;
import java.util.Map;

/**
 * La schermata del giocatore: titolo, linguette e pagine, dentro la cornice di {@link FrameScreen}.
 */
public final class PlayerScreen extends FrameScreen {
    /** Restano da un'apertura all'altra, finché si è nello stesso mondo. */
    private static Section section = Section.CHARACTER;
    private static final Map<Section, Integer> OPEN_PAGES = new EnumMap<>(Section.class);
    /** Il colore sfuma da una sezione all'altra. */
    private static int fromColor = section.color;
    private static Glide blend = new Glide();

    private final KeyMapping openKey;
    private Page page;

    /** @param openKey il tasto che l'ha aperta, che serve anche a chiuderla */
    public PlayerScreen(KeyMapping openKey) {
        super(Component.translatable("screen.crazypiece.player"));
        this.openKey = openKey;
        this.page = entry().open().get();
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> {
            section = Section.CHARACTER;
            OPEN_PAGES.clear();
        });
    }

    private static Section.Entry entry() {
        return section.pages.get(OPEN_PAGES.getOrDefault(section, 0));
    }

    @Override
    int accent() {
        return Ink.mix(fromColor, section.color, blend.to(1));
    }

    @Override
    Page page() {
        return page;
    }

    void open(Section wanted, int pageIndex) {
        open(wanted, pageIndex, wanted.pages.get(pageIndex).open().get());
    }

    private void open(Section wanted, int pageIndex, Page wantedPage) {
        if (wanted != section) {
            fromColor = accent();
            blend = new Glide();
            blend.to(0);
        }
        section = wanted;
        OPEN_PAGES.put(wanted, pageIndex);
        page = wantedPage;
        rebuildWidgets();
    }

    /** Apre una pagina dall'interno di un'altra. */
    static void goTo(Page wantedPage, String name) {
        if (!(Minecraft.getInstance().screen instanceof PlayerScreen screen)) return;
        for (Section each : Section.values()) {
            for (int i = 0; i < each.pages.size(); i++) {
                if (each.pages.get(i).name().equals(name)) {
                    screen.open(each, i, wantedPage);
                    return;
                }
            }
        }
    }

    private void step(int sections) {
        Section[] all = Section.values();
        Section next = all[Math.floorMod(section.ordinal() + sections, all.length)];
        open(next, OPEN_PAGES.getOrDefault(next, 0));
    }

    // ---- disposizione

    private int tabsTop() {
        return headerTop() + (compact() ? 24 : 32);
    }

    private int tabWidth() {
        return switch (size()) {
            case FULL -> 122;
            case MEDIUM -> 104;
            case COMPACT -> 98;
        };
    }

    private int firstTab() {
        return margin() + (compact() ? 0 : 17);
    }

    @Override
    int addTop() {
        int x = firstTab();
        for (Section each : Section.values()) {
            addRenderableWidget(new TabButton(each, new Area(x, tabsTop() - 1, tabWidth(), 20)));
            x += tabWidth() + 3;
        }
        int pillsTop = tabsTop() + (compact() ? 21 : 23);
        x = margin();
        for (int i = 0; i < section.pages.size(); i++) {
            Component title = section.pages.get(i).title();
            var pill = new PillButton(i, title, new Area(x, pillsTop, Brush.pillWidth(font, title), 13));
            addRenderableWidget(pill);
            x += pill.getWidth() + 5;
        }
        return pillsTop + (compact() ? 17 : 20);
    }

    // ---- disegno

    @Override
    void drawHeader(Brush brush) {
        int accent = brush.accent();
        int y = headerTop();
        Component title = section.title();
        int titleEnd = 32 + 2 * font.width(Brush.upper(title));
        int plate = switch (size()) {
            case FULL -> Math.max(288, titleEnd + 12);
            case MEDIUM -> Math.max(214, titleEnd + 12);
            case COMPACT -> titleEnd + 8;
        };
        brush.plate(new Area(-8, y, plate + 8, compact() ? 20 : 26), 5, accent, Ink.mix(Ink.PANEL, accent, 0.22f));
        brush.pill(Component.literal("0" + (section.ordinal() + 1)), 5, y + (compact() ? 4 : 6), true);
        brush.title(title, 32, y + (compact() ? 3 : 5), Ink.TEXT);
        if (size() == Page.Size.FULL) brush.fit(section.summary(), titleEnd + 8, y + 10, plate - titleEnd - 16, Ink.MUTED);

        var player = minecraft.player;
        int chipLeft = drawChip(brush, width - margin(), Component.translatable("screen.crazypiece.tp"), Component.literal("" + StatPoints.free(player)));
        chipLeft = drawChip(brush, chipLeft - 4, Component.translatable("screen.crazypiece.belly"), Belly.number(Wallet.of(player)));
        if (compact()) return;

        int left = plate + 8;
        int room = chipLeft - 5 - left;
        brush.plate(new Area(left, y + 2, room, 22), 3, accent, Ink.PANEL);
        brush.fit(player.getName(), left + 6, y + 5, room - 12, Ink.TEXT);
        Component level = Component.translatable("screen.crazypiece.identity.level", Experience.of(player).level());
        brush.text(level, left + 6, y + 14, Ink.MUTED);
        DevilFruit fruit = DevilFruit.of(player);
        if (fruit == null) return;
        int fruitLeft = left + 6 + font.width(level) + 8;
        brush.fit(DevilFruits.stackOf(fruit).getHoverName(), fruitLeft, y + 14, left + room - 6 - fruitLeft, fruit.color());
    }

    @Override
    void drawFooter(Brush brush) {
        super.drawFooter(brush);
        brush.keycap(Component.literal("Q"), margin(), tabsTop() + 3);
        brush.keycap(Component.literal("E"), firstTab() + Section.values().length * (tabWidth() + 3), tabsTop() + 3);
    }

    // ---- tasti

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (isTyping()) return super.keyPressed(key, scanCode, modifiers);
        if (openKey.matches(key, scanCode)) {
            onClose();
            return true;
        }
        if (key >= InputConstants.KEY_1 && key <= InputConstants.KEY_9) {
            page.number(key - InputConstants.KEY_1 + 1);
            return true;
        }
        switch (key) {
            case InputConstants.KEY_Q -> step(-1);
            case InputConstants.KEY_E -> step(1);
            default -> {
                return super.keyPressed(key, scanCode, modifiers);
            }
        }
        return true;
    }

    /** La linguetta di una sezione. Quella aperta è un po' più alta e piena di colore. */
    private static final class TabButton extends StyledButton {
        private final Section target;

        private TabButton(Section target, Area area) {
            super(area, target.title(), () -> {
                if (Minecraft.getInstance().screen instanceof PlayerScreen screen && section != target) {
                    screen.open(target, OPEN_PAGES.getOrDefault(target, 0));
                }
            });
            this.target = target;
        }

        @Override
        void draw(Brush brush, Area area) {
            boolean on = section == target;
            Area shape = on ? area : new Area(area.x(), area.y() + 1, area.width(), 17);
            int edge = on ? Ink.mix(target.color, Ink.TEXT, 0.4f) : isHoveredOrFocused() ? target.color : Ink.mix(target.color, Ink.BASE, 0.4f);
            brush.plate(shape, 4, edge, on ? target.color : Ink.mix(Ink.PANEL, target.color, isHoveredOrFocused() ? 0.25f : 0));
            brush.icon("icon/" + target.key(), shape.x() + 4, shape.y() + 1, on ? Ink.BASE : target.color);
            brush.fit(Brush.upper(getMessage()), shape.x() + 22, shape.y() + 5, area.width() - 26, on ? Ink.BASE : Ink.TEXT);
            if (target.hasNews()) brush.diamond(shape.right() - 4, shape.y() + 1, 3.5f, Ink.GOLD);
        }
    }

    /** Una pagina della sezione aperta. */
    private static final class PillButton extends StyledButton {
        private final int index;

        private PillButton(int index, Component title, Area area) {
            super(area, title, () -> {
                if (Minecraft.getInstance().screen instanceof PlayerScreen screen && OPEN_PAGES.getOrDefault(section, 0) != index) {
                    screen.open(section, index);
                }
            });
            this.index = index;
        }

        @Override
        void draw(Brush brush, Area area) {
            brush.pill(getMessage(), area.x(), area.y(), OPEN_PAGES.getOrDefault(section, 0) == index);
            if (isHoveredOrFocused()) brush.fill(area.x() + 4, area.bottom(), area.width() - 8, 1, Ink.TEXT);
        }
    }
}
