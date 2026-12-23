package crazypiece.client.screen;

import crazypiece.client.gui.Area;
import crazypiece.client.gui.Brush;
import crazypiece.client.gui.Ink;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/** Il personaggio sulla pedana, che segue il mouse, con sotto una targhetta. */
final class Stage extends Decoration {
    private static final int PLATE = 36;

    /** @param tag una parola sullo stato, sopra il bordo della targhetta */
    record Caption(Component title, Component line, @Nullable Component tag) {}

    private final Supplier<? extends LivingEntity> figure;
    private final Supplier<Caption> caption;

    /** Con il giocatore stesso. */
    Stage(Area area, Supplier<Caption> caption) {
        this(area, Texts::player, caption);
    }

    Stage(Area area, Supplier<? extends LivingEntity> figure, Supplier<Caption> caption) {
        super(area, (brush, whole) -> {});
        this.figure = figure;
        this.caption = caption;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        LivingEntity shown = figure.get();
        Area area = area();
        int floor = area.bottom() - PLATE - 4;
        // Un gigante deve stare sulla stessa pedana: si rimpicciolisce lui.
        float room = Math.min((floor - area.y() - 34) * 0.88f / shown.getBbHeight(), area.width() / 1.3f / Math.max(shown.getBbWidth() * 1.8f, 1));
        int size = Math.max(Math.round(room), 10);
        float centerX = area.x() + area.width() / 2f;
        float radiusX = Math.min(area.width() * 0.44f, 110);
        float radiusY = radiusX * 0.16f;
        int feet = Math.round(floor - radiusY - 5);

        FrameScreen.paint(graphics, brush -> {
            int accent = brush.accent();
            brush.oval(centerX, feet - size, area.width() * 0.5f, size * 1.3f, Ink.fade(accent, 0.16f), Ink.fade(accent, 0));
            brush.across(area.x(), feet - radiusY * 1.6f, area.width() / 2f, 1, Ink.fade(accent, 0), Ink.fade(accent, 0.4f));
            brush.across(centerX, feet - radiusY * 1.6f, area.width() / 2f, 1, Ink.fade(accent, 0.4f), Ink.fade(accent, 0));
            brush.oval(centerX, feet + 5, radiusX, radiusY, accent, Ink.mix(accent, Ink.BASE, 0.3f));
            int rim = Ink.mix(accent, Ink.TEXT, 0.4f);
            brush.oval(centerX, feet, radiusX, radiusY, rim, rim);
            brush.oval(centerX, feet, radiusX - 1.5f, radiusY - 1.2f, Ink.mix(Ink.PANEL, accent, 0.3f), Ink.PANEL);
        });

        int middle = feet - Math.round(shown.getBbHeight() / 2 * size);
        int reach = middle - area.y();
        // Una figura così grande finirebbe in parte dietro lo sfondo.
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 2 * size);
        InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, area.x(), middle - reach, area.right(), middle + reach,
                size, 0, mouseX, mouseY, shown);
        graphics.pose().popPose();

        FrameScreen.paint(graphics, brush -> drawCaption(brush, area));
    }

    private void drawCaption(Brush brush, Area area) {
        Caption shown = caption.get();
        int top = area.bottom() - PLATE;
        int accent = brush.accent();
        brush.plate(new Area(area.x(), top, area.width(), PLATE), 4, accent, Ink.mix(Ink.PANEL, accent, 0.2f));
        brush.fit(shown.title, area.x() + 8, top + 9, area.width() - 16, Ink.TEXT);
        brush.fit(shown.line, area.x() + 8, top + 22, area.width() - 16, Ink.MUTED);
        if (shown.tag == null) return;
        Component tag = Brush.upper(shown.tag);
        brush.pill(tag, area.right() - Brush.pillWidth(brush.font(), tag) - 6, top - 6, true);
    }
}
