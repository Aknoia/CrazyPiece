package crazypiece.client.screen;

import crazypiece.client.gui.Area;
import crazypiece.client.gui.Brush;
import crazypiece.client.gui.Ink;
import crazypiece.faction.Crew;
import crazypiece.faction.CrewRequest;
import crazypiece.faction.CrewRequest.Kind;
import crazypiece.faction.CrewView;
import crazypiece.faction.Crews;
import crazypiece.faction.Faction;
import crazypiece.faction.Membership;
import crazypiece.faction.PublicFace;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/** La propria ciurma: chi c'è, chi si può invitare e, per il capitano, ruoli e regole. */
final class CrewPage implements Page {
    private static final int GAP = 7;

    private final LocalPlayer player = Texts.player();
    private @Nullable UUID chosen;

    @Override
    public Object watched() {
        return Arrays.asList(CrewView.of(player), Membership.of(player).faction(), chosen, nearby().stream().map(Player::getUUID).toList());
    }

    /** I pirati abbastanza vicini da invitarli e non già dei nostri. Se hanno un'altra ciurma lo sa solo il server. */
    private List<? extends Player> nearby() {
        var crew = CrewView.of(player).crew();
        return player.clientLevel.players().stream().filter(other -> other != player && PublicFace.of(other).faction() == Faction.PIRATES
                && other.distanceToSqr(player) <= Crews.INVITE_RANGE * Crews.INVITE_RANGE && crew.filter(it -> it.has(other.getUUID())).isEmpty()).toList();
    }

    @Override
    public List<AbstractWidget> layout(Area content, Size size) {
        var crew = CrewView.of(player).crew().orElse(null);
        int left = size == Size.FULL ? 300 : size == Size.MEDIUM ? 250 : content.width() * 48 / 100;
        Area side = content.afterLeft(left + GAP);
        if (crew == null) {
            return List.of(new Panel(content.left(left), true, text("none")).show(starting()), new Panel(side, false, text("about.title")).show(about()));
        }
        boolean captain = crew.members().getFirst().who().equals(player.getUUID());
        return List.of(new Panel(content.left(left), true, Component.literal(crew.name()),
                        () -> Component.literal(crew.members().size() + " / " + Crew.MOST)).show(members(crew)),
                new Panel(side, false, text(captain ? "commands" : "about.title")).show(captain ? commands(crew) : member(crew)));
    }

    private List<Block> starting() {
        var blocks = new ArrayList<Block>();
        if (!Membership.of(player).isIn(Faction.PIRATES)) return List.of(Blocks.paragraph(text("only_pirates"), Ink.MUTED));
        CrewView.of(player).invite().ifPresent(name -> {
            blocks.add(Blocks.paragraph(text("invited", name), Ink.GOLD));
            blocks.add(Blocks.of(new ActionButton(Brush.upper(text("join")), ActionButton.Look.CONFIRM, () -> send(CrewRequest.of(Kind.ACCEPT))), 3));
            blocks.add(Blocks.of(new ActionButton(Brush.upper(text("refuse")), ActionButton.Look.PLAIN, () -> send(CrewRequest.of(Kind.REFUSE))), 8));
        });
        blocks.add(Blocks.heading(text("found")));
        blocks.add(Blocks.paragraph(text("found.about"), Ink.MUTED));
        var box = box("name", Crews.NAME_LENGTH, "");
        blocks.add(Blocks.input(box));
        blocks.add(Blocks.of(new ActionButton(Brush.upper(text("found")), ActionButton.Look.CONFIRM, () -> send(new CrewRequest(Kind.FOUND, player.getUUID(), box.getValue()))), 0));
        return blocks;
    }

    private static List<Block> about() {
        return List.of(Blocks.paragraph(text("about", Crew.MOST), Ink.TEXT), Blocks.paragraph(text("about.captain"), Ink.MUTED), Blocks.paragraph(text("about.peace"), Ink.MUTED));
    }

    private List<Block> members(CrewView.Shown crew) {
        var blocks = new ArrayList<Block>();
        for (Crew.Member member : crew.members()) {
            boolean first = member == crew.members().getFirst();
            blocks.add(Blocks.row(Component.literal(member.name()), () -> new Blocks.Value(first ? text("captain") : Component.literal(member.role()), first ? Ink.GOLD : Ink.TEXT),
                    first ? Ink.GOLD : Faction.PIRATES.color()));
        }
        return blocks;
    }

    private List<Block> member(CrewView.Shown crew) {
        var blocks = new ArrayList<Block>(about());
        blocks.add(Blocks.paragraph(text(crew.friendly() ? "fight" : "peace"), Ink.TEXT));
        blocks.add(Blocks.gap(4));
        blocks.add(leave());
        return blocks;
    }

    private static Block leave() {
        return Blocks.of(ActionButton.toHold(Brush.upper(text("leave")), () -> send(CrewRequest.of(Kind.LEAVE))), 3);
    }

    private List<Block> commands(CrewView.Shown crew) {
        var blocks = new ArrayList<Block>();
        blocks.add(Blocks.heading(text("invite")));
        var nearby = nearby();
        if (crew.members().size() >= Crew.MOST) blocks.add(Blocks.paragraph(text("full"), Ink.OFF));
        else if (nearby.isEmpty()) blocks.add(Blocks.paragraph(text("nobody"), Ink.OFF));
        else for (Player guest : nearby) {
            blocks.add(Blocks.of(new ActionButton(guest.getName(), ActionButton.Look.PLAIN, () -> send(new CrewRequest(Kind.INVITE, guest.getUUID(), ""))), 3));
        }
        if (crew.members().size() > 1) {
            blocks.add(Blocks.heading(text("roles")));
            var others = crew.members().subList(1, crew.members().size());
            Crew.Member shown = others.stream().filter(member -> member.who().equals(chosen)).findFirst().orElse(others.getFirst());
            if (others.size() > 1) {
                blocks.add(Blocks.of(new ActionButton(text("next", shown.name()), ActionButton.Look.PLAIN, () -> chosen = others.get((others.indexOf(shown) + 1) % others.size()).who()), 3));
            } else blocks.add(Blocks.paragraph(Component.literal(shown.name()), Ink.TEXT));
            var box = box("role", Crews.ROLE_LENGTH, shown.role());
            blocks.add(Blocks.input(box));
            blocks.add(Blocks.of(new ActionButton(Brush.upper(text("give_role")), ActionButton.Look.CONFIRM, () -> send(new CrewRequest(Kind.ROLE, shown.who(), box.getValue()))), 3));
            blocks.add(Blocks.of(ActionButton.toHold(Brush.upper(text("expel", shown.name())), () -> send(new CrewRequest(Kind.EXPEL, shown.who(), ""))), 3));
        }
        blocks.add(Blocks.heading(text("rules")));
        blocks.add(Blocks.paragraph(text(crew.friendly() ? "fight" : "peace"), Ink.TEXT));
        blocks.add(Blocks.of(new ActionButton(Brush.upper(text(crew.friendly() ? "forbid" : "allow")), ActionButton.Look.PLAIN,
                () -> send(CrewRequest.of(crew.friendly() ? Kind.PEACE : Kind.FIGHT))), 3));
        blocks.add(leave());
        return blocks;
    }

    private static EditBox box(String name, int length, String value) {
        var box = new EditBox(Minecraft.getInstance().font, 0, 0, 0, 9, text(name));
        box.setMaxLength(length);
        box.setHint(text(name).copy().withColor(Ink.OFF));
        box.setValue(value);
        return box;
    }

    private static void send(CrewRequest request) {
        PacketDistributor.sendToServer(request);
    }

    private static Component text(String name, Object... arguments) {
        return Component.translatable("screen.crazypiece.crew." + name, arguments);
    }
}
