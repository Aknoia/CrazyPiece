package crazypiece.level;

import com.mojang.serialization.Codec;
import crazypiece.data.SavedData;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.HashMap;
import java.util.Map;

/**
 * I TP che il giocatore ha messo in ogni statistica. Ogni livello ne dà alcuni, da distribuire a mano. Si salvano solo quelli
 * spesi: quelli liberi si calcolano dal livello, quindi non si possono guadagnare due volte.
 */
public record StatPoints(Map<Stat, Integer> spent) {
    private static final StatPoints NONE = new StatPoints(Map.of());
    private static final Codec<StatPoints> CODEC =
            Codec.unboundedMap(Codec.STRING, Codec.INT).xmap(StatPoints::load, StatPoints::save);
    private static final StreamCodec<ByteBuf, StatPoints> STREAM_CODEC =
            ByteBufCodecs.<ByteBuf, Stat, Integer, Map<Stat, Integer>>map(
                    HashMap::new, Stat.STREAM_CODEC, ByteBufCodecs.VAR_INT).map(StatPoints::new, StatPoints::spent);
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<StatPoints>> TYPE =
            SavedData.register("stat_points", () -> NONE, CODEC, STREAM_CODEC);

    public StatPoints {
        spent = Map.copyOf(spent);
    }

    static void load() {}

    /** Una statistica che non esiste più, come il Vigore, si salta: i suoi TP tornano liberi e le altre restano. */
    private static StatPoints load(Map<String, Integer> saved) {
        var spent = new HashMap<Stat, Integer>();
        for (Stat stat : Stat.values()) {
            Integer points = saved.get(stat.getSerializedName());
            if (points != null) spent.put(stat, points);
        }
        return new StatPoints(spent);
    }

    private Map<String, Integer> save() {
        var saved = new HashMap<String, Integer>();
        spent.forEach((stat, points) -> saved.put(stat.getSerializedName(), points));
        return saved;
    }

    public static StatPoints of(Player player) {
        return player.getExistingData(TYPE).orElse(NONE);
    }

    public int in(Stat stat) {
        return spent.getOrDefault(stat, 0);
    }

    /** TP ancora da distribuire. */
    public static int free(Player player) {
        return granted(player) - of(player).total();
    }

    /** Quanti TP si possono ancora mettere in una statistica. */
    public static int room(Player player, Stat stat) {
        return Math.max(Math.min(free(player), max() - of(player).in(stat)), 0);
    }

    /** Il massimo per ogni statistica. */
    public static int max() {
        return LevelConfig.maxStatPoints();
    }

    /** Mette fino a {@code count} TP, quanti ce ne stanno. Non si tolgono più. */
    static void spend(ServerPlayer player, Stat stat, int count) {
        int added = Math.min(count, room(player, stat));
        if (added <= 0) return;
        var changed = new HashMap<>(of(player).spent);
        changed.merge(stat, added, Integer::sum);
        player.setData(TYPE, new StatPoints(changed));
        Stat.apply(player);
    }

    static void reset(ServerPlayer player) {
        player.setData(TYPE, NONE);
        Stat.apply(player);
    }

    /** Chi ha speso più di quanto il suo livello o le regole permettono riprende tutti i TP e li ridistribuisce. */
    static StatPoints valid(ServerPlayer player) {
        StatPoints points = of(player);
        if (points.total() <= granted(player) && points.spent.values().stream().allMatch(value -> value <= max())) return points;
        player.setData(TYPE, NONE);
        return NONE;
    }

    private int total() {
        return spent.values().stream().mapToInt(Integer::intValue).sum();
    }

    private static int granted(Player player) {
        return (Experience.of(player).level() - 1) * LevelConfig.tpPerLevel();
    }
}
