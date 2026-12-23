package crazypiece.client.screen;

import crazypiece.client.gui.Area;
import crazypiece.client.gui.Ink;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractContainerWidget;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Una testata e dei blocchi impilati. Se non entrano, scorre: sposta con sé i pulsanti e ignora i clic su quelli nascosti. */
final class Panel extends AbstractContainerWidget {
    private static final int HEADER = 27;
    private static final int MARGIN = 9;
    private static final int WHEEL = 20;

    private final Font font = Minecraft.getInstance().font;
    private final boolean main;
    private final Supplier<Component> end;
    private List<Block> blocks = List.of();
    private List<AbstractWidget> widgets = List.of();
    private int scroll;

    /**
     * @param main vero solo per il pannello più importante della pagina
     * @param end  scritto a destra nella testata; può dare {@code null}
     */
    Panel(Area area, boolean main, Component title, Supplier<@Nullable Component> end) {
        super(area.x(), area.y(), area.width(), area.height(), title);
        this.main = main;
        this.end = end;
    }

    Panel(Area area, boolean main, Component title) {
        this(area, main, title, () -> null);
    }

    /** Cambia il contenuto e torna in cima. */
    Panel show(List<Block> content) {
        blocks = List.copyOf(content);
        widgets = blocks.stream().flatMap(block -> block.widgets().stream()).toList();
        scroll = 0;
        setFocused(null);
        place();
        return this;
    }

    /** La parte che scorre. */
    private Area view() {
        return new Area(getX() + MARGIN, getY() + HEADER - 5, width - 2 * MARGIN, height - HEADER + 1);
    }

    /** Mette ogni blocco al suo posto e restituisce dove si trovano. */
    private List<Area> place() {
        Area view = view();
        var areas = new ArrayList<Area>();
        int top = view.y() + 5 - scroll;
        for (Block block : blocks) {
            var area = new Area(view.x(), top, view.width(), block.height(font, view.width()));
            block.place(area);
            areas.add(area);
            top = area.bottom();
        }
        return areas;
    }

    private int maxScroll() {
        Area view = view();
        int content = blocks.stream().mapToInt(block -> block.height(font, view.width())).sum();
        return Math.max(content + 7 - view.height(), 0);
    }

    boolean canScroll() {
        return maxScroll() > 0;
    }

    void scrollBy(int amount) {
        scroll = Mth.clamp(scroll + amount, 0, maxScroll());
        place();
    }

    void scrollPages(int pages) {
        scrollBy(pages * (view().height() - WHEEL));
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        scrollBy(0);
        Area view = view();
        FrameScreen.paint(graphics, brush -> brush.frame(new Area(getX(), getY(), width, height), main, getMessage(), end.get()));
        List<Area> areas = place();
        graphics.enableScissor(getX() + 1, view.y(), getRight() - 1, view.bottom());
        FrameScreen.paint(graphics, brush -> {
            for (int i = 0; i < areas.size(); i++) {
                Area area = areas.get(i);
                if (area.bottom() > view.y() && area.y() < view.bottom()) blocks.get(i).draw(brush, area, mouseX, mouseY);
            }
        });
        for (AbstractWidget widget : widgets) widget.render(graphics, mouseX, mouseY, partialTick);
        graphics.disableScissor();
        int max = maxScroll();
        if (max == 0) return;
        FrameScreen.paint(graphics, brush -> {
            int track = view.height() - 6;
            int thumb = Math.max(track * view.height() / (view.height() + max), 10);
            brush.fill(getRight() - 5, view.y() + 1, 2, track, Ink.ROW);
            brush.fill(getRight() - 5, view.y() + 1 + (track - thumb) * (float) scroll / max, 2, thumb, brush.accent());
        });
    }

    @Override
    public List<? extends GuiEventListener> children() {
        return widgets;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return view().contains(mouseX, mouseY) && super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (!canScroll()) return false;
        scrollBy((int) Math.round(-scrollY * WHEEL));
        return true;
    }

    /** Chi ci arriva con la tastiera deve vedere che cosa ha scelto. */
    @Override
    public void setFocused(@Nullable GuiEventListener wanted) {
        // Un clic può cambiare il contenuto: il pulsante appena premuto allora non c'è più.
        super.setFocused(widgets.contains(wanted) ? wanted : null);
        if (!(getFocused() instanceof AbstractWidget widget)) return;
        Area view = view();
        if (widget.getY() < view.y() + 5) scrollBy(widget.getY() - view.y() - 5);
        else if (widget.getBottom() > view.bottom() - 5) scrollBy(widget.getBottom() - view.bottom() + 5);
    }

    @Override
    public NarrationPriority narrationPriority() {
        return isFocused() ? NarrationPriority.FOCUSED : isHovered() ? NarrationPriority.HOVERED : NarrationPriority.NONE;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        if (getFocused() instanceof NarratableEntry entry) entry.updateNarration(output);
        else output.add(NarratedElementType.TITLE, getMessage());
    }
}
