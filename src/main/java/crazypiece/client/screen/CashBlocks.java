package crazypiece.client.screen;

import crazypiece.client.gui.Area;
import crazypiece.client.gui.Brush;
import crazypiece.client.gui.Ink;
import crazypiece.money.Belly;
import crazypiece.money.Cash;
import crazypiece.money.Wallet;
import crazypiece.money.Withdraw;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/** Il ritiro dei contanti: un pulsante per taglio e una borsa da riempire con la cifra che si vuole. */
final class CashBlocks {
    private static final int CUT = 20;
    private static final int GAP = 2;

    private CashBlocks() {}

    static List<Block> all() {
        var box = Blocks.moneyBox(text("amount"));
        return List.of(new Cuts(), Blocks.input(box), Blocks.of(new ActionButton(Brush.upper(text("pouch")), ActionButton.Look.PLAIN, () -> {
            long amount = Blocks.amount(box);
            if (amount == 0 || amount > money()) return;
            take(Cash.POUCH.get(), amount);
            box.setValue("");
        }), 4));
    }

    private static void take(Item item, long amount) {
        PacketDistributor.sendToServer(new Withdraw(item, amount));
    }

    private static long money() {
        return Wallet.of(Texts.player());
    }

    private static Component text(String name, Object... arguments) {
        return Component.translatable("screen.crazypiece.cash." + name, arguments);
    }

    /** I nove tagli in fila; vanno a capo se il pannello è stretto. */
    private static final class Cuts implements Block {
        private final List<AbstractWidget> cuts = Cash.pieces().stream().<AbstractWidget>map(Cut::new).toList();

        @Override
        public int height(Font font, int width) {
            int perRow = perRow(width);
            return (cuts.size() + perRow - 1) / perRow * (CUT + GAP) + 3;
        }

        @Override
        public void draw(Brush brush, Area area, int mouseX, int mouseY) {}

        @Override
        public List<AbstractWidget> widgets() {
            return cuts;
        }

        @Override
        public void place(Area area) {
            int perRow = perRow(area.width());
            for (int i = 0; i < cuts.size(); i++) cuts.get(i).setPosition(area.x() + i % perRow * (CUT + GAP), area.y() + i / perRow * (CUT + GAP));
        }

        private static int perRow(int width) {
            return Math.max((width + GAP) / (CUT + GAP), 1);
        }
    }

    /** Un clic ne ritira uno, con Maiusc una pila o quanti ne bastano i soldi. */
    private static final class Cut extends StyledButton {
        private final ItemStack piece;

        private Cut(ItemStack piece) {
            super(new Area(0, 0, CUT, CUT), piece.getHoverName(), () -> {
                long value = Cash.worth(piece);
                long count = Screen.hasShiftDown() ? Math.min(money() / value, piece.getMaxStackSize()) : 1;
                if (count > 0 && count * value <= money()) take(piece.getItem(), count * value);
            });
            this.piece = piece;
            setTooltip(Tooltip.create(text("cut", Belly.text(Cash.worth(piece)))));
        }

        @Override
        void draw(Brush brush, Area area) {
            boolean enough = Cash.worth(piece) <= money();
            brush.plate(area, 3, isHoveredOrFocused() ? Ink.TEXT : enough ? brush.accent() : Ink.mix(Ink.ROW, Ink.OFF, 0.35f), Ink.ROW);
            brush.item(piece, area.x() + 2, area.y() + 2, 1);
        }
    }
}
