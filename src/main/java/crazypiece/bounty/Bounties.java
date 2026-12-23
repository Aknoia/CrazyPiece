package crazypiece.bounty;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import crazypiece.faction.Promotions;
import crazypiece.faction.Faction;
import crazypiece.faction.Membership;
import crazypiece.faction.PublicFace;
import crazypiece.faction.Relations;
import crazypiece.money.Belly;
import crazypiece.people.Choice;
import crazypiece.people.Job;
import crazypiece.people.People;
import crazypiece.people.Resident;
import crazypiece.people.Talk;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringUtil;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

/** Le taglie. L'unico punto che le cambia: qui si avvisa il mondo e si ricalcola ciò che ne dipende. */
public final class Bounties {
    public static final int EPITHET_LENGTH = 24;
    /** Sotto questo aumento non è una notizia. */
    private static final double NEWS_RAISE = 0.1;

    private static final int POSTERS_SHOWN = 20;

    private Bounties() {}

    public static void register(IEventBus gameBus) {
        OwnBounty.load();
        Deeds.register(gameBus);
        Claims.register(gameBus);
        CrossGuild.register();
        People.addTalk(Job.CROSS_GUILD_CONTACT, new Talk() {
            @Override
            public Optional<Component> greeting(ServerPlayer player, Resident resident) {
                return refusal(player, Issuer.CROSS_GUILD);
            }
        });
        for (Issuer issuer : Issuer.values()) People.addTalk(issuer.payer(), new Talk() {
            @Override
            public List<Choice> choices(ServerPlayer player, Resident resident) {
                return posted(player.server, issuer).stream().limit(POSTERS_SHOWN).map(wanted -> poster(player, wanted)).toList();
            }
        });
        gameBus.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) OwnBounty.refresh(player);
        });
        gameBus.addListener(EventPriority.LOW, (PlayerEvent.Clone event) -> {
            if (event.getEntity() instanceof ServerPlayer player) OwnBounty.refresh(player);
        });
    }

    private static Choice poster(ServerPlayer player, Wanted wanted) {
        String name = wanted.profile().getName() + (wanted.epithet().isEmpty() ? "" : ", " + wanted.epithet());
        return new Choice("poster/" + wanted.profile().getId(), Component.translatable("message.crazypiece.bounty.poster.about", name, wanted.issuer().price(wanted.amount())),
                Component.translatable("message.crazypiece.bounty.poster"), () -> ItemHandlerHelper.giveItemToPlayer(player, Poster.of(wanted))).lockedBy(refusal(player, wanted.issuer()));
    }

    /** Perché chi mette quelle taglie non lo serve. */
    static Optional<Component> refusal(ServerPlayer player, Issuer issuer) {
        if (issuer == Issuer.CROSS_GUILD) {
            return Membership.of(player).isIn(Faction.PIRATES) ? Optional.empty() : Optional.of(Component.translatable("message.crazypiece.cross_guild.refused"));
        }
        return Relations.isMarineEnemy(player) ? Optional.of(Component.translatable("message.crazypiece.office.refused")) : Optional.empty();
    }

    /** Quanto è ricercato dal Governo; 0 finché non esce il primo manifesto. */
    public static long posted(MinecraftServer server, UUID who) {
        Wanted wanted = WantedList.of(server).find(who, Issuer.WORLD_GOVERNMENT);
        return wanted != null && wanted.isPosted() ? wanted.amount() : 0;
    }

    /** Quanto è ricercato dalla Cross Guild. */
    public static long stars(MinecraftServer server, UUID who) {
        Wanted wanted = WantedList.of(server).find(who, Issuer.CROSS_GUILD);
        return wanted == null ? 0 : wanted.amount();
    }

    /** Anche la minaccia che non è ancora su un manifesto. */
    public static long threat(MinecraftServer server, UUID who) {
        Wanted wanted = WantedList.of(server).find(who, Issuer.WORLD_GOVERNMENT);
        return wanted == null ? 0 : wanted.amount();
    }

    /** I ricercati con il manifesto, dal più pericoloso. */
    static List<Wanted> posted(MinecraftServer server, Issuer issuer) {
        return WantedList.of(server).all().values().stream().filter(wanted -> wanted.issuer() == issuer && wanted.isPosted()).sorted(Comparator.comparingLong(Wanted::amount).reversed()).toList();
    }

    public static void raise(ServerPlayer player, long by) {
        if (by <= 0) throw new IllegalArgumentException("Not a raise: " + by);
        Wanted before = WantedList.of(player.server).find(player.getUUID(), Issuer.WORLD_GOVERNMENT);
        Wanted from = before != null ? before : new Wanted(player.getGameProfile(), "", false, 0, 0, Issuer.WORLD_GOVERNMENT);
        // Il profilo di adesso: nome e skin possono essere cambiati.
        put(player.server, new Wanted(player.getGameProfile(), from.epithet(), from.mayName(), from.amount(), from.paid(), from.issuer()).raise(by));
        player.displayClientMessage(Component.translatable("message.crazypiece.bounty.raised"), true);
    }

    static void put(MinecraftServer server, Wanted wanted) {
        Wanted before = WantedList.of(server).find(wanted.profile().getId(), wanted.issuer());
        WantedList.put(server, wanted);
        refresh(server, wanted.profile().getId());
        long known = before != null && before.isPosted() ? before.amount() : 0;
        if (wanted.isPosted() && wanted.amount() > known && wanted.amount() - known >= known * NEWS_RAISE) News.publish(server, wanted, known == 0);
    }

    private static void refresh(MinecraftServer server, UUID who) {
        ServerPlayer player = server.getPlayerList().getPlayer(who);
        if (player == null) return;
        OwnBounty.refresh(player);
        PublicFace.refresh(player);
        Promotions.check(player);
    }

    /** Il giocatore sceglie il proprio epiteto, una volta per ogni aumento. */
    static void name(ServerPlayer player, String text) {
        String clean = clean(text);
        if (clean.isEmpty() || !OwnBounty.of(player).mayName()) return;
        player.getTextFilter().processStreamMessage(clean).thenAcceptAsync(filtered -> {
            Wanted wanted = WantedList.of(player.server).find(player.getUUID(), Issuer.WORLD_GOVERNMENT);
            if (wanted == null || !wanted.mayName()) return;
            if (filtered.isFiltered()) player.displayClientMessage(Component.translatable("message.crazypiece.bounty.refused"), false);
            else put(player.server, wanted.named(clean));
        }, player.server);
    }

    private static String clean(String text) {
        String clean = StringUtil.filterText(text).strip();
        return clean.length() > EPITHET_LENGTH ? "" : clean;
    }

    // ---- comando

    /** {@code taglia [chi [cifra | epiteto <testo>]]}: vale anche per chi è uscito, se è ricercato. */
    public static LiteralArgumentBuilder<CommandSourceStack> command() {
        return Commands.literal("taglia")
                .executes(context -> show(context, context.getSource().getPlayerOrException().getGameProfile()))
                .then(Commands.argument("chi", StringArgumentType.word())
                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(profiles(context.getSource().getServer()).map(GameProfile::getName).distinct(), builder))
                        .executes(context -> withProfile(context, profile -> show(context, profile)))
                        .then(Commands.argument("cifra", LongArgumentType.longArg(0)).executes(context -> withProfile(context, profile -> {
                            set(context.getSource().getServer(), profile, LongArgumentType.getLong(context, "cifra"));
                            return show(context, profile);
                        })))
                        .then(Commands.literal("epiteto").then(Commands.argument("testo", StringArgumentType.greedyString()).executes(context -> withProfile(context, profile -> {
                            var server = context.getSource().getServer();
                            Wanted wanted = WantedList.of(server).find(profile.getId(), Issuer.WORLD_GOVERNMENT);
                            if (wanted != null) put(server, wanted.named(clean(StringArgumentType.getString(context, "testo"))));
                            return show(context, profile);
                        })))));
    }

    private interface Use {
        int apply(GameProfile profile);
    }

    private static Stream<GameProfile> profiles(MinecraftServer server) {
        return Stream.concat(server.getPlayerList().getPlayers().stream().map(ServerPlayer::getGameProfile),
                WantedList.of(server).all().values().stream().map(Wanted::profile));
    }

    private static int withProfile(CommandContext<CommandSourceStack> context, Use use) {
        String name = StringArgumentType.getString(context, "chi");
        Optional<GameProfile> profile = profiles(context.getSource().getServer()).filter(each -> each.getName().equalsIgnoreCase(name)).findFirst();
        if (profile.isPresent()) return use.apply(profile.get());
        context.getSource().sendFailure(Component.translatable("message.crazypiece.bounty.unknown", name));
        return 0;
    }

    static void set(MinecraftServer server, GameProfile profile, long amount) {
        Wanted before = WantedList.of(server).find(profile.getId(), Issuer.WORLD_GOVERNMENT);
        if (amount == 0) {
            WantedList.remove(server, profile.getId(), Issuer.WORLD_GOVERNMENT);
            refresh(server, profile.getId());
        } else {
            put(server, new Wanted(profile, before == null ? "" : before.epithet(), amount >= Wanted.FIRST_POSTER, amount,
                    before == null ? 0 : Math.min(before.paid(), amount), Issuer.WORLD_GOVERNMENT));
        }
    }

    private static int show(CommandContext<CommandSourceStack> context, GameProfile profile) {
        Wanted wanted = WantedList.of(context.getSource().getServer()).find(profile.getId(), Issuer.WORLD_GOVERNMENT);
        Component line = wanted == null ? Component.translatable("message.crazypiece.bounty.none", profile.getName())
                : Component.translatable("message.crazypiece.bounty.shown", profile.getName(), wanted.epithet(), Belly.text(wanted.amount()), Belly.text(wanted.owed()));
        context.getSource().sendSuccess(() -> line, false);
        return 1;
    }
}
