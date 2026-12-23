package crazypiece.faction;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import crazypiece.CrazyPiece;
import crazypiece.combat.Defeat;
import crazypiece.combat.Defeats;
import crazypiece.combat.Witnesses;
import crazypiece.data.GameDay;
import crazypiece.data.WorldConfig;
import crazypiece.level.Experience;
import crazypiece.money.Belly;
import crazypiece.money.Wallet;
import crazypiece.people.Choice;
import crazypiece.people.People;
import crazypiece.people.Resident;
import crazypiece.people.Talk;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Gli incarichi: chi li dà, a che punto sono, che cosa rendono. Uno alla volta, e ognuno una volta al giorno. */
final class Duties {
    private static final Logger LOGGER = LogUtils.getLogger();
    /** Chi ha aiutato poco non può dire di averlo fatto lui. */
    private static final float ENOUGH_SHARE = 0.5f;

    private static volatile Map<ResourceLocation, Assignment> assignments = Map.of();
    private static ModConfigSpec.LongValue marinePay;

    private Duties() {}

    static void register(IEventBus gameBus) {
        WorldConfig.section("factions", builder -> marinePay = builder.comment("Belly a marine can collect each game day, for every rank.")
                .defineInRange("marinePay", 10_000L, 0, 1_000_000_000L));
        gameBus.addListener((AddReloadListenerEvent event) -> event.addListener(new Loader()));
        gameBus.addListener(EventPriority.LOWEST, (LivingDeathEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) loseTrial(player);
        });
        Defeats.addListener(Duties::count);
        for (Faction faction : Faction.values()) {
            if (faction.recruiter() != null) People.addTalk(faction.recruiter(), new Giver(faction));
        }
    }

    // ---- chi li dà

    private record Giver(Faction faction) implements Talk {
        @Override
        public List<Choice> choices(ServerPlayer player, Resident resident) {
            Membership member = Membership.of(player);
            if (!member.isIn(faction)) return List.of();
            var choices = new ArrayList<Choice>();
            if (faction == Faction.MARINES) choices.add(pay(player));
            member.duty().ifPresent(duty -> {
                Assignment current = assignment(duty);
                if (current != null && current.goal() instanceof Goal.Deliver goal) choices.add(hand(player, duty, goal));
            });
            long day = GameDay.of(player.server);
            assignments.forEach((id, each) -> {
                if (!each.suits(member.faction(), Membership.rankOf(player), Experience.of(player).level())) return;
                boolean mine = member.duty().filter(duty -> duty.assignment().equals(id)).isPresent();
                if (mine) return;
                Optional<Component> locked = member.duty().isPresent() ? Optional.of(text("busy"))
                        : member.hasFinished(id, day) ? Optional.of(text("done_today")) : Optional.empty();
                choices.add(new Choice("duty/" + id, about(id, each), text("take"), () -> take(player, id, each, Optional.empty())).lockedBy(locked));
            });
            return choices;
        }
    }

    private static Component about(ResourceLocation id, Assignment assignment) {
        MutableComponent about = Component.empty().append(Duty.title(id)).append(". ").append(Duty.description(id, assignment.goal().count())).append(".");
        if (assignment.merit() > 0) about.append(" ").append(text("merit", assignment.merit()));
        if (assignment.belly() > 0) about.append(" ").append(Belly.text(assignment.belly())).append(".");
        if (assignment.unseen()) about.append(" ").append(text("unseen"));
        return about;
    }

    /** I giorni persi non si sommano. */
    private static Choice pay(ServerPlayer player) {
        Membership member = Membership.of(player);
        long amount = WorldConfig.read(marinePay) * Membership.rankOf(player).orElseThrow().grade();
        long day = GameDay.of(player.server);
        return new Choice("pay", text("pay.about", Belly.text(amount)), text("pay"), () -> {
            Membership.update(player, it -> it.paidOn(day));
            Wallet.earn(player, amount);
        }).lockedBy(member.paidOn() == day ? Optional.of(text("paid_today")) : Optional.empty());
    }

    private static Choice hand(ServerPlayer player, Duty duty, Goal.Deliver goal) {
        int have = player.getInventory().items.stream().filter(goal.what()).mapToInt(ItemStack::getCount).sum();
        return new Choice("deliver", Component.empty().append(duty.title()).append(". ").append(duty.description()), text("deliver"), () -> {
            int left = goal.count();
            for (ItemStack stack : player.getInventory().items) {
                if (left == 0) break;
                if (!goal.what().test(stack)) continue;
                int taken = Math.min(left, stack.getCount());
                stack.shrink(taken);
                left -= taken;
            }
            complete(player, duty);
        }).lockedBy(have < goal.count() ? Optional.of(text("not_enough", have, goal.count())) : Optional.empty());
    }

    // ---- a che punto sono

    private static Assignment assignment(Duty duty) {
        return assignments.get(duty.assignment());
    }

    private static void take(ServerPlayer player, ResourceLocation id, Assignment assignment, Optional<Rank> trial) {
        Membership.update(player, member -> member.withDuty(new Duty(id, 0, assignment.goal().count(), assignment.unseen(), trial)));
    }

    /** Chiede la prova per il gradino dopo. */
    static void takeTrial(ServerPlayer player) {
        Rank target = Membership.rankOf(player).map(Rank::above).orElse(null);
        if (target == null || target.entry() != Rank.Entry.TRIAL || Promotions.missing(player, target).isPresent()) return;
        if (target.seats() > 0 && Seats.free(player.server, target, System.currentTimeMillis()) == 0) {
            player.displayClientMessage(text("no_seat"), false);
            return;
        }
        ResourceLocation id = trialOf(target);
        Assignment trial = assignments.get(id);
        if (trial == null) {
            LOGGER.error("There is no trial for {}: {}", target.getSerializedName(), id);
            player.displayClientMessage(text("no_trial"), false);
            return;
        }
        // Il tentativo è speso appena comincia: uscire non lo ridà.
        Membership.update(player, member -> member.triedOn(GameDay.of(player.server)));
        take(player, id, trial, Optional.of(target));
    }

    static ResourceLocation trialOf(Rank rank) {
        return CrazyPiece.id("trial/" + rank.getSerializedName());
    }

    private static void count(Defeat defeat) {
        // Un arresto annulla la morte: chi è in prova l'ha persa lo stesso.
        if (defeat.alive() && defeat.loser() instanceof ServerPlayer arrested) loseTrial(arrested);
        defeat.shares().forEach((player, share) -> {
            if (share < ENOUGH_SHARE) return;
            Membership.of(player).duty().ifPresent(duty -> {
                Assignment assignment = assignment(duty);
                if (assignment == null || !(assignment.goal() instanceof Goal.Defeat goal) || !defeat.loser().getType().is(goal.who())) return;
                if (!duty.unseen()) advance(player, duty.assignment());
                else Witnesses.judge(player, defeat.loser(), (who, seen) -> {
                    if (!isStill(who, duty.assignment())) return;
                    if (seen) fail(who, "seen");
                    else advance(who, duty.assignment());
                });
            });
        });
    }

    private static boolean isStill(ServerPlayer player, ResourceLocation id) {
        return Membership.of(player).duty().filter(duty -> duty.assignment().equals(id)).isPresent();
    }

    private static void advance(ServerPlayer player, ResourceLocation id) {
        if (!isStill(player, id)) return;
        Duty next = Membership.of(player).duty().orElseThrow().advance();
        if (next.done() >= next.count()) complete(player, next);
        else Membership.update(player, member -> member.withDuty(next));
    }

    private static void complete(ServerPlayer player, Duty duty) {
        Assignment assignment = assignment(duty);
        Membership.update(player, member -> {
            Membership after = member.finish(duty.assignment(), GameDay.of(player.server)).withMerit(member.merit() + assignment.merit());
            return duty.trial().filter(rank -> rank.seats() == 0).map(after::withRank).orElse(after);
        });
        // Il posto era libero quando la prova è cominciata: qualcuno può essere arrivato prima.
        boolean late = duty.trial().filter(rank -> rank.seats() > 0 && !Seats.take(player, rank, System.currentTimeMillis())).isPresent();
        Wallet.earn(player, assignment.belly());
        player.displayClientMessage(text(late ? "late" : "completed", duty.title()), false);
    }

    private static void loseTrial(ServerPlayer player) {
        if (Membership.of(player).duty().flatMap(Duty::trial).isPresent()) fail(player, "trial_lost");
    }

    /** Oggi quell'incarico non si riprova. */
    static void fail(ServerPlayer player, String reason) {
        Membership.of(player).duty().ifPresent(duty -> {
            Membership.update(player, member -> member.finish(duty.assignment(), GameDay.of(player.server)));
            player.displayClientMessage(text(reason, duty.title()), false);
        });
    }

    private static Component text(String name, Object... arguments) {
        return Component.translatable("message.crazypiece.duty." + name, arguments);
    }

    private static final class Loader extends SimpleJsonResourceReloadListener {
        private Loader() {
            super(new Gson(), "assignment");
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager resources, ProfilerFiller profiler) {
            var ops = RegistryOps.create(JsonOps.INSTANCE, getRegistryLookup());
            var read = new TreeMap<ResourceLocation, Assignment>();
            files.forEach((file, json) -> Assignment.CODEC.parse(ops, json).resultOrPartial(problem -> LOGGER.error("Assignment {}: {}", file, problem))
                    .ifPresent(assignment -> read.put(file, assignment)));
            assignments = read;
        }
    }
}
