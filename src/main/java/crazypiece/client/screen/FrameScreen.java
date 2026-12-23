package crazypiece.client.screen;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import crazypiece.client.gui.Area;
import crazypiece.client.gui.Brush;
import crazypiece.client.gui.Ink;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * La cornice di ogni schermata della mod: scala, sfondo, tasti in fondo e scorrimento. Il contenuto lo dispone una {@link Page}.
 * Usa una scala sua, perché quella automatica di Minecraft lascerebbe un quarto dello spazio, e la rimette a posto chiudendosi.
 */
public abstract class FrameScreen extends Screen {
    private static final int FULL_WIDTH = 853;
    private static final int FULL_HEIGHT = 480;
    private static final int MIN_SCALE = 2;

    private Object watched;
    private List<Panel> panels = List.of();
    private Page.Size size;

    FrameScreen(Component title) {
        super(title);
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener((RenderTooltipEvent.Color event) -> {
            if (!(Minecraft.getInstance().screen instanceof FrameScreen screen)) return;
            event.setBackground(Ink.fade(Ink.PANEL, 0.97f));
            event.setBorderStart(screen.accent());
            event.setBorderEnd(Ink.VIOLET);
        });
    }

    /** Disegna nel colore della schermata aperta. */
    static void paint(GuiGraphics graphics, Consumer<Brush> drawing) {
        Brush.paint(graphics, Minecraft.getInstance().screen instanceof FrameScreen screen ? screen.accent() : Ink.MUTED, drawing);
    }

    abstract int accent();

    abstract Page page();

    /** Mette ciò che sta sopra la pagina e dice dove la pagina comincia. */
    abstract int addTop();

    abstract void drawHeader(Brush brush);

    // ---- scala

    /** Il numero intero più grande che lascia abbastanza spazio, senza superare la scala automatica di Minecraft. */
    private void useOwnScale() {
        Window window = minecraft.getWindow();
        int scale = Math.min(window.getWidth() / FULL_WIDTH, window.getHeight() / FULL_HEIGHT);
        window.setGuiScale(Math.min(Math.max(scale, MIN_SCALE), window.calculateScale(0, minecraft.isEnforceUnicode())));
        width = window.getGuiScaledWidth();
        height = window.getGuiScaledHeight();
    }

    @Override
    public void removed() {
        Window window = minecraft.getWindow();
        window.setGuiScale(window.calculateScale(minecraft.options.guiScale().get(), minecraft.isEnforceUnicode()));
    }

    // ---- disposizione

    final Page.Size size() {
        return size;
    }

    final boolean compact() {
        return size == Page.Size.COMPACT;
    }

    final int margin() {
        return compact() ? 6 : 13;
    }

    final int headerTop() {
        return compact() ? 5 : 13;
    }

    @Override
    protected final void init() {
        useOwnScale();
        size = Page.Size.of(width);
        int top = addTop();
        int bottom = height - (compact() ? 6 : 32);
        watched = page().watched();
        var widgets = page().layout(new Area(margin(), top, width - 2 * margin(), bottom - top), size);
        panels = widgets.stream().filter(Panel.class::isInstance).map(Panel.class::cast).toList();
        widgets.forEach(this::addRenderableWidget);
    }

    /** Ciò che si vede può cambiare a schermata aperta. */
    @Override
    public void tick() {
        if (!page().watched().equals(watched)) rebuildWidgets();
    }

    // ---- disegno

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        paint(graphics, brush -> {
            int accent = brush.accent();
            brush.down(0, 0, width, height * 0.8f, Ink.mix(Ink.BASE, accent, 0.17f), Ink.BASE);
            brush.fill(0, height * 0.8f, width, height * 0.2f, Ink.BASE);
            brush.oval(width * 0.15f, height * 0.5f, width * 0.4f, width * 0.4f, Ink.fade(accent, 0.19f), Ink.fade(accent, 0));
            drawHeader(brush);
            if (!compact()) drawFooter(brush);
        });
    }

    /** Ciò che si può spendere, accanto al bordo destro o a un altro riquadro. Restituisce dove comincia. */
    final int drawChip(Brush brush, int end, Component name, Component amount) {
        int y = headerTop() + (compact() ? 0 : 2);
        int chip = Math.max(font.width(amount), font.width(name)) + 12;
        brush.plate(new Area(end - chip, y, chip, 22), 3, Ink.mix(brush.accent(), Ink.BASE, 0.2f), Ink.PANEL);
        brush.right(name, end - 5, y + 3, Ink.MUTED);
        brush.right(amount, end - 5, y + 12, Ink.GOLD);
        return end - chip;
    }

    void drawFooter(Brush brush) {
        int y = height - 23;
        brush.fill(margin(), height - 28, width - 2 * margin(), 1, Ink.mix(brush.accent(), Ink.BASE, 0.4f));
        var keys = new ArrayList<Page.KeyHint>();
        keys.add(Page.KeyHint.of("ESC", "close"));
        keys.addAll(page().keys());
        if (panels.stream().anyMatch(Panel::canScroll)) {
            keys.add(new Page.KeyHint(Component.translatable("screen.crazypiece.key.pages"), Component.translatable("screen.crazypiece.key.scroll")));
        }
        int x = margin();
        for (Page.KeyHint key : keys) {
            x += brush.keycap(key.key(), x, y) + 5;
            brush.text(key.action(), x, y + 2, Ink.MUTED);
            x += font.width(key.action()) + 12;
        }
    }

    // ---- tasti

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        switch (key) {
            case InputConstants.KEY_PAGEUP -> scroll(-1);
            case InputConstants.KEY_PAGEDOWN -> scroll(1);
            default -> {
                return super.keyPressed(key, scanCode, modifiers);
            }
        }
        return true;
    }

    /** Vero mentre si scrive in una casella: allora le lettere non sono comandi. */
    final boolean isTyping() {
        GuiEventListener focused = getFocused();
        while (focused instanceof ContainerEventHandler container) focused = container.getFocused();
        return focused instanceof EditBox;
    }

    /** Scorre il pannello sotto il mouse o, se lì non serve, il primo che può. */
    private void scroll(int pages) {
        Window window = minecraft.getWindow();
        double mouseX = minecraft.mouseHandler.xpos() * width / window.getScreenWidth();
        double mouseY = minecraft.mouseHandler.ypos() * height / window.getScreenHeight();
        panels.stream().filter(Panel::canScroll).min((a, b) ->
                Boolean.compare(b.isMouseOver(mouseX, mouseY), a.isMouseOver(mouseX, mouseY))).ifPresent(panel -> panel.scrollPages(pages));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
