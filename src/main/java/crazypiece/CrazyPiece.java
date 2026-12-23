package crazypiece;

import crazypiece.fruit.bara.BaraPiece;
import crazypiece.combat.Borrowed;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import crazypiece.fruit.DevilFruit;
import crazypiece.fruit.DevilFruits;
import crazypiece.fx.FxBurst;
import crazypiece.fx.FxHolds;
import crazypiece.haki.HakiEvents;
import crazypiece.combat.Defeats;
import crazypiece.combat.Haze;
import crazypiece.combat.Helpless;
import crazypiece.combat.Witnesses;
import crazypiece.faction.CrewRequest;
import crazypiece.faction.FactionRequest;
import crazypiece.faction.Factions;
import crazypiece.faction.Lottery;
import net.neoforged.bus.api.IEventBus;
import crazypiece.level.Levels;
import crazypiece.fruit.hie.MeltingIce;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import crazypiece.bounty.Arrest;
import crazypiece.bounty.Bounties;
import crazypiece.bounty.ChooseEpithet;
import crazypiece.bounty.NewsFlash;
import crazypiece.bounty.Newspaper;
import crazypiece.bounty.Poster;
import crazypiece.money.Cash;
import crazypiece.money.ExchangeAction;
import crazypiece.money.ExchangeView;
import crazypiece.money.Money;
import crazypiece.money.Withdraw;
import crazypiece.money.Trade;
import crazypiece.people.Patrols;
import crazypiece.people.People;
import crazypiece.people.ResidentView;
import crazypiece.people.Speak;
import crazypiece.move.MoveKey;
import crazypiece.move.Moves;
import net.neoforged.neoforge.common.NeoForge;
import crazypiece.combat.Ongoing;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.minecraft.resources.ResourceLocation;
import crazypiece.data.SavedData;
import crazypiece.data.WorldConfig;
import crazypiece.move.SetQuickSlot;
import crazypiece.fruit.yuki.Snow;
import crazypiece.level.SpendPoints;
import crazypiece.fruit.numa.Store;
import crazypiece.combat.Unconscious;
import crazypiece.fruit.doru.Wax;
import crazypiece.fruit.doru.WaxDouble;
import crazypiece.combat.Zone;

@Mod(CrazyPiece.ID)
public final class CrazyPiece {
    public static final String ID = "crazypiece";
    private static final String NETWORK_VERSION = "7";

    public CrazyPiece(IEventBus modBus, ModContainer mod) {
        FxHolds.register(modBus);
        SavedData.register(modBus);
        Moves.register(NeoForge.EVENT_BUS);
        DevilFruits.register(modBus);
        Borrowed.register(modBus, MeltingIce.BLOCK, Snow.BLOCK, Wax.BLOCK);
        WaxDouble.register(modBus);
        Haze.register(modBus);
        Store.register(modBus);
        BaraPiece.register(modBus);
        Defeats.register(NeoForge.EVENT_BUS);
        Levels.register(modBus, NeoForge.EVENT_BUS, mod);
        People.register(modBus, NeoForge.EVENT_BUS);
        Newspaper.register(modBus);
        Poster.register(modBus);
        Arrest.register(modBus, NeoForge.EVENT_BUS);
        Cash.register(modBus, NeoForge.EVENT_BUS);
        Money.register(modBus, NeoForge.EVENT_BUS);
        Witnesses.register(NeoForge.EVENT_BUS);
        Factions.register(NeoForge.EVENT_BUS);
        Bounties.register(NeoForge.EVENT_BUS);
        WorldConfig.register(mod);
        Ongoing.register(NeoForge.EVENT_BUS);
        Zone.register(NeoForge.EVENT_BUS);
        Helpless.register(modBus, NeoForge.EVENT_BUS);
        Unconscious.register(NeoForge.EVENT_BUS);
        HakiEvents.register(NeoForge.EVENT_BUS);
        modBus.addListener(CrazyPiece::registerPayloads);
        NeoForge.EVENT_BUS.addListener(CrazyPiece::registerCommands);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ID, path);
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar(NETWORK_VERSION)
                .playToClient(FxBurst.TYPE, FxBurst.STREAM_CODEC, FxBurst::handle)
                .playToServer(MoveKey.TYPE, MoveKey.STREAM_CODEC, MoveKey::handle)
                .playToServer(SetQuickSlot.TYPE, SetQuickSlot.STREAM_CODEC, SetQuickSlot::handle)
                .playToServer(SpendPoints.TYPE, SpendPoints.STREAM_CODEC, SpendPoints::handle)
                .playToClient(ResidentView.TYPE, ResidentView.STREAM_CODEC, ResidentView::handle)
                .playToServer(Speak.TYPE, Speak.STREAM_CODEC, Speak::handle)
                .playToServer(Trade.TYPE, Trade.STREAM_CODEC, Trade::handle)
                .playToServer(ExchangeAction.TYPE, ExchangeAction.STREAM_CODEC, ExchangeAction::handle)
                .playToClient(ExchangeView.TYPE, ExchangeView.STREAM_CODEC, ExchangeView::handle)
                .playToServer(Withdraw.TYPE, Withdraw.STREAM_CODEC, Withdraw::handle)
                .playToServer(FactionRequest.TYPE, FactionRequest.STREAM_CODEC, FactionRequest::handle)
                .playToServer(CrewRequest.TYPE, CrewRequest.STREAM_CODEC, CrewRequest::handle)
                .playToServer(ChooseEpithet.TYPE, ChooseEpithet.STREAM_CODEC, ChooseEpithet::handle)
                .playToClient(NewsFlash.TYPE, NewsFlash.STREAM_CODEC, NewsFlash::handle);
    }

    /** {@code /crazypiece togli_frutto} toglie il potere, per poter mangiare un altro frutto. Gli altri sono in {@link Levels} e {@link HakiEvents}. */
    private static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(ID)
                .requires(source -> source.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Levels.levelCommand())
                .then(Levels.xpCommand())
                .then(Levels.resetCommand())
                .then(HakiEvents.command())
                .then(Money.command())
                .then(People.command())
                .then(Patrols.command())
                .then(Factions.factionCommand())
                .then(Factions.rankCommand())
                .then(Factions.meritCommand())
                .then(Lottery.command())
                .then(Bounties.command())
                .then(Commands.literal("togli_frutto").executes(context -> {
                    DevilFruit.removeFrom(context.getSource().getPlayerOrException());
                    context.getSource().sendSuccess(
                            () -> Component.translatable("message.crazypiece.power_removed"), false);
                    return 1;
                })));
    }
}
