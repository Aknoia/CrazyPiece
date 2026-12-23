package crazypiece.client.screen;

import crazypiece.client.gui.Area;
import crazypiece.client.gui.Brush;
import crazypiece.client.gui.Ink;
import crazypiece.money.Belly;
import crazypiece.money.Trade;
import crazypiece.money.Wallet;
import crazypiece.people.Good;
import crazypiece.people.Resident;
import crazypiece.people.ResidentView;
import crazypiece.people.Speak;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Le merci di un personaggio, quella scelta e ciò che gli si può chiedere. */
final class ResidentPage implements Page {
    private static final int GAP = 7;
    private static final int[] AMOUNTS = {1, 10, 64};
    /** Da qui in su, o più di una alla volta, si tiene premuto: un acquisto non si annulla. */
    private static final long BIG_PRICE = 1_000_000;

    private final LocalPlayer player = Texts.player();
    private final Resident resident;
    private ResidentView view;
    private @Nullable Item chosen;
    private boolean selling;
    private @Nullable Panel detail;
    private Panel talk;
    private boolean together;
    private Object shown;

    ResidentPage(Resident resident, ResidentView view) {
        this.resident = resident;
        this.view = view;
        for (Good good : view.goods()) {
            if (chosen == null && good.price() > 0) chosen = good.item().getItem();
        }
        if (chosen == null && !view.goods().isEmpty()) {
            chosen = view.goods().getFirst().item().getItem();
            selling = true;
        }
    }

    void update(ResidentView newView) {
        view = newView;
    }

    @Override
    public List<KeyHint> keys() {
        return List.of(KeyHint.of("↑↓", "choose"), new KeyHint(Component.translatable("screen.crazypiece.key.enter"),
                Component.translatable("screen.crazypiece.key.confirm")));
    }

    /** Solo l'elenco delle merci: il resto cambia senza rifare la pagina, che altrimenti tornerebbe in cima. */
    @Override
    public Object watched() {
        return view.goods().stream().map(good -> Arrays.<Object>asList(good.item().getItem(), good.price(), good.sellPrice(), good.locked())).toList();
    }

    @Override
    public List<AbstractWidget> layout(Area content, Size size) {
        var widgets = new ArrayList<AbstractWidget>();
        if (size != Size.COMPACT) {
            int figure = size == Size.FULL ? 260 : 150;
            widgets.add(new Stage(content.left(figure), () -> resident, () -> new Stage.Caption(resident.shownJob().title(),
                    Component.translatable("person.crazypiece." + resident.shownJob().getSerializedName() + ".line"), null)));
            content = content.afterLeft(figure + GAP);
        }
        detail = null;
        together = false;
        if (view.goods().isEmpty()) {
            talk = new Panel(content, true, text("talk"));
        } else {
            int list = content.width() * (size == Size.FULL ? 50 : 52) / 100;
            widgets.add(new Panel(content.left(list), true, text("goods")).show(goods()));
            Area side = content.afterLeft(list + GAP);
            together = size == Size.COMPACT;
            if (!together) {
                int high = view.lines().isEmpty() ? side.height() - 88 : side.height() * 45 / 100;
                detail = new Panel(side.top(high), false, Component.empty());
                widgets.add(detail);
                side = side.afterTop(high + GAP);
            }
            talk = new Panel(side, false, text("talk"));
        }
        widgets.add(talk);
        shown = null;
        refresh();
        return widgets;
    }

    /** Rifà i pannelli laterali se è cambiato ciò che dicono. */
    void refresh() {
        Object now = Arrays.asList(chosen, selling, Wallet.of(player), chosen == null ? 0 : owned(chosen), view.greeting(), view.lines());
        if (talk == null || now.equals(shown)) return;
        shown = now;
        var words = new ArrayList<Block>();
        var good = chosenGood();
        if (good != null && detail != null) {
            detail.setMessage(text(selling ? "sell" : "buy"));
            detail.show(describe(good));
        } else if (good != null && together) {
            words.addAll(describe(good));
            words.add(Blocks.gap(5));
        }
        words.add(Blocks.paragraph(view.greeting(), Ink.MUTED));
        for (ResidentView.Line line : view.lines()) {
            words.add(Blocks.gap(4));
            if (!line.about().getString().isEmpty()) words.add(Blocks.paragraph(line.about(), Ink.TEXT));
            Runnable speak = () -> PacketDistributor.sendToServer(new Speak(resident.getId(), line.id()));
            words.add(Blocks.of(line.locked().isPresent() ? ActionButton.locked(line.locked().get())
                    : line.hold() ? ActionButton.toHold(Brush.upper(line.button()), speak)
                    : new ActionButton(Brush.upper(line.button()), ActionButton.Look.CONFIRM, speak), 3));
        }
        talk.show(words);
    }

    private @Nullable Good chosenGood() {
        return view.goods().stream().filter(good -> good.item().is(chosen) && (selling ? good.sellPrice() : good.price()) > 0).findFirst().orElse(null);
    }

    private int owned(Item item) {
        var clean = new ItemStack(item);
        return player.getInventory().items.stream().filter(stack -> ItemStack.isSameItemSameComponents(stack, clean)).mapToInt(ItemStack::getCount).sum();
    }

    private List<Block> goods() {
        var blocks = new ArrayList<Block>();
        for (boolean buys : new boolean[]{false, true}) {
            var some = view.goods().stream().filter(good -> (buys ? good.sellPrice() : good.price()) > 0).toList();
            if (some.isEmpty()) continue;
            blocks.add(Blocks.heading(text(buys ? "he_buys" : "he_sells")));
            some.forEach(good -> blocks.add(Blocks.of(new GoodButton(good, buys), 2)));
            blocks.add(Blocks.gap(5));
        }
        return blocks;
    }

    private List<Block> describe(Good good) {
        var blocks = new ArrayList<Block>();
        Item item = good.item().getItem();
        long price = selling ? good.sellPrice() : good.price();
        blocks.add(Blocks.fixed(38, (brush, area) -> {
            brush.item(good.item(), area.x(), area.y(), 2);
            brush.fit(good.item().getHoverName(), area.x() + 40, area.y() + 7, area.width() - 40, Ink.TEXT);
            brush.fit(Belly.text(price), area.x() + 40, area.y() + 19, area.width() - 40, Ink.GOLD);
        }));
        int owned = owned(item);
        if (selling) blocks.add(Blocks.row(text("owned"), () -> Blocks.Value.of("" + owned)));
        if (good.locked().isPresent()) {
            blocks.add(Blocks.of(ActionButton.locked(good.locked().get()), 0));
            return blocks;
        }
        long money = Wallet.of(player);
        for (int amount : AMOUNTS) {
            boolean possible = selling ? amount <= owned : amount <= good.most() && amount <= Math.max(item.getDefaultMaxStackSize(), 1) && price * amount <= money;
            if (!possible && amount > 1) break;
            if (!possible) {
                blocks.add(Blocks.of(ActionButton.locked(selling ? text("none") : text("missing", Belly.text(price - money))), 0));
                break;
            }
            Component label = Brush.upper(text(selling ? "sell_some" : "buy_some", amount, Belly.number(price * amount)));
            boolean sells = selling;
            Runnable action = () -> PacketDistributor.sendToServer(new Trade(resident.getId(), item, amount, sells));
            blocks.add(Blocks.of(amount > 1 || !selling && price >= BIG_PRICE ? ActionButton.toHold(label, action)
                    : new ActionButton(label, ActionButton.Look.CONFIRM, action), 3));
        }
        return blocks;
    }

    private static Component text(String name, Object... arguments) {
        return Component.translatable("screen.crazypiece.resident." + name, arguments);
    }

    /** Una merce dell'elenco. */
    private final class GoodButton extends StyledButton {
        private final Good good;
        private final boolean sells;

        private GoodButton(Good good, boolean sells) {
            super(new Area(0, 0, 0, 18), good.item().getHoverName(), () -> {
                chosen = good.item().getItem();
                selling = sells;
                refresh();
            });
            this.good = good;
            this.sells = sells;
        }

        @Override
        void draw(Brush brush, Area area) {
            boolean on = selling == sells && good.item().is(chosen);
            brush.fill(area.x() - 4, area.y(), area.width() + 8, 17, Ink.mix(Ink.ROW, brush.accent(), on ? 0.4f : isHoveredOrFocused() ? 0.2f : 0));
            if (on) brush.fill(area.x() - 4, area.y(), 2, 17, Ink.GOLD);
            brush.item(good.item(), area.x(), area.y(), 1);
            Component price = Belly.number(sells ? good.sellPrice() : good.price());
            boolean can = good.locked().isEmpty() && (sells ? owned(good.item().getItem()) > 0 : good.price() <= Wallet.of(player));
            brush.right(price, area.right(), area.y() + 5, can ? Ink.GOLD : Ink.OFF);
            brush.fit(getMessage(), area.x() + 20, area.y() + 5, area.width() - 26 - brush.font().width(price), can || on ? Ink.TEXT : Ink.OFF);
        }
    }
}
