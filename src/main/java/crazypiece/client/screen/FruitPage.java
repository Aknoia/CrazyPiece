package crazypiece.client.screen;

import crazypiece.client.gui.Area;
import crazypiece.client.gui.Brush;
import crazypiece.client.gui.Ink;
import crazypiece.fruit.DevilFruit;
import crazypiece.fruit.DevilFruits;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Che cosa fa il frutto mangiato e che cosa lo ferma. I testi sono in lang, sotto {@code fruit.crazypiece.<nome>}. */
final class FruitPage implements Page {
    private static final String[] PARTS = {"power", "style", "limits"};
    private static final int GAP = 7;

    @Override
    public Object watched() {
        return Arrays.asList(DevilFruit.of(Texts.player()));
    }

    @Override
    public List<AbstractWidget> layout(Area content, Size size) {
        var widgets = new ArrayList<AbstractWidget>();
        if (size != Size.COMPACT) {
            int figure = size == Size.FULL ? 280 : 200;
            widgets.add(new Stage(content.left(figure), Texts::self));
            content = content.afterLeft(figure + GAP);
        }
        DevilFruit fruit = DevilFruit.of(Texts.player());
        var blocks = new ArrayList<Block>();
        if (fruit == null) {
            blocks.add(Blocks.paragraph(text("what"), Ink.TEXT));
            blocks.add(Blocks.paragraph(Component.translatable("screen.crazypiece.guide.one_fruit"), Ink.MUTED));
            blocks.add(Blocks.paragraph(Component.translatable("screen.crazypiece.guide.sea"), Ink.MUTED));
            widgets.add(new Panel(content, true, Texts.fruit()).show(blocks));
            return widgets;
        }
        var stack = DevilFruits.stackOf(fruit);
        String key = "fruit.crazypiece." + fruit.getSerializedName() + ".";
        blocks.add(Blocks.fixed(46, (brush, area) -> {
            brush.plate(new Area(area.x(), area.y(), 40, 40), 4, fruit.color(), Ink.mix(Ink.PANEL, fruit.color(), 0.2f));
            brush.item(stack, area.x() + 4, area.y() + 4, 2);
            int room = area.width() - 50;
            boolean fits = brush.font().width(Brush.upper(stack.getHoverName())) * 2 <= room;
            if (fits) brush.title(stack.getHoverName(), area.x() + 48, area.y() + 6, fruit.color());
            else brush.fit(stack.getHoverName(), area.x() + 48, area.y() + 10, room, fruit.color());
            brush.text(Component.translatable(key + "type"), area.x() + 48, area.y() + 26, Ink.MUTED);
        }));
        for (String part : PARTS) {
            if (!I18n.exists(key + part)) continue;
            blocks.add(Blocks.heading(text(part)));
            blocks.add(Blocks.paragraph(Component.translatable(key + part), Ink.TEXT));
        }
        widgets.add(new Panel(content, true, Component.translatable("screen.crazypiece.page.fruit"),
                () -> Component.translatable("screen.crazypiece.powers." + (DevilFruit.isActive(Texts.player()) ? "on" : "off"))).show(blocks));
        return widgets;
    }

    private static Component text(String name) {
        return Component.translatable("screen.crazypiece.fruit." + name);
    }
}
