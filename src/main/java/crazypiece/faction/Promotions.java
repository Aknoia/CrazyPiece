package crazypiece.faction;

import crazypiece.data.GameDay;
import crazypiece.level.Experience;
import crazypiece.money.Belly;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Che cosa serve per salire. Le stesse regole valgono per il server, che decide, e per la pagina, che le mostra. */
public final class Promotions {
    private Promotions() {}

    public record Requirement(Component text, boolean met) {}

    /** Ciò che la fazione conta: per i pirati la taglia, per gli altri il merito. */
    public static long progress(Player player, Faction faction) {
        return faction == Faction.PIRATES ? PublicFace.of(player).bounty() : Membership.of(player).merit();
    }

    public static List<Requirement> requirements(Player player, Rank rank) {
        var needs = new ArrayList<Requirement>();
        String measure = "faction.crazypiece." + rank.faction().getSerializedName() + ".measure";
        if (rank.needed() > 0) needs.add(new Requirement(Component.translatable(measure, Belly.number(rank.needed())), progress(player, rank.faction()) >= rank.needed()));
        if (rank.minLevel() > 0) needs.add(new Requirement(text("level", rank.minLevel()), Experience.of(player).level() >= rank.minLevel()));
        if (rank.prey() > 0) needs.add(new Requirement(text("prey", Belly.text(rank.prey())), Membership.of(player).prize() >= rank.prey()));
        return needs;
    }

    /** Il primo motivo per cui quel rango non si può avere adesso; vuoto se si può. */
    public static Optional<Component> missing(Player player, Rank rank) {
        Membership member = Membership.of(player);
        if (rank.entry() == Rank.Entry.CLOSED) return Optional.of(text("closed." + rank.getSerializedName()));
        if (rank.entry() == Rank.Entry.LOTTERY) return Optional.of(text("lottery"));
        if (Membership.rankOf(player).orElse(null) != rank.below()) return Optional.of(text("first", rank.below() == null ? rank.faction().title() : rank.below().title()));
        for (Requirement each : requirements(player, rank)) {
            if (!each.met) return Optional.of(text("needs", each.text));
        }
        if (rank.entry() != Rank.Entry.TRIAL) return Optional.empty();
        if (member.triedOn() == GameDay.of(player.level())) return Optional.of(text("tried"));
        return member.duty().isPresent() ? Optional.of(text("busy")) : Optional.empty();
    }

    /** Sale finché può, tranne dove serve una prova. Va chiamato quando cambia ciò che un rango chiede. */
    public static void check(ServerPlayer player) {
        Rank above = Membership.rankOf(player).map(Rank::above).orElse(null);
        if (above != null && above.entry() == Rank.Entry.ALONE && missing(player, above).isEmpty()) Membership.update(player, member -> member.withRank(above));
    }

    private static Component text(String name, Object... arguments) {
        return Component.translatable("message.crazypiece.rank." + name, arguments);
    }
}
