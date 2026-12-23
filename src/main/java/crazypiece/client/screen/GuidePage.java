package crazypiece.client.screen;

import crazypiece.CrazyPiece;
import crazypiece.client.gui.Area;
import crazypiece.client.gui.Ink;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModList;

import java.util.ArrayList;
import java.util.List;

/** Come si gioca: due pannelli affiancati, con i tasti o con le regole. */
final class GuidePage implements Page {
    private static final String[] GAME_KEYS = {"use_move", "choose_move", "open_screen"};
    private static final String[] SCREEN_KEYS = {"sections", "focus", "choose", "confirm", "slots", "scroll"};
    private static final int GAP = 7;

    private record Column(Component title, List<Block> blocks) {}

    private final Column first;
    private final Column second;

    private GuidePage(Column first, Column second) {
        this.first = first;
        this.second = second;
    }

    static GuidePage forKeys() {
        var game = new ArrayList<Block>();
        for (String key : GAME_KEYS) {
            String id = "key.crazypiece." + key;
            // I tasti veri: chi li cambia nelle opzioni li ritrova qui.
            game.add(Blocks.row(Component.translatable(id), () -> new Blocks.Value(Component.keybind(id), Ink.GOLD)));
            game.add(Blocks.paragraph(text("keys." + key), Ink.OFF));
        }
        game.add(Blocks.paragraph(text("version", ModList.get().getModFileById(CrazyPiece.ID).versionString()), Ink.OFF));
        var screen = new ArrayList<Block>();
        for (String key : SCREEN_KEYS) {
            screen.add(Blocks.row(text("screen." + key), () -> new Blocks.Value(text("screen." + key + ".key"), Ink.GOLD)));
        }
        return new GuidePage(new Column(text("in_game"), game), new Column(text("in_screen"), screen));
    }

    static GuidePage forRules() {
        return new GuidePage(new Column(text("fruits"), paragraphs("one_fruit", "sea", "death")),
                new Column(text("growth"), paragraphs("level", "points", "haki", "reserves")));
    }

    private static List<Block> paragraphs(String... names) {
        var blocks = new ArrayList<Block>();
        for (String name : names) {
            blocks.add(Blocks.heading(text(name + ".title")));
            blocks.add(Blocks.paragraph(text(name), Ink.MUTED));
        }
        return blocks;
    }

    @Override
    public List<AbstractWidget> layout(Area content, Size size) {
        if (size == Size.COMPACT) {
            var all = new ArrayList<>(first.blocks);
            all.add(Blocks.heading(second.title));
            all.addAll(second.blocks);
            return List.of(new Panel(content, true, first.title).show(all));
        }
        int half = (content.width() - GAP) / 2;
        return List.of(new Panel(content.left(half), true, first.title).show(first.blocks),
                new Panel(content.afterLeft(half + GAP), false, second.title).show(second.blocks));
    }

    private static Component text(String name, Object... arguments) {
        return Component.translatable("screen.crazypiece.guide." + name, arguments);
    }
}
