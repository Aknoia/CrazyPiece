package crazypiece.client.screen;

import crazypiece.client.ClientMoves;
import crazypiece.client.gui.Area;
import crazypiece.client.gui.Brush;
import crazypiece.client.gui.Ink;
import crazypiece.fruit.DevilFruit;
import crazypiece.haki.Haki;
import crazypiece.haki.HakiForm;
import crazypiece.haki.HakiType;
import crazypiece.level.Experience;
import crazypiece.level.Reserve;
import crazypiece.level.StatPoints;
import crazypiece.money.Belly;
import crazypiece.money.Wallet;
import net.minecraft.Util;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/** Chi è il giocatore adesso, che cosa ha fatto e che cosa può fare dopo. Le imprese sono le statistiche di Minecraft. */
final class OverviewPage implements Page {
    private static final ResourceLocation[] DEEDS = {Stats.PLAY_TIME, Stats.MOB_KILLS, Stats.PLAYER_KILLS,
            Stats.DAMAGE_DEALT, Stats.DAMAGE_TAKEN, Stats.DEATHS};
    private static final int GAP = 7;
    private static final int REFRESH_MILLIS = 1000;

    private final LocalPlayer player = Texts.player();
    private long nextRefresh;

    @Override
    public List<KeyHint> keys() {
        return List.of(KeyHint.of("↑↓", "choose"), new KeyHint(Component.translatable("screen.crazypiece.key.enter"),
                Component.translatable("screen.crazypiece.key.open")));
    }

    @Override
    public Object watched() {
        return Arrays.asList(DevilFruit.of(player), ClientMoves.all(), ClientMoves.slots(), Experience.of(player).level(),
                StatPoints.free(player), Arrays.stream(HakiType.values()).filter(type -> Haki.knows(player, type)).toList());
    }

    @Override
    public List<AbstractWidget> layout(Area content, Size size) {
        if (size == Size.COMPACT) {
            var all = new ArrayList<Block>();
            all.addAll(nextSteps());
            all.add(Blocks.heading(text("identity")));
            all.addAll(identity());
            all.add(Blocks.heading(text("condition")));
            all.addAll(condition());
            all.add(Blocks.heading(text("cash")));
            all.addAll(CashBlocks.all());
            all.add(Blocks.heading(text("deeds")));
            all.addAll(deeds());
            return List.of(new Panel(content, true, text("next")).show(all));
        }
        var widgets = new ArrayList<AbstractWidget>();
        int figure = size == Size.FULL ? 280 : 150;
        widgets.add(new Stage(content.left(figure), Texts::self));
        Area rest = content.afterLeft(figure + GAP);
        Area left = rest.left((rest.width() - GAP) / 2);
        Area right = rest.afterLeft(left.width() + GAP);
        int high = content.height() * 6 / 10;
        widgets.add(new Panel(left.top(high), true, text("identity"),
                () -> Component.translatable("hud.crazypiece.level", Experience.of(player).level())).show(identity()));
        widgets.add(new Panel(right.top(high), false, text("condition")).show(conditionAndCash()));
        widgets.add(new Panel(left.afterTop(high + GAP), false, text("deeds")).show(deeds()));
        widgets.add(new Panel(right.afterTop(high + GAP), false, text("next")).show(nextSteps()));
        return widgets;
    }

    private List<Block> identity() {
        var blocks = new ArrayList<Block>();
        blocks.add(Blocks.meter(text("level"), () -> new Blocks.Value(Component.literal("" + Experience.of(player).level()), Ink.GOLD), () -> {
            var experience = Experience.of(player);
            return experience.needed() == 0 ? 1 : (float) experience.gained() / experience.needed();
        }, Ink.GOLD));
        var experience = Experience.of(player);
        blocks.add(Blocks.fixed(14, (brush, area) -> {
            var now = Experience.of(player);
            brush.text(now.needed() == 0 ? text("max_level") : text("missing", now.needed() - now.gained()), area.x(), area.y(), Ink.OFF);
        }));
        DevilFruit fruit = DevilFruit.of(player);
        blocks.add(Blocks.row(text("fruit"), () -> new Blocks.Value(Texts.fruit(), Texts.fruitColor()), Texts.fruitColor()));
        if (fruit != null) {
            blocks.add(Blocks.row(text("type"), () -> new Blocks.Value(
                    Component.translatable("fruit.crazypiece." + fruit.getSerializedName() + ".type"), Ink.TEXT), Texts.fruitColor()));
            blocks.add(Blocks.row(text("powers"), () -> {
                boolean on = DevilFruit.isActive(player);
                return new Blocks.Value(text(on ? "powers_on" : "powers_off"), on ? Ink.GOOD : Ink.BAD);
            }, Texts.fruitColor()));
        }
        blocks.add(Blocks.row(text("money"), () -> new Blocks.Value(Belly.text(Wallet.of(player)), Ink.GOLD), Ink.GOLD));
        blocks.add(Blocks.gap(4));
        blocks.add(Blocks.heading(Component.translatable("screen.crazypiece.page.haki")));
        for (HakiType type : HakiType.values()) {
            boolean known = Haki.knows(player, type);
            boolean ready = Experience.of(player).level() >= type.minLevel();
            Component state = known ? Component.translatable("screen.crazypiece.haki.awake")
                    : ready ? Component.translatable("screen.crazypiece.haki.ready")
                    : Component.translatable("screen.crazypiece.haki.asleep", type.minLevel());
            blocks.add(Blocks.row(Texts.haki(type), () -> new Blocks.Value(state, known ? Ink.GOOD : Ink.OFF), known ? Ink.HAKI : Ink.OFF));
        }
        return blocks;
    }

    private List<Block> condition() {
        return List.of(
                Blocks.meter(text("health"), () -> points(player.getHealth(), player.getMaxHealth()),
                        () -> player.getHealth() / player.getMaxHealth(), Ink.BAD),
                Blocks.meter(text("food"), () -> points(player.getFoodData().getFoodLevel(), 20),
                        () -> player.getFoodData().getFoodLevel() / 20f, Ink.FOOD),
                Blocks.meter(text("armor"), () -> points(player.getArmorValue(), 20), () -> player.getArmorValue() / 20f, Ink.STEEL),
                Blocks.meter(text("vigor"), () -> percent(Reserve.VIGOR), () -> Reserve.VIGOR.fraction(player), Ink.VIGOR),
                Blocks.meter(text("spirit"), () -> percent(Reserve.SPIRIT), () -> Reserve.SPIRIT.fraction(player), Ink.HAKI));
    }

    private List<Block> conditionAndCash() {
        var blocks = new ArrayList<>(condition());
        blocks.add(Blocks.heading(text("cash")));
        blocks.addAll(CashBlocks.all());
        return blocks;
    }

    private List<Block> deeds() {
        var blocks = new ArrayList<Block>();
        for (ResourceLocation deed : DEEDS) {
            var stat = Stats.CUSTOM.get(deed);
            blocks.add(Blocks.row(text("deed." + deed.getPath()), () -> {
                refreshDeeds();
                return Blocks.Value.of(stat.format(player.getStats().getValue(stat)));
            }));
        }
        return blocks;
    }

    /** Il server manda le statistiche solo a chi le chiede. */
    private void refreshDeeds() {
        long now = Util.getMillis();
        if (now < nextRefresh) return;
        nextRefresh = now + REFRESH_MILLIS;
        player.connection.send(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.REQUEST_STATS));
    }

    // ---- prossimi passi

    private List<Block> nextSteps() {
        var blocks = new ArrayList<Block>();
        int free = StatPoints.free(player);
        if (free > 0) blocks.add(step(text("next.points", free), Ink.GOLD, () -> PlayerScreen.goTo(new StatsPage(), "stats")));
        if (DevilFruit.of(player) == null) {
            blocks.add(step(text("next.fruit"), Ink.FOOD, () -> PlayerScreen.goTo(new FruitPage(), "fruit")));
        }
        if (hasUnusedMove()) {
            blocks.add(step(text("next.slot"), Ink.STEEL, () -> PlayerScreen.goTo(new MovesPage(), "moves")));
        }
        nextHaki().ifPresent(blocks::add);
        if (blocks.isEmpty()) blocks.add(Blocks.paragraph(text("next.none"), Ink.OFF));
        return blocks;
    }

    private static boolean hasUnusedMove() {
        var slots = ClientMoves.slots();
        return slots.stream().anyMatch(Optional::isEmpty)
                && ClientMoves.all().stream().anyMatch(move -> !slots.contains(Optional.of(move)));
    }

    /** Il prossimo tipo da risvegliare o, se manca meno, la prossima forma. */
    private Optional<Block> nextHaki() {
        int level = Experience.of(player).level();
        var type = Arrays.stream(HakiType.values()).filter(each -> !Haki.knows(player, each)).findFirst();
        var form = Arrays.stream(HakiForm.values()).filter(each -> Haki.knows(player, each.type()) && level < each.level())
                .min((a, b) -> a.level() - b.level());
        if (type.isPresent() && (form.isEmpty() || type.get().minLevel() <= form.get().level())) {
            HakiType next = type.get();
            Component line = level < next.minLevel() ? text("next.haki", Texts.haki(next), next.minLevel()) : text("next.awaken", Texts.haki(next));
            return Optional.of(step(line, Ink.HAKI, () -> PlayerScreen.goTo(new HakiPage(next), "haki")));
        }
        return form.map(next -> step(text("next.haki", Texts.haki(next), next.level()), Ink.HAKI,
                () -> PlayerScreen.goTo(new HakiPage(next.type()), "haki")));
    }

    private static Block step(Component line, int color, Runnable action) {
        return Blocks.of(new StyledButton(new Area(0, 0, 0, 15), line, action) {
            @Override
            void draw(Brush brush, Area area) {
                boolean lit = isHoveredOrFocused();
                brush.fill(area.x(), area.y(), area.width(), area.height(), lit ? Ink.mix(Ink.ROW, color, 0.3f) : Ink.ROW);
                brush.fill(area.x(), area.y(), 2, area.height(), color);
                brush.fit(getMessage(), area.x() + 7, area.y() + 4, area.width() - 20, Ink.TEXT);
                brush.text(Component.literal(">"), area.right() - 9, area.y() + 4, color);
            }
        }, 4);
    }

    private static Blocks.Value points(float value, float max) {
        return Blocks.Value.of(Mth.ceil(value) + " / " + Mth.ceil(max));
    }

    private Blocks.Value percent(Reserve reserve) {
        return Blocks.Value.of(Math.round(reserve.fraction(player) * 100) + "%");
    }

    private static Component text(String name, Object... arguments) {
        return Component.translatable("screen.crazypiece.overview." + name, arguments);
    }
}
