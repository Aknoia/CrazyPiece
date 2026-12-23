package crazypiece.client.screen;

import crazypiece.bounty.Bounties;
import crazypiece.bounty.ChooseEpithet;
import crazypiece.bounty.Deed;
import crazypiece.bounty.OwnBounty;
import crazypiece.client.gui.Area;
import crazypiece.client.gui.Brush;
import crazypiece.client.gui.Ink;
import crazypiece.money.Belly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** La propria taglia come sul manifesto, l'epiteto e che cosa la fa salire. */
final class BountyPage implements Page {
    private static final int GAP = 7;
    private static final int PAPER = 0xFFE6D3A8;
    private static final int PRINT = 0xFF3B2A1A;
    private static final int FACE = 56;

    private final LocalPlayer player = Texts.player();

    @Override
    public Object watched() {
        return OwnBounty.of(player);
    }

    @Override
    public List<AbstractWidget> layout(Area content, Size size) {
        int left = size == Size.FULL ? 300 : size == Size.MEDIUM ? 250 : content.width() * 48 / 100;
        return List.of(new Panel(content.left(left), true, text("own")).show(own()),
                new Panel(content.afterLeft(left + GAP), false, text("deeds")).show(deeds()));
    }

    private List<Block> own() {
        OwnBounty own = OwnBounty.of(player);
        if (own.amount() == 0) return List.of(Blocks.paragraph(text("none"), Ink.MUTED));
        var blocks = new ArrayList<Block>();
        blocks.add(Blocks.fixed(120, (brush, area) -> drawPoster(brush, area, own)));
        blocks.add(Blocks.row(text("owed"), () -> new Blocks.Value(Belly.number(own.owed()), Ink.GOLD)));
        blocks.add(Blocks.paragraph(text("owed.about"), Ink.OFF));
        blocks.add(Blocks.heading(text("epithet")));
        if (!own.mayName()) {
            blocks.add(Blocks.paragraph(own.epithet().isEmpty() ? text("epithet.none") : Component.literal(own.epithet()), Ink.TEXT));
            blocks.add(Blocks.paragraph(text("epithet.later"), Ink.OFF));
            return blocks;
        }
        var box = new EditBox(Minecraft.getInstance().font, 0, 0, 0, 9, text("epithet"));
        box.setMaxLength(Bounties.EPITHET_LENGTH);
        box.setValue(own.epithet());
        blocks.add(Blocks.input(box));
        blocks.add(Blocks.of(ActionButton.toHold(Brush.upper(text("epithet.choose")), () -> PacketDistributor.sendToServer(new ChooseEpithet(box.getValue()))), 3));
        blocks.add(Blocks.paragraph(text("epithet.about"), Ink.OFF));
        return blocks;
    }

    private void drawPoster(Brush brush, Area area, OwnBounty own) {
        int width = 104;
        int x = area.x() + (area.width() - width) / 2;
        int y = area.y();
        brush.fill(x, y, width, 114, PAPER);
        brush.fill(x + 3, y + 3, width - 6, 108, Ink.mix(PAPER, PRINT, 0.12f));
        brush.fill(x + 4, y + 4, width - 8, 106, PAPER);
        brush.title(Component.literal("WANTED"), x + (width - 2 * brush.font().width("WANTED")) / 2, y + 8, PRINT);
        int face = x + (width - FACE) / 2;
        brush.fill(face - 1, y + 26, FACE + 2, FACE + 2, PRINT);
        brush.face(player.getSkin(), face, y + 27, FACE);
        brush.center(player.getName(), x + 4, y + 87, width - 8, PRINT);
        brush.center(Belly.number(own.amount()).append("-"), x + 4, y + 99, width - 8, PRINT);
    }

    private static List<Block> deeds() {
        var blocks = new ArrayList<Block>();
        for (Deed deed : Deed.values()) {
            String name = "deed." + deed.name().toLowerCase(Locale.ROOT);
            blocks.add(Blocks.row(text(name), () -> new Blocks.Value(deed.raise() == 0 ? text(name + ".raise") : Belly.number(deed.raise()), Ink.GOLD)));
            blocks.add(Blocks.paragraph(text(name + ".about"), Ink.OFF));
        }
        blocks.add(Blocks.heading(text("witnesses")));
        blocks.add(Blocks.paragraph(text("witnesses.about"), Ink.MUTED));
        return blocks;
    }

    private static Component text(String name) {
        return Component.translatable("screen.crazypiece.bounty." + name);
    }
}
