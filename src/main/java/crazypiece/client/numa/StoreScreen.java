package crazypiece.client.numa;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import crazypiece.client.gui.Area;
import crazypiece.client.gui.Brush;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.bus.api.IEventBus;
import crazypiece.client.gui.Ink;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.minecraft.world.inventory.Slot;
import crazypiece.fruit.numa.Store;

/** Il deposito di Caribou, nello stile dei pannelli della mod. */
public final class StoreScreen extends AbstractContainerScreen<ChestMenu> {
    private static final int EDGE = 0xFF7A6243;

    public StoreScreen(ChestMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageHeight = 168;
        inventoryLabelY = imageHeight - 94;
    }

    public static void register(IEventBus modBus) {
        modBus.addListener((RegisterMenuScreensEvent event) -> event.register(Store.MENU.get(), StoreScreen::new));
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        Brush.paint(graphics, EDGE, brush -> {
            brush.plate(new Area(leftPos - 4, topPos - 4, imageWidth + 8, imageHeight + 8), 6, EDGE, Ink.PANEL);
            for (Slot slot : menu.slots) {
                brush.fill(leftPos + slot.x - 1, topPos + slot.y - 1, 18, 18, Ink.fade(EDGE, 0.6f));
                brush.fill(leftPos + slot.x, topPos + slot.y, 16, 16, Ink.BASE);
            }
        });
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, Ink.TEXT, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, Ink.MUTED, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
