package crazypiece.faction;

import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import crazypiece.bounty.Bounties;
import crazypiece.bounty.Deed;
import crazypiece.bounty.Newspaper;
import crazypiece.data.GameDay;
import crazypiece.level.Experience;
import crazypiece.money.Shop;
import crazypiece.money.Wallet;
import crazypiece.people.Choice;
import crazypiece.people.Job;
import crazypiece.people.People;
import crazypiece.people.Resident;
import crazypiece.people.Talk;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.BannerItem;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/** Collega le fazioni al gioco: chi parla con chi per entrare, che cosa si vede accanto al nome e i comandi. */
public final class Factions {
    private static final int DAYS_BETWEEN_CHANGES = 7;
    /** Dopo tanti giornali il contatto si fida: scelta della mod. */
    private static final int PAPERS_TO_TRUST = 3;

    private Factions() {}

    public static void register(IEventBus gameBus) {
        Rank.defineConfig();
        Membership.load();
        PublicFace.load();
        Seats.register(gameBus);
        Challenge.register(gameBus);
        Crews.register(gameBus);
        Lottery.register(gameBus);
        Dragons.register(gameBus);
        gameBus.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
            if (!(event.getEntity() instanceof ServerPlayer player)) return;
            PublicFace.refresh(player);
            Promotions.check(player);
        });
        Experience.onNewLevel(Promotions::check);
        Duties.register(gameBus);
        // Dopo NeoForge, che in questo stesso evento copia i dati salvati sul nuovo corpo.
        gameBus.addListener(EventPriority.LOW, (PlayerEvent.Clone event) -> {
            if (!(event.getEntity() instanceof ServerPlayer player)) return;
            SeatView.refresh(player);
            CrewView.refresh(player);
            PublicFace.refresh(player);
        });
        gameBus.addListener((PlayerEvent.NameFormat event) -> PublicFace.of(event.getEntity()).rank().ifPresent(rank ->
                event.setDisplayname(event.getDisplayname().copy().append(Component.literal(" · ").append(rank.title()).withColor(rank.faction().color())))));
        for (Faction faction : Faction.values()) {
            if (faction.recruiter() != null) People.addTalk(faction.recruiter(), new Recruiter(faction));
        }
        Shop.addBuyer((player, from, item, count) -> {
            if (from.job() == Job.REVOLUTIONARY_CONTACT && item == Newspaper.ITEM.get()) Membership.update(player, Membership::withPaper);
        });
    }

    /** Chi fa entrare in una fazione. */
    private record Recruiter(Faction faction) implements Talk {
        @Override
        public List<Choice> choices(ServerPlayer player, Resident resident) {
            if (Membership.of(player).isIn(faction) || !isTrusted(player)) return List.of();
            String key = "faction.crazypiece." + faction.getSerializedName() + ".join";
            return List.of(new Choice("join", Component.translatable(key + ".about"), Component.translatable(key), () -> join(player, faction))
                    .lockedBy(refusal(player, faction)).toHold());
        }

        /** Il contatto resta un mercante finché non si fida. */
        private boolean isTrusted(ServerPlayer player) {
            return faction != Faction.REVOLUTIONARIES || Membership.of(player).papers() >= PAPERS_TO_TRUST;
        }

        @Override
        public Optional<Component> greeting(ServerPlayer player, Resident resident) {
            if (Membership.of(player).isIn(faction)) return Optional.of(Component.translatable("faction.crazypiece." + faction.getSerializedName() + ".welcome"));
            return faction == Faction.REVOLUTIONARIES && isTrusted(player)
                    ? Optional.of(Component.translatable("faction.crazypiece.revolutionaries.reveal")) : Optional.empty();
        }
    }

    /** Che cosa impedisce di entrare. */
    private static Optional<Component> refusal(ServerPlayer player, Faction faction) {
        Membership member = Membership.of(player);
        if (member.rank().isPresent()) return Optional.of(text("already", member.faction().title()));
        long wait = member.joined().map(day -> day + DAYS_BETWEEN_CHANGES - GameDay.of(player.server)).orElse(0L);
        if (wait > 0) return Optional.of(text("wait", wait));
        return switch (faction) {
            case PIRATES -> player.getInventory().hasAnyMatching(stack -> stack.getItem() instanceof BannerItem)
                    ? Optional.empty() : Optional.of(text("needs_flag"));
            case MARINES -> PublicFace.of(player).bounty() > 0 ? Optional.of(text("wanted")) : Optional.empty();
            case BOUNTY_HUNTERS -> Wallet.hasCollected(player) ? Optional.empty() : Optional.of(text("needs_catch"));
            case REVOLUTIONARIES -> Optional.empty();
            case CELESTIAL_DRAGONS -> Optional.of(text("not_asked"));
        };
    }

    private static void join(ServerPlayer player, Faction faction) {
        Membership.update(player, member -> member.join(faction.ranks().getFirst(), GameDay.of(player.server)));
        player.displayClientMessage(text("joined", faction.title()), false);
    }

    /** Si perdono rango, merito e incarico. */
    static void leave(ServerPlayer player) {
        Membership member = Membership.of(player);
        if (member.rank().isEmpty()) return;
        int grade = Membership.rankOf(player).orElseThrow().grade();
        Membership.update(player, Membership::leave);
        player.displayClientMessage(text("left", member.faction().title()), false);
        if (member.isIn(Faction.MARINES)) Bounties.raise(player, Deed.DESERT.raise() * grade);
    }

    public static void addMerit(ServerPlayer player, long merit) {
        Membership.update(player, member -> member.withMerit(member.merit() + merit));
    }

    /** Un cacciatore ha riscosso. Un civile no: la prima riscossione gli serve solo per entrare. */
    public static void collected(ServerPlayer player, long amount, long bounty) {
        if (Membership.of(player).isIn(Faction.BOUNTY_HUNTERS)) Membership.update(player, member -> member.withMerit(member.merit() + amount).withPrize(bounty));
    }

    /** Un rivoluzionario nascosto viene scoperto. @return falso se non lo era */
    public static boolean expose(ServerPlayer player) {
        Membership member = Membership.of(player);
        if (!member.isIn(Faction.REVOLUTIONARIES) || member.exposed()) return false;
        Membership.update(player, Membership::discovered);
        player.displayClientMessage(text("exposed"), false);
        return true;
    }

    private static Component text(String name, Object... arguments) {
        return Component.translatable("message.crazypiece.faction." + name, arguments);
    }

    // ---- comandi

    public static LiteralArgumentBuilder<CommandSourceStack> factionCommand() {
        var names = Stream.concat(Arrays.stream(Faction.values()).map(Faction::getSerializedName), Stream.of("nessuna")).toList();
        return command("fazione", names, (player, name) -> {
            if (name.equals("nessuna")) Membership.update(player, member -> Membership.CIVILIAN);
            else if (name.equals(Faction.CELESTIAL_DRAGONS.getSerializedName())) setRank(player, Rank.WORLD_NOBLE);
            else Membership.update(player, member -> member.join(find(Faction.values(), name).ranks().getFirst(), GameDay.of(player.server)));
        });
    }

    public static LiteralArgumentBuilder<CommandSourceStack> rankCommand() {
        return command("rango", Arrays.stream(Rank.values()).map(Rank::getSerializedName).toList(), (player, name) -> {
            setRank(player, find(Rank.values(), name));
        });
    }

    /** Senza chiedere nulla: per i comandi. Se i posti sono finiti, lo perde chi lo tiene da più tempo. */
    public static void setRank(ServerPlayer player, Rank rank) {
        Rank step = rank;
        while (step.seats() > 0 && step.below() != null) step = step.below();
        Rank reached = step;
        Seats.release(player.server, seat -> seat.who().equals(player.getUUID()));
        Membership.update(player, member -> (member.isIn(rank.faction()) ? member : member.join(reached, GameDay.of(player.server))).withRank(reached));
        // Un Drago Celeste tiene il suo posto anche salendo.
        claim(player, rank.faction().ranks().getFirst());
        claim(player, rank);
        SeatView.refresh(player);
        PublicFace.refresh(player);
    }

    private static void claim(ServerPlayer player, Rank rank) {
        long now = System.currentTimeMillis();
        if (rank.seats() == 0 || Seats.take(player, rank, now)) return;
        Seats.Seat oldest = Seats.of(player.server, rank).getFirst();
        Seats.release(player.server, oldest::equals);
        Seats.take(player, rank, now);
    }

    public static LiteralArgumentBuilder<CommandSourceStack> meritCommand() {
        return Commands.literal("merito")
                .executes(context -> show(context, context.getSource().getPlayerOrException()))
                .then(Commands.argument("chi", EntityArgument.player())
                        .executes(context -> show(context, EntityArgument.getPlayer(context, "chi")))
                        .then(Commands.argument("numero", LongArgumentType.longArg(0)).executes(context -> {
                            ServerPlayer player = EntityArgument.getPlayer(context, "chi");
                            Membership.update(player, member -> member.withMerit(LongArgumentType.getLong(context, "numero")));
                            return show(context, player);
                        })));
    }

    private interface Change {
        void apply(ServerPlayer player, String name);
    }

    private static LiteralArgumentBuilder<CommandSourceStack> command(String name, List<String> values, Change change) {
        return Commands.literal(name)
                .executes(context -> show(context, context.getSource().getPlayerOrException()))
                .then(Commands.argument("chi", EntityArgument.player())
                        .executes(context -> show(context, EntityArgument.getPlayer(context, "chi")))
                        .then(Commands.argument("nome", StringArgumentType.word()).suggests((context, builder) -> SharedSuggestionProvider.suggest(values, builder))
                                .executes(context -> {
                                    ServerPlayer player = EntityArgument.getPlayer(context, "chi");
                                    String value = StringArgumentType.getString(context, "nome");
                                    if (!values.contains(value)) {
                                        context.getSource().sendFailure(text("unknown", value));
                                        return 0;
                                    }
                                    change.apply(player, value);
                                    return show(context, player);
                                })));
    }

    private static <T extends StringRepresentable> T find(T[] values, String name) {
        return Arrays.stream(values).filter(each -> each.getSerializedName().equals(name)).findFirst().orElseThrow();
    }

    private static int show(CommandContext<CommandSourceStack> context, ServerPlayer player) {
        Membership member = Membership.of(player);
        Component line = Membership.rankOf(player).map(rank -> text("shown", player.getName(), rank.faction().title(), rank.title(), member.merit()))
                .orElseGet(() -> text("civilian", player.getName()));
        context.getSource().sendSuccess(() -> line, false);
        return 1;
    }
}
