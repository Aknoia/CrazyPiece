package crazypiece.client.screen;

import crazypiece.client.gui.Area;
import crazypiece.client.gui.Brush;
import crazypiece.client.gui.Ink;
import crazypiece.money.Belly;
import crazypiece.money.ExchangeAction;
import crazypiece.money.ExchangeView;
import crazypiece.money.Wallet;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

/** Lo scambio con un altro giocatore: la cornice dei personaggi, con lui sulla pedana. */
public final class ExchangeScreen extends FrameScreen {
    private static final int COLOR = 0xFFFFD34E;

    private final ExchangePage page;
    /** Vero quando lo ha chiuso il server: allora non c'è nulla da dirgli. */
    private boolean over;

    private ExchangeScreen(Player other, ExchangeView view) {
        super(Component.translatable("screen.crazypiece.exchange.title"));
        this.page = new ExchangePage(other, view);
    }

    public static void receive(ExchangeView view) {
        var minecraft = Minecraft.getInstance();
        if (minecraft.screen instanceof ExchangeScreen open) {
            if (view.open()) {
                open.page.update(view);
                return;
            }
            open.over = true;
            open.onClose();
        } else if (view.open() && minecraft.level.getEntity(view.other()) instanceof Player other) {
            minecraft.setScreen(new ExchangeScreen(other, view));
        }
    }

    @Override
    int accent() {
        return COLOR;
    }

    @Override
    Page page() {
        return page;
    }

    @Override
    int addTop() {
        return headerTop() + (compact() ? 27 : 34);
    }

    @Override
    public void tick() {
        super.tick();
        page.refresh();
    }

    /** Anche quando un'altra schermata prende il posto di questa, per esempio alla morte. */
    @Override
    public void removed() {
        super.removed();
        if (!over) PacketDistributor.sendToServer(ExchangeAction.leave());
        over = true;
    }

    @Override
    void drawHeader(Brush brush) {
        int accent = brush.accent();
        int y = headerTop();
        int plate = 22 + 2 * font.width(Brush.upper(title));
        brush.plate(new Area(-8, y, plate + 8, compact() ? 20 : 26), 5, accent, Ink.mix(Ink.PANEL, accent, 0.22f));
        brush.title(title, 13, y + (compact() ? 3 : 5), Ink.TEXT);
        drawChip(brush, width - margin(), Component.translatable("screen.crazypiece.belly"), Belly.number(Wallet.of(minecraft.player)));
    }
}
