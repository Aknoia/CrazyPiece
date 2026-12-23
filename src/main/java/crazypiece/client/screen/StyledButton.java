package crazypiece.client.screen;

import crazypiece.client.gui.Area;
import crazypiece.client.gui.Brush;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.CommonInputs;
import net.minecraft.network.chat.Component;

/** Base di ogni pulsante della schermata. Uno che non torna indietro si può chiedere di tenerlo premuto. */
abstract class StyledButton extends AbstractButton {
    private static final int HOLD_MILLIS = 700;

    private final Runnable action;
    /** Quando si è cominciato a tenere premuto; 0 se non si sta premendo. */
    private long heldSince;
    private boolean heldByKey;

    StyledButton(Area area, Component message, Runnable action) {
        super(area.x(), area.y(), area.width(), area.height(), message);
        this.action = action;
    }

    abstract void draw(Brush brush, Area area);

    /** Vero se per confermare non basta un clic. */
    boolean needsHold() {
        return false;
    }

    /** Da 0 a 1, quanto manca a confermare tenendo premuto. */
    final float held() {
        return heldSince == 0 ? 0 : Math.min((float) (Util.getMillis() - heldSince) / HOLD_MILLIS, 1);
    }

    @Override
    public final void onPress() {
        action.run();
    }

    @Override
    public final void onClick(double mouseX, double mouseY) {
        press(false);
    }

    @Override
    public final boolean keyPressed(int key, int scanCode, int modifiers) {
        if (!active || !visible || !CommonInputs.selected(key)) return false;
        // Un tasto tenuto giù si ripete: vale solo la prima volta.
        if (heldSince == 0) {
            playDownSound(Minecraft.getInstance().getSoundManager());
            press(true);
        }
        return true;
    }

    private void press(boolean byKey) {
        if (!needsHold()) {
            onPress();
            return;
        }
        heldSince = Util.getMillis();
        heldByKey = byKey;
    }

    @Override
    public final boolean keyReleased(int key, int scanCode, int modifiers) {
        heldSince = 0;
        return false;
    }

    @Override
    public final void onRelease(double mouseX, double mouseY) {
        heldSince = 0;
    }

    @Override
    protected final void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (heldSince != 0 && (!active || !needsHold() || (heldByKey ? !isFocused() : !isHovered()))) heldSince = 0;
        if (held() == 1) {
            heldSince = 0;
            onPress();
        }
        FrameScreen.paint(graphics, brush -> draw(brush, new Area(getX(), getY(), width, height)));
    }

    @Override
    protected final void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
