package crazypiece.bounty;

import crazypiece.data.WorldConfig;
import crazypiece.faction.Membership;
import crazypiece.faction.Rank;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.ModConfigSpec;

/** La Cross Guild mette taglie sui marine (capitolo 1058). Chi le riscuote riceve solo una parte della cifra scritta. */
public final class CrossGuild {
    public static final long STAR = 100_000_000, CROWN = 1_000_000_000;
    private static ModConfigSpec.DoubleValue share;

    private CrossGuild() {}

    static void register() {
        WorldConfig.section("crossGuild", builder -> share = builder.comment("Part of the written bounty the Cross Guild really pays.")
                .defineInRange("crossGuildShare", 0.01, 0, 1));
    }

    static double share() {
        return WorldConfig.read(share);
    }

    /** Quanto vale quel grado; 0 se non lo cercano. Koby, un capitano, vale cinque stelle; un ammiraglio tre corone; Sakazuki cinque. */
    public static long worth(Rank rank) {
        return switch (rank) {
            case CAPTAIN -> 5 * STAR;
            case COMMODORE -> 7 * STAR;
            case REAR_ADMIRAL -> 9 * STAR;
            case VICE_ADMIRAL -> CROWN;
            case ADMIRAL -> 3 * CROWN;
            case FLEET_ADMIRAL -> 5 * CROWN;
            default -> 0;
        };
    }

    /** Da chiamare quando cambia il suo grado. Come ogni taglia, non scende mai: chi viene degradato vale quanto prima. */
    public static void rate(ServerPlayer player) {
        long worth = Membership.rankOf(player).map(CrossGuild::worth).orElse(0L);
        Wanted before = WantedList.of(player.server).find(player.getUUID(), Issuer.CROSS_GUILD);
        if (worth == 0 || before != null && before.amount() >= worth) return;
        Bounties.put(player.server, new Wanted(player.getGameProfile(), "", false, worth, before == null ? 0 : before.paid(), Issuer.CROSS_GUILD));
    }
}
