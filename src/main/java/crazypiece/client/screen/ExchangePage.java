package crazypiece.client.screen;

import crazypiece.client.gui.Area;
import crazypiece.client.gui.Brush;
import crazypiece.client.gui.Ink;
import crazypiece.money.Belly;
import crazypiece.money.ExchangeAction;
import crazypiece.money.ExchangeView;
import crazypiece.money.Wallet;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

/** A sinistra le proprie tasche, da cui si sceglie che cosa offrire; a destra ciò che offre l'altro e il pulsante per accettare. */
final class ExchangePage implements Page {
    private static final int GAP = 7;
    private static final int TILE = 20;
    private static final int COLUMNS = 9;
    private static final int ROWS = 4;

    private final LocalPlayer player = Texts.player();
    private final Player other;
    private final EditBox money = Blocks.moneyBox(text("belly"));
    private ExchangeView view;
    private Panel theirs;
    private Object shown;

    ExchangePage(Player other, ExchangeView view) {
        this.other = other;
        this.view = view;
    }

    void update(ExchangeView newView) {
        view = newView;
        refresh();
    }

    @Override
    public List<KeyHint> keys() {
        return List.of(new KeyHint(Component.translatable("screen.crazypiece.key.enter"), Component.translatable("screen.crazypiece.key.confirm")));
    }

    @Override
    public List<AbstractWidget> layout(Area content, Size size) {
        var widgets = new ArrayList<AbstractWidget>();
        if (size == Size.FULL) {
            widgets.add(new Stage(content.left(260), () -> other, () -> new Stage.Caption(other.getName(), text("about"), null)));
            content = content.afterLeft(260 + GAP);
        }
        // Le tasche sono larghe nove caselle, più i margini del pannello.
        int left = Math.max(COLUMNS * TILE + 22, content.width() / 2);
        widgets.add(new Panel(content.left(left), true, text("mine")).show(List.of(new Pockets(),
                Blocks.gap(4), Blocks.input(money),
                Blocks.of(new ActionButton(Brush.upper(text("put")), ActionButton.Look.PLAIN, () -> offer(view.slots())), 4),
                Blocks.row(text("mine_belly"), () -> new Blocks.Value(Belly.text(view.mine().belly()), Ink.GOLD)),
                Blocks.paragraph(text("mine_about"), Ink.OFF))));
        theirs = new Panel(content.afterLeft(left + GAP), false, text("theirs", other.getName()));
        widgets.add(theirs);
        shown = null;
        refresh();
        return widgets;
    }

    /** Rifà il pannello dell'altro se è cambiata la proposta. */
    void refresh() {
        if (theirs == null || view.equals(shown)) return;
        shown = view;
        var blocks = new ArrayList<Block>();
        for (ItemStack stack : view.theirs().stacks()) {
            blocks.add(Blocks.fixed(19, (brush, area) -> {
                brush.fill(area.x() - 4, area.y(), area.width() + 8, 17, Ink.ROW);
                brush.item(stack, area.x(), area.y(), 1);
                brush.right(Component.literal("" + stack.getCount()), area.right(), area.y() + 5, Ink.TEXT);
                brush.fit(stack.getHoverName(), area.x() + 20, area.y() + 5, area.width() - 44, Ink.TEXT);
            }));
        }
        blocks.add(Blocks.row(text("their_belly"), () -> new Blocks.Value(Belly.text(view.theirs().belly()), Ink.GOLD)));
        blocks.add(Blocks.gap(4));
        blocks.add(Blocks.requirement(text("agreed", other.getName()), view.theirs().agreed()));
        blocks.add(Blocks.requirement(text("agreed_you"), view.mine().agreed()));
        int version = view.version();
        blocks.add(Blocks.of(view.mine().agreed() ? ActionButton.locked(text("waiting", other.getName()))
                : ActionButton.toHold(Brush.upper(text("agree")), () -> PacketDistributor.sendToServer(ExchangeAction.agree(version))), 3));
        blocks.add(Blocks.paragraph(text("agree_about"), Ink.OFF));
        theirs.show(blocks);
    }

    private void offer(List<Integer> slots) {
        PacketDistributor.sendToServer(ExchangeAction.offer(slots, Math.min(Blocks.amount(money), Wallet.of(player))));
    }

    private static Component text(String name, Object... arguments) {
        return Component.translatable("screen.crazypiece.exchange." + name, arguments);
    }

    /** L'inventario, con la barra degli oggetti in fondo come in Minecraft. */
    private final class Pockets implements Block {
        private final List<AbstractWidget> slots = IntStream.range(0, COLUMNS * ROWS).<AbstractWidget>mapToObj(at -> new Slot((at + COLUMNS) % (COLUMNS * ROWS))).toList();

        @Override
        public int height(Font font, int width) {
            return ROWS * TILE + 4;
        }

        @Override
        public void draw(Brush brush, Area area, int mouseX, int mouseY) {}

        @Override
        public List<AbstractWidget> widgets() {
            return slots;
        }

        @Override
        public void place(Area area) {
            int indent = (area.width() - COLUMNS * TILE) / 2;
            for (int i = 0; i < slots.size(); i++) {
                slots.get(i).setPosition(area.x() + indent + i % COLUMNS * TILE, area.y() + i / COLUMNS * TILE + (i / COLUMNS == ROWS - 1 ? 3 : 0));
            }
        }
    }

    /** Una casella: un clic la offre tutta o la ritira. */
    private final class Slot extends StyledButton {
        private final int slot;

        private Slot(int slot) {
            super(new Area(0, 0, TILE - 1, TILE - 1), Component.empty(), () -> {
                var chosen = new ArrayList<>(view.slots());
                if (!chosen.remove((Integer) slot)) {
                    if (player.getInventory().getItem(slot).isEmpty()) return;
                    chosen.add(slot);
                }
                offer(chosen);
            });
            this.slot = slot;
        }

        @Override
        public Component getMessage() {
            return player.getInventory().getItem(slot).getHoverName();
        }

        @Override
        void draw(Brush brush, Area area) {
            boolean on = view.slots().contains(slot);
            ItemStack stack = player.getInventory().getItem(slot);
            brush.plate(area, 2, on ? Ink.GOLD : isHoveredOrFocused() ? Ink.TEXT : Ink.mix(Ink.ROW, Ink.OFF, 0.3f), on ? Ink.mix(Ink.ROW, Ink.GOLD, 0.35f) : Ink.ROW);
            if (stack.isEmpty()) return;
            brush.item(stack, area.x() + 2, area.y() + 2, 1);
            if (stack.getCount() > 1) brush.count(stack.getCount(), area.right() - 1, area.bottom() - 8);
        }
    }
}
