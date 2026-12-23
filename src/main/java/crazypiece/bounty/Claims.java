package crazypiece.bounty;

import crazypiece.combat.Defeat;
import crazypiece.combat.Defeats;
import crazypiece.data.WorldData;
import crazypiece.faction.Factions;
import crazypiece.faction.Faction;
import crazypiece.faction.Membership;
import crazypiece.money.Belly;
import crazypiece.money.Wallet;
import crazypiece.people.Choice;
import crazypiece.people.Job;
import crazypiece.people.Fighter;
import crazypiece.people.People;
import crazypiece.people.Resident;
import crazypiece.people.Talk;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.List;
import java.util.Optional;

/** Chi prende un ricercato e come lo riscuote. Ogni Belly di taglia si paga una volta sola. */
public final class Claims {
    private static final double DEAD_PART = 0.7;
    private static final long BELLY_PER_MERIT = 100_000;

    private Claims() {}

    static void register(IEventBus gameBus) {
        Defeats.addListener(Claims::onDefeat);
        for (Issuer issuer : Issuer.values()) People.addTalk(issuer.payer(), new Talk() {
            @Override
            public List<Choice> choices(ServerPlayer player, Resident resident) {
                long total = waiting(player, issuer);
                if (total == 0) return List.of();
                return List.of(new Choice("collect", Component.translatable("message.crazypiece.bounty.collect.about", Belly.text(total)),
                        Component.translatable("message.crazypiece.bounty.collect"), () -> collect(player, issuer)).lockedBy(Bounties.refusal(player, issuer)));
            }
        });
        // Una riscossione pagata resta scritta finché il portafoglio salvato non la conosce: solo allora si può dimenticare.
        gameBus.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                WantedList.forget(player.server, claim -> claim.hunter().equals(player.getUUID()) && Wallet.hasCollected(player, claim.number()));
            }
        });
    }

    private static void onDefeat(Defeat defeat) {
        if (defeat.loser() instanceof Fighter fighter && fighter.bounty() > 0) {
            share(defeat, fighter.bounty(), fighter.bounty(), Issuer.WORLD_GOVERNMENT, fighter.getType().getDescription());
        }
        if (!(defeat.loser() instanceof ServerPlayer loser)) return;
        for (Issuer issuer : Issuer.values()) {
            Wanted wanted = WantedList.of(loser.server).find(loser.getUUID(), issuer);
            // La Cross Guild chiude il conto solo con i pirati: un duello con chiunque altro non le costa nulla.
            if (wanted == null || wanted.owed() == 0 || issuer == Issuer.CROSS_GUILD && defeat.shares().keySet().stream().noneMatch(Claims::worksForCrossGuild)) continue;
            share(defeat, wanted.owed(), wanted.amount(), issuer, Component.literal(wanted.profile().getName()));
            // Anche la parte di chi non riceve nulla è spesa.
            Bounties.put(loser.server, wanted.settle());
        }
    }

    /** @param owed quanto c'è da pagare per averlo vivo  @param bounty quanto era ricercato in tutto */
    private static void share(Defeat defeat, long owed, long bounty, Issuer issuer, Component name) {
        long prize = Math.round(owed * (issuer == Issuer.CROSS_GUILD ? CrossGuild.share() : defeat.alive() ? 1 : DEAD_PART));
        long left = prize;
        for (var share : defeat.shares().entrySet()) {
            // Le quote sono numeri con la virgola: quel che resta fa da tetto, così la somma non supera mai il premio.
            long part = Math.min((long) ((double) prize * share.getValue()), left);
            left -= part;
            if (share.getKey() != defeat.loser() && part > 0) reward(share.getKey(), part, bounty, issuer, name);
        }
    }

    private static void reward(ServerPlayer hunter, long part, long bounty, Issuer issuer, Component name) {
        Faction faction = Membership.of(hunter).faction();
        if (issuer == Issuer.CROSS_GUILD) {
            if (worksForCrossGuild(hunter)) add(hunter, part, bounty, issuer, name);
            return;
        }
        if (faction == Faction.MARINES) {
            Factions.addMerit(hunter, part / BELLY_PER_MERIT);
        } else if (faction == Faction.BOUNTY_HUNTERS || faction == null && Bounties.posted(hunter.server, hunter.getUUID()) == 0) {
            add(hunter, part, bounty, issuer, name);
        }
    }

    private static boolean worksForCrossGuild(ServerPlayer hunter) {
        return Membership.of(hunter).isIn(Faction.PIRATES);
    }

    private static void add(ServerPlayer hunter, long part, long bounty, Issuer issuer, Component name) {
        WantedList.addClaim(hunter.server, hunter.getUUID(), part, bounty, issuer);
        hunter.displayClientMessage(Component.translatable("message.crazypiece.bounty.caught." + issuer.getSerializedName(), name, Belly.text(part)), false);
    }

    private static List<Claim> of(ServerPlayer hunter, Issuer issuer) {
        return WantedList.of(hunter.server).claims().stream()
                .filter(claim -> claim.issuer() == issuer && claim.hunter().equals(hunter.getUUID()) && !Wallet.hasCollected(hunter, claim.number())).toList();
    }

    /** Quanto lo aspetta all'ufficio. */
    public static long waiting(ServerPlayer hunter, Issuer issuer) {
        return of(hunter, issuer).stream().mapToLong(Claim::amount).sum();
    }

    public static void collect(ServerPlayer hunter, Issuer issuer) {
        var claims = of(hunter, issuer);
        if (claims.isEmpty()) return;
        // Prima il disco sa che la taglia è pagata, poi arrivano i soldi: dopo un crash nessuno può essere pagato due volte.
        WorldData.flush(hunter.server);
        for (Claim claim : claims) {
            if (Wallet.collect(hunter, claim.number(), claim.amount()) && issuer == Issuer.WORLD_GOVERNMENT) Factions.collected(hunter, claim.amount(), claim.bounty());
        }
    }
}
