package crazypiece.client;

import crazypiece.CrazyPiece;
import crazypiece.bounty.News;
import crazypiece.client.gui.Area;
import crazypiece.client.gui.Brush;
import crazypiece.client.gui.Ink;
import crazypiece.client.screen.FrameScreen;
import crazypiece.faction.Membership;
import crazypiece.faction.Rank;
import crazypiece.haki.Haki;
import crazypiece.haki.HakiType;
import crazypiece.level.Experience;
import crazypiece.level.StatPoints;
import crazypiece.money.Belly;
import net.minecraft.Util;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Gli avvisi in alto al centro, uno alla volta. Per il proprio giocatore nessun messaggio dal server: si confronta ciò che il
 * client sa adesso con ciò che sapeva prima. Solo le notizie sugli altri arrivano con un messaggio.
 */
final class Notices {
    private static final int WIDTH = 184;
    private static final int HEIGHT = 38;
    private static final int TOP = 10;
    private static final int SHOWN_MILLIS = 3000;
    private static final int SLIDE_MILLIS = 150;
    /** Appena entrato o rinato, il giocatore riceve i suoi dati qualche tick dopo: prima sembrerebbe di livello 1. */
    private static final int SETTLED_TICKS = 20;

    /** Due avvisi con la stessa chiave sono lo stesso avviso. I testi si leggono mentre è mostrato. */
    private record Notice(Object key, int color, Supplier<Component> title, Supplier<Component> line) {
        private static Notice level() {
            return new Notice("level", Ink.GOLD, () -> Component.translatable("hud.crazypiece.notice.level", Experience.of(player()).level()), () -> {
                int free = StatPoints.free(player());
                return free > 0 ? Component.translatable("hud.crazypiece.notice.points", free) : Component.empty();
            });
        }

        private static Notice haki(HakiType type) {
            return new Notice(type, Ink.HAKI, () -> Component.translatable("haki.crazypiece." + type.getSerializedName()),
                    () -> Component.translatable("hud.crazypiece.notice.haki"));
        }

        private static Notice rank(Rank rank) {
            return new Notice("rank", rank.faction().color(), rank::title, () -> Component.translatable("hud.crazypiece.notice.rank", rank.faction().title()));
        }

        private static Notice news(News news) {
            return new Notice("news " + news.name(), Ink.BAD, () -> Component.literal(news.name()),
                    () -> Component.translatable(news.first() ? "hud.crazypiece.notice.wanted" : "hud.crazypiece.notice.raised", news.issuer().price(news.amount())));
        }

        private static LocalPlayer player() {
            return Minecraft.getInstance().player;
        }
    }

    private record Known(int level, List<HakiType> haki, Optional<Rank> rank) {
        private static Known of(LocalPlayer player) {
            return new Known(Experience.of(player).level(), Arrays.stream(HakiType.values()).filter(type -> Haki.knows(player, type)).toList(),
                    Membership.rankOf(player));
        }
    }

    private static final Deque<Notice> WAITING = new ArrayDeque<>();
    private static @Nullable Known known;
    private static long shownSince;
    /** Dove finiscono le barre dei boss in questo fotogramma. */
    private static int bossBottom;

    private Notices() {}

    static void register(IEventBus modBus, IEventBus gameBus) {
        modBus.addListener((RegisterGuiLayersEvent event) -> event.registerAboveAll(CrazyPiece.id("notices"), Notices::draw));
        gameBus.addListener((ClientTickEvent.Post event) -> compare());
        gameBus.addListener((CustomizeGuiOverlayEvent.BossEventProgress event) -> bossBottom = event.getY() + 5);
        gameBus.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> {
            known = null;
            WAITING.clear();
            shownSince = 0;
        });
    }

    private static void compare() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || player.tickCount < SETTLED_TICKS) return;
        Known before = known;
        known = Known.of(player);
        if (before == null) return;
        if (known.level > before.level) add(Notice.level());
        for (HakiType type : known.haki) {
            if (!before.haki.contains(type)) add(Notice.haki(type));
        }
        if (!known.rank.equals(before.rank)) known.rank.ifPresent(rank -> add(Notice.rank(rank)));
    }

    static void show(News news) {
        add(Notice.news(news));
    }

    /** Un altro livello non fa la fila: l'avviso che c'è già mostra quello nuovo. */
    private static void add(Notice notice) {
        Notice shown = WAITING.peek();
        if (shown != null && shown.key.equals(notice.key)) {
            WAITING.poll();
            WAITING.addFirst(notice);
            shownSince = Math.max(shownSince, Util.getMillis() - SLIDE_MILLIS);
        } else {
            WAITING.removeIf(each -> each.key.equals(notice.key));
            WAITING.add(notice);
        }
    }

    private static void draw(GuiGraphics graphics, DeltaTracker delta) {
        int top = Math.max(TOP, bossBottom + 5);
        bossBottom = 0;
        var minecraft = Minecraft.getInstance();
        Notice notice = WAITING.peek();
        // Dietro una schermata della mod non si vedrebbe: aspetta.
        if (notice == null || minecraft.player == null || minecraft.options.hideGui || minecraft.screen instanceof FrameScreen) return;
        long now = Util.getMillis();
        if (shownSince == 0) shownSince = now;
        long age = now - shownSince;
        if (age >= SHOWN_MILLIS) {
            WAITING.poll();
            shownSince = 0;
            return;
        }
        float out = 1 - Mth.clamp(Math.min(age, SHOWN_MILLIS - age) / (float) SLIDE_MILLIS, 0, 1);
        int y = Math.round(top - out * out * (top + HEIGHT + 5));
        Component title = notice.title.get();
        Component line = notice.line.get();
        Brush.paint(graphics, notice.color, brush -> {
            int accent = brush.accent();
            int width = Math.max(WIDTH, brush.font().width(line) + 24);
            int x = (graphics.guiWidth() - width) / 2;
            brush.plate(new Area(x, y, width, HEIGHT), 5, accent, Ink.mix(Ink.PANEL, accent, 0.12f));
            brush.center(Brush.upper(title), x, y + 9, width, accent);
            brush.center(line, x, y + 22, width, Ink.TEXT);
            brush.diamond(graphics.guiWidth() / 2f, y + 0.5f, 3.5f, accent);
            brush.diamond(graphics.guiWidth() / 2f, y + HEIGHT - 0.5f, 3.5f, accent);
        });
    }
}
