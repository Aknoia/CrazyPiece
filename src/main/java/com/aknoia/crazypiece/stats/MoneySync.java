package com.aknoia.crazypiece.stats;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.mmnm.MmnmMoney;
import com.aknoia.crazypiece.integration.tpp.TppMoney;
import com.aknoia.crazypiece.integration.voidcentury.VoidCenturyMoney;
import com.aknoia.crazypiece.network.ModNetwork;
import com.aknoia.crazypiece.network.packets.PacketSyncStats;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * One balance for all the currencies (Mine Mine no Mi's Belly, True Prime Piece's Beli, Void
 * Century's Belly), kept in {@link PlayerStats#getMoney()}. Server only.
 * <p>
 * Every {@link #INTERVAL_TICKS} each mod's balance is compared with the value we left in it: what a
 * mod added or took away since then is added to or taken from our total, then every mod gets the
 * new total. So money earned in one mod can be spent in another. The first time (no saved total)
 * the total is the sum of the balances of the mods.
 */
@Mod.EventBusSubscriber(modid = CrazyPiece.MODID)
public final class MoneySync {
    private static final int INTERVAL_TICKS = 10;
    /** Far below Long.MAX_VALUE, so that adding the changes of the mods cannot overflow. */
    public static final long MAX_MONEY = 1_000_000_000_000_000L;

    /** A currency of another mod: read and write its balance; write returns the value now stored. */
    private record Source(String id, Function<ServerPlayer, Long> read, BiFunction<ServerPlayer, Long, Long> write) {}

    private static List<Source> sources;

    private MoneySync() {}

    private static synchronized List<Source> sources() {
        if (sources == null) {
            List<Source> list = new ArrayList<>();
            if (Mods.isLoaded(Mods.MINE_MINE_NO_MI)) {
                list.add(new Source(Mods.MINE_MINE_NO_MI, p -> MmnmMoney.get(p), (p, v) -> MmnmMoney.set(p, v)));
            }
            if (Mods.isLoaded(Mods.TRUE_PRIME_PIECE)) {
                list.add(new Source(Mods.TRUE_PRIME_PIECE, p -> TppMoney.get(p), (p, v) -> TppMoney.set(p, v)));
            }
            if (Mods.isLoaded(Mods.VOID_CENTURY)) {
                list.add(new Source(Mods.VOID_CENTURY, p -> VoidCenturyMoney.get(p), (p, v) -> VoidCenturyMoney.set(p, v)));
            }
            sources = List.copyOf(list);
        }
        return sources;
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.tickCount % INTERVAL_TICKS != 0 || !player.isAlive()) return;
        PlayerStatsProvider.get(player).ifPresent(stats -> {
            if (sync(player, stats)) ModNetwork.sendToPlayer(new PacketSyncStats(stats), player);
        });
    }

    /** Server side: adds (or with a negative amount takes) money from the unified balance and every mod. */
    public static void add(ServerPlayer player, long amount) {
        PlayerStatsProvider.get(player).ifPresent(stats -> {
            sync(player, stats);
            stats.setMoney(clamp(stats.getMoney() + amount));
            sync(player, stats);
            ModNetwork.sendToPlayer(new PacketSyncStats(stats), player);
        });
    }

    /** Applies the changes of the mods to the total and writes it back into them. True if the total changed. */
    private static boolean sync(ServerPlayer player, PlayerStats stats) {
        List<Source> list = sources();
        long before = stats.getMoney();
        boolean ready = stats.isMoneyReady();
        long[] values = new long[list.size()];
        for (int i = 0; i < values.length; i++) {
            // A balance that cannot be read counts as unchanged
            values[i] = safeRead(list.get(i), player, ready ? stats.getMoneySeen(list.get(i).id()) : 0L);
        }

        if (!ready) {
            long sum = 0;
            for (long v : values) sum = clamp(sum + v);
            stats.setMoney(sum);
        } else {
            long total = stats.getMoney();
            for (int i = 0; i < values.length; i++) {
                total = clamp(total + values[i] - stats.getMoneySeen(list.get(i).id()));
            }
            stats.setMoney(total);
        }

        long total = stats.getMoney();
        for (int i = 0; i < values.length; i++) {
            Source source = list.get(i);
            // A mod with a lower cap keeps its capped value: it is written again only after a change
            boolean upToDate = values[i] == total
                    || (ready && total == before && values[i] == stats.getMoneySeen(source.id()));
            long stored = upToDate ? values[i] : safeWrite(source, player, total, values[i]);
            stats.setMoneySeen(source.id(), stored);
        }
        return total != before;
    }

    private static long safeRead(Source source, ServerPlayer player, long fallback) {
        try {
            return Math.max(0L, source.read().apply(player));
        } catch (Exception | LinkageError e) {
            return fallback;
        }
    }

    private static long safeWrite(Source source, ServerPlayer player, long value, long previous) {
        try {
            return source.write().apply(player, value);
        } catch (Exception | LinkageError e) {
            return previous;
        }
    }

    private static long clamp(long value) {
        return Math.max(0L, Math.min(MAX_MONEY, value));
    }
}
