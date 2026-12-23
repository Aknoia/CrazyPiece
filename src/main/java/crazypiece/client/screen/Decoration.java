package crazypiece.client.screen;

import crazypiece.client.gui.Area;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.CommonComponents;

/** Si vede soltanto: non riceve clic né tastiera. */
class Decoration extends AbstractWidget {
    private final Blocks.Drawing drawing;

    Decoration(Area area, Blocks.Drawing drawing) {
        super(area.x(), area.y(), area.width(), area.height(), CommonComponents.EMPTY);
        this.drawing = drawing;
        active = false;
    }

    final Area area() {
        return new Area(getX(), getY(), width, height);
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        FrameScreen.paint(graphics, brush -> drawing.draw(brush, area()));
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {}
}
