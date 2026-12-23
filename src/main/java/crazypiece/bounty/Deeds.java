package crazypiece.bounty;

import crazypiece.combat.Defeat;
import crazypiece.combat.Defeats;
import crazypiece.combat.Witnesses;
import crazypiece.data.GameDay;
import crazypiece.faction.Faction;
import crazypiece.faction.Factions;
import crazypiece.faction.Membership;
import crazypiece.faction.PublicFace;
import crazypiece.level.Levels;
import crazypiece.people.Fighter;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

import java.util.function.Predicate;
import java.util.function.UnaryOperator;

/** Riconosce le imprese e, se qualcuno le ha viste, fa salire la taglia. */
final class Deeds {
    private static final int MOBS_A_DAY = 20;
    private static final int WANTED_PART = 10;

    /**
     * @param allowed falso se oggi non vale più  @param mark lo segna come fatto oggi  @param againstGovernment smaschera un rivoluzionario
     */
    private record Feat(long raise, Predicate<WantedList.Day> allowed, UnaryOperator<WantedList.Day> mark, boolean againstGovernment) {}

    private Deeds() {}

    static void register(IEventBus gameBus) {
        Defeats.addListener(Deeds::onDefeat);
        gameBus.addListener((LivingDamageEvent.Post event) -> {
            if (event.getEntity() instanceof Player victim && event.getSource().getEntity() instanceof ServerPlayer actor && victim != actor
                    && PublicFace.of(victim).faction() == Faction.CELESTIAL_DRAGONS) {
                judge(actor, victim, new Feat(Deed.HIT_DRAGON.raise(), day -> !day.dragon(), WantedList.Day::withDragon, true));
            }
        });
    }

    private static void onDefeat(Defeat defeat) {
        LivingEntity loser = defeat.loser();
        defeat.shares().forEach((actor, share) -> {
            Feat feat = actor == loser ? null : feat(actor, loser, share);
            if (feat != null) judge(actor, loser, feat);
        });
    }

    private static Feat feat(ServerPlayer actor, LivingEntity loser, float share) {
        if (loser instanceof Fighter prey && prey.bounty() > 0) {
            return Membership.of(actor).isIn(Faction.PIRATES)
                    ? new Feat(Math.round((double) prey.bounty() / WANTED_PART * share), day -> day.mobs() < MOBS_A_DAY, WantedList.Day::withMob, false) : null;
        }
        if (loser instanceof Mob mob) {
            return mob.getType().is(Witnesses.MARINES)
                    ? new Feat(Math.round(Deed.BEAT_MARINE.raise() * Levels.worth(mob) * share), day -> day.mobs() < MOBS_A_DAY, WantedList.Day::withMob, true) : null;
        }
        if (!(loser instanceof ServerPlayer player)) return null;
        Predicate<WantedList.Day> first = day -> !day.beaten().contains(player.getUUID());
        UnaryOperator<WantedList.Day> mark = day -> day.withBeaten(player.getUUID());
        Membership member = Membership.of(player);
        if (member.isIn(Faction.MARINES)) {
            return new Feat(Math.round((double) Deed.BEAT_MARINE_PLAYER.raise() * Membership.rankOf(player).orElseThrow().grade() * share), first, mark, true);
        }
        long bounty = Bounties.posted(player.server, player.getUUID());
        return bounty > 0 && Membership.of(actor).isIn(Faction.PIRATES)
                ? new Feat(Math.round((double) bounty / WANTED_PART * share), first, mark, false) : null;
    }

    private static void judge(ServerPlayer actor, LivingEntity victim, Feat feat) {
        if (feat.raise <= 0 || isExempt(actor) || !feat.allowed.test(today(actor))) return;
        Witnesses.judge(actor, victim, (who, seen) -> {
            // Intanto può averne fatta un'altra uguale, o essersi arruolato.
            WantedList.Day today = today(who);
            if (!seen || isExempt(who) || !feat.allowed.test(today)) return;
            WantedList.putDay(who.server, who.getUUID(), feat.mark.apply(today));
            boolean exposed = feat.againstGovernment && Factions.expose(who);
            Bounties.raise(who, feat.raise + (exposed ? Deed.EXPOSED.raise() : 0));
        });
    }

    private static WantedList.Day today(ServerPlayer player) {
        return WantedList.of(player.server).day(player.getUUID(), GameDay.of(player.server));
    }

    /** Il Governo non mette taglie sui suoi. */
    private static boolean isExempt(ServerPlayer player) {
        Membership member = Membership.of(player);
        return member.isIn(Faction.MARINES) || member.isIn(Faction.CELESTIAL_DRAGONS);
    }
}
