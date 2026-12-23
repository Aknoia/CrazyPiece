package crazypiece.client.screen;

import crazypiece.client.gui.Area;
import crazypiece.client.gui.Brush;
import crazypiece.client.gui.Ink;
import crazypiece.faction.Duty;
import crazypiece.data.GameDay;
import crazypiece.faction.Faction;
import crazypiece.faction.FactionRequest;
import crazypiece.faction.Membership;
import crazypiece.faction.Promotions;
import crazypiece.faction.PublicFace;
import crazypiece.faction.Rank;
import crazypiece.faction.SeatView;
import crazypiece.level.Experience;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/** I gradini della propria fazione, che cosa chiede quello scelto e l'incarico in corso. Un civile legge come si entra. */
final class RankPage implements Page {
    private static final int GAP = 7;
    private static final int LINK = 6;

    private final LocalPlayer player = Texts.player();
    private @Nullable Rank chosen = Membership.rankOf(player).map(rank -> rank.above() == null ? rank : rank.above()).orElse(null);
    private Panel detail;

    @Override
    public Object watched() {
        return Arrays.asList(Membership.of(player), SeatView.of(player), PublicFace.of(player), Experience.of(player).level());
    }

    @Override
    public List<KeyHint> keys() {
        return List.of(KeyHint.of("↑↓", "choose"), new KeyHint(Component.translatable("screen.crazypiece.key.enter"),
                Component.translatable("screen.crazypiece.key.confirm")));
    }

    @Override
    public List<AbstractWidget> layout(Area content, Size size) {
        var widgets = new ArrayList<AbstractWidget>();
        Membership member = Membership.of(player);
        if (size == Size.FULL) {
            widgets.add(new Stage(content.left(240), this::caption));
            content = content.afterLeft(240 + GAP);
        }
        Faction faction = member.faction();
        if (faction == null) {
            var blocks = new ArrayList<>(dare());
            blocks.addAll(howToJoin());
            blocks.addAll(lottery());
            widgets.add(new Panel(content, true, text("civilian")).show(blocks));
            return widgets;
        }
        if (chosen == null || chosen.faction() != faction) chosen = Membership.rankOf(player).orElseThrow();
        Area side = content;
        if (size == Size.COMPACT) {
            widgets.add(new Panel(content.left(content.width() * 45 / 100), true, faction.title()).show(ladder(faction)));
            side = content.afterLeft(content.width() * 45 / 100 + GAP);
        } else {
            int ladder = size == Size.FULL ? 250 : 215;
            widgets.add(new Panel(content.left(ladder), true, faction.title(), () -> Texts.progress(player, faction)).show(ladder(faction)));
            side = content.afterLeft(ladder + GAP);
        }
        int high = size == Size.COMPACT ? side.height() : side.height() * 58 / 100;
        detail = new Panel(side.top(high), false, Component.empty());
        widgets.add(detail);
        if (size != Size.COMPACT) widgets.add(new Panel(side.afterTop(high + GAP), false, text(faction == Faction.CELESTIAL_DRAGONS ? "privileges" : "duty")).show(activity(member)));
        showDetail(size == Size.COMPACT);
        return widgets;
    }

    private Stage.Caption caption() {
        Membership member = Membership.of(player);
        boolean hidden = member.isIn(Faction.REVOLUTIONARIES) && !member.exposed();
        return new Stage.Caption(player.getName(), Membership.rankOf(player).map(rank -> rank.title().copy().append(" · ").append(rank.faction().title()))
                .orElseGet(() -> Component.translatable("faction.crazypiece.civilian")), hidden ? text("hidden") : null);
    }

    private static List<Block> howToJoin() {
        var blocks = new ArrayList<Block>();
        blocks.add(Blocks.paragraph(text("civilian.about"), Ink.MUTED));
        for (Faction faction : Faction.values()) {
            blocks.add(Blocks.gap(4));
            blocks.add(Blocks.fixed(12, (brush, area) -> {
                brush.diamond(area.x() + 3.5f, area.y() + 4.5f, 3, faction.color());
                brush.text(faction.title(), area.x() + 12, area.y() + 1, faction.color());
            }));
            blocks.add(Blocks.paragraph(Component.translatable("faction.crazypiece." + faction.getSerializedName() + ".how"), Ink.TEXT));
        }
        return blocks;
    }

    /** Dal più alto al più basso, come una scala. */
    private List<Block> ladder(Faction faction) {
        var blocks = new ArrayList<Block>();
        for (Rank rank : faction.ranks().reversed()) blocks.add(Blocks.of(new RankButton(rank), rank.below() == null ? 2 : LINK));
        return blocks;
    }

    /** Una sfida in corso o un'estrazione vinta vengono prima di tutto: c'è un minuto per rispondere. */
    private List<Block> dare() {
        var blocks = new ArrayList<Block>();
        if (SeatView.of(player).offered()) {
            blocks.add(Blocks.paragraph(text("offer"), Ink.GOLD));
            blocks.add(Blocks.paragraph(text(Membership.of(player).rank().isEmpty() ? "offer.about" : "offer.loses"), Ink.TEXT));
            blocks.add(Blocks.of(ActionButton.toHold(Brush.upper(text("offer.accept")), () -> send(FactionRequest.Kind.RISE)), 3));
            blocks.add(Blocks.of(new ActionButton(Brush.upper(text("refuse")), ActionButton.Look.PLAIN, () -> send(FactionRequest.Kind.DECLINE)), 8));
        }
        SeatView.of(player).dare().ifPresent(dare -> {
            blocks.add(Blocks.paragraph(text(dare.begun() ? "dare.begun" : dare.mine() ? "dare.received" : "dare.sent", dare.other(), dare.rank().title()), Ink.GOLD));
            if (dare.mine() && !dare.begun()) {
                blocks.add(Blocks.of(new ActionButton(Brush.upper(text("accept")), ActionButton.Look.CONFIRM,
                        () -> PacketDistributor.sendToServer(new FactionRequest(FactionRequest.Kind.ACCEPT))), 3));
                blocks.add(Blocks.of(new ActionButton(Brush.upper(text("refuse")), ActionButton.Look.PLAIN,
                        () -> PacketDistributor.sendToServer(new FactionRequest(FactionRequest.Kind.REFUSE))), 3));
                blocks.add(Blocks.paragraph(text("refuse.about"), Ink.OFF));
            }
            blocks.add(Blocks.gap(5));
        });
        return blocks;
    }

    private void showDetail(boolean withDuty) {
        var blocks = new ArrayList<>(dare());
        blocks.addAll(describe(chosen));
        if (withDuty) {
            blocks.add(Blocks.gap(4));
            blocks.add(Blocks.heading(text(chosen.faction() == Faction.CELESTIAL_DRAGONS ? "privileges" : "duty")));
            blocks.addAll(activity(Membership.of(player)));
        }
        blocks.add(Blocks.gap(8));
        if (chosen.faction() == Faction.MARINES) blocks.add(Blocks.paragraph(text("desert"), Ink.OFF));
        blocks.add(Blocks.of(ActionButton.toHold(Brush.upper(text("leave")), () -> PacketDistributor.sendToServer(new FactionRequest(FactionRequest.Kind.LEAVE))), 0));
        detail.setMessage(chosen.title());
        detail.show(blocks);
    }

    private List<Block> describe(Rank rank) {
        var blocks = new ArrayList<Block>();
        blocks.add(Blocks.paragraph(Component.translatable("rank.crazypiece." + rank.getSerializedName() + ".description"), Ink.TEXT));
        Rank now = Membership.rankOf(player).orElseThrow();
        if (rank.ordinal() <= now.ordinal()) {
            blocks.add(Blocks.paragraph(text(rank == now ? "current" : "passed"), Ink.GOOD));
            return blocks;
        }
        if (rank.entry() != Rank.Entry.CLOSED) {
            blocks.add(Blocks.heading(text("requirements")));
            for (Promotions.Requirement each : Promotions.requirements(player, rank)) blocks.add(Blocks.requirement(each.text(), each.met()));
        }
        SeatView seats = SeatView.of(player);
        if (rank.seats() > 0 && rank.entry() == Rank.Entry.TRIAL) {
            blocks.add(Blocks.heading(text("holders")));
            if (seats.holders(rank).isEmpty()) blocks.add(Blocks.paragraph(text("nobody"), Ink.OFF));
            for (SeatView.Holder holder : seats.holders(rank)) blocks.add(Blocks.requirement(Component.literal(holder.name()), true));
        }
        blocks.add(Blocks.gap(3));
        Optional<Component> missing = Promotions.missing(player, rank);
        if (missing.isPresent()) blocks.add(Blocks.of(ActionButton.locked(missing.get()), 0));
        else if (rank.entry() == Rank.Entry.TRIAL && seats.isFull(rank) && rank.seats() > 0) {
            blocks.add(Blocks.paragraph(text("full"), Ink.MUTED));
            for (SeatView.Holder holder : seats.holders(rank)) {
                blocks.add(Blocks.of(ActionButton.toHold(Brush.upper(text("dare", holder.name())),
                        () -> PacketDistributor.sendToServer(new FactionRequest(FactionRequest.Kind.DARE, Optional.of(holder.who()), 0))), 3));
            }
        }
        else if (rank.entry() == Rank.Entry.TRIAL) {
            blocks.add(Blocks.of(ActionButton.toHold(Brush.upper(text("trial")), () -> PacketDistributor.sendToServer(new FactionRequest(FactionRequest.Kind.TRIAL))), 0));
        }
        return blocks;
    }

    private List<Block> activity(Membership member) {
        var blocks = new ArrayList<>(member.isIn(Faction.CELESTIAL_DRAGONS) ? privileges(member) : duty(member));
        blocks.addAll(lottery());
        return blocks;
    }

    private List<Block> privileges(Membership member) {
        var blocks = new ArrayList<Block>();
        blocks.add(Blocks.of(member.paidOn() == GameDay.of(player.level()) ? ActionButton.locked(text("income.taken"))
                : new ActionButton(Brush.upper(text("income")), ActionButton.Look.CONFIRM, () -> send(FactionRequest.Kind.INCOME)), 3));
        blocks.add(Blocks.of(new ActionButton(Brush.upper(text("escort")), ActionButton.Look.PLAIN, () -> send(FactionRequest.Kind.ESCORT)), 5));
        var box = Blocks.moneyBox(text("tribute.amount"));
        blocks.add(Blocks.input(box));
        blocks.add(Blocks.of(ActionButton.toHold(Brush.upper(text("tribute")),
                () -> PacketDistributor.sendToServer(new FactionRequest(FactionRequest.Kind.TRIBUTE, Optional.empty(), Blocks.amount(box)))), 0));
        return blocks;
    }

    private static void send(FactionRequest.Kind kind) {
        PacketDistributor.sendToServer(new FactionRequest(kind));
    }

    /** L'estrazione dei Draghi Celesti, per chi non lo è. */
    private List<Block> lottery() {
        if (Membership.of(player).isIn(Faction.CELESTIAL_DRAGONS)) return List.of();
        boolean in = SeatView.of(player).enrolled();
        var blocks = new ArrayList<Block>();
        blocks.add(Blocks.gap(5));
        blocks.add(Blocks.heading(text("lottery")));
        blocks.add(Blocks.paragraph(text(PublicFace.of(player).bounty() > 0 ? "lottery.wanted" : in ? "lottery.in" : "lottery.about"), Ink.MUTED));
        blocks.add(Blocks.of(new ActionButton(Brush.upper(text(in ? "withdraw" : "enroll")), ActionButton.Look.PLAIN,
                () -> send(in ? FactionRequest.Kind.WITHDRAW : FactionRequest.Kind.ENROLL)), 0));
        return blocks;
    }

    private static List<Block> duty(Membership member) {
        if (member.duty().isEmpty()) return List.of(Blocks.paragraph(text("no_duty"), Ink.OFF));
        Duty duty = member.duty().get();
        var blocks = new ArrayList<Block>();
        blocks.add(Blocks.meter(duty.title(), () -> Blocks.Value.of(duty.done() + " / " + duty.count()), () -> (float) duty.done() / duty.count(), Ink.GOLD));
        blocks.add(Blocks.paragraph(duty.description(), Ink.MUTED));
        if (duty.unseen()) blocks.add(Blocks.paragraph(text("unseen"), Ink.BAD));
        blocks.add(Blocks.of(new ActionButton(Brush.upper(text("drop")), ActionButton.Look.PLAIN,
                () -> PacketDistributor.sendToServer(new FactionRequest(FactionRequest.Kind.DROP))), 0));
        return blocks;
    }

    private static Component text(String name, Object... arguments) {
        return Component.translatable("screen.crazypiece.rank." + name, arguments);
    }

    /** Un gradino della scala. */
    private final class RankButton extends StyledButton {
        private final Rank target;

        private RankButton(Rank target) {
            super(new Area(0, 0, 0, 24), target.title(), () -> {
                chosen = target;
                showDetail(Page.Size.of(Minecraft.getInstance().screen.width) == Size.COMPACT);
            });
            this.target = target;
        }

        @Override
        void draw(Brush brush, Area area) {
            Rank now = Membership.rankOf(player).orElse(target);
            boolean on = chosen == target;
            boolean mine = target == now;
            boolean passed = target.ordinal() < now.ordinal();
            if (target.below() != null) {
                brush.fill(area.x() + 9, area.bottom(), 1, LINK, Ink.OFF);
                brush.fill(area.x() + 12, area.bottom(), 1, LINK, Ink.OFF);
            }
            int body = on ? Ink.mix(Ink.ROW, brush.accent(), 0.45f) : mine || passed ? Ink.mix(Ink.ROW, Ink.GOOD, 0.12f) : Ink.mix(Ink.ROW, Ink.BASE, 0.5f);
            brush.slant(new Area(area.x() - 4, area.y(), area.width() + 8, 24), isHoveredOrFocused() && !on ? Ink.mix(body, brush.accent(), 0.2f) : body);
            if (on) brush.fill(area.x() - 3, area.bottom() - 2, area.width(), 2, Ink.GOLD);
            if (mine) brush.diamond(area.x() + 11, area.y() + 12, 5, Ink.GOLD);
            else if (passed) brush.diamond(area.x() + 11, area.y() + 12, 4, Ink.GOOD);
            else brush.lock(area.x() + 7, area.y() + 7, on ? Ink.TEXT : Ink.OFF);
            brush.fit(getMessage(), area.x() + 24, area.y() + 3, area.width() - 28, mine || passed || on ? Ink.TEXT : Ink.OFF);
            Component line = mine ? text("you") : target.entry() == Rank.Entry.CLOSED ? text("closed")
                    : target.seats() > 0 ? text("seats", target.seats()) : Texts.needed(target);
            brush.fit(line, area.x() + 24, area.y() + 13, area.width() - 28, mine ? Ink.GOLD : Ink.OFF);
        }
    }
}
