package crazypiece.bounty;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import crazypiece.data.WorldData;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/** Tutti i ricercati del mondo. Si legge anche per chi è uscito. */
record WantedList(Map<Key, Wanted> all, Map<UUID, Day> days, List<Claim> claims, long nextClaim) {
    /** Lo stesso marine può essere ricercato dalla Cross Guild e, se diserta, anche dal Governo. */
    record Key(UUID who, Issuer issuer) {
        private static Key of(Wanted wanted) {
            return new Key(wanted.profile().getId(), wanted.issuer());
        }
    }

    /**
     * Che cosa un giocatore ha già fatto in un giorno di gioco e non vale due volte.
     *
     * @param beaten i giocatori sconfitti  @param mobs quanti marine del gioco  @param dragon vero se ha colpito un Drago Celeste
     */
    record Day(long day, Set<UUID> beaten, int mobs, boolean dragon) {
        private static final Codec<Day> CODEC = RecordCodecBuilder.create(day -> day.group(
                Codec.LONG.fieldOf("day").forGetter(Day::day),
                UUIDUtil.CODEC_SET.fieldOf("beaten").forGetter(Day::beaten),
                Codec.INT.fieldOf("mobs").forGetter(Day::mobs),
                Codec.BOOL.fieldOf("dragon").forGetter(Day::dragon)).apply(day, Day::new));

        Day withBeaten(UUID loser) {
            var more = new HashSet<>(beaten);
            more.add(loser);
            return new Day(day, Set.copyOf(more), mobs, dragon);
        }

        Day withMob() {
            return new Day(day, beaten, mobs + 1, dragon);
        }

        Day withDragon() {
            return new Day(day, beaten, mobs, true);
        }
    }

    private static final Codec<WantedList> CODEC = RecordCodecBuilder.create(list -> list.group(
            Wanted.CODEC.listOf().xmap(WantedList::keyed, map -> List.copyOf(map.values())).fieldOf("wanted").forGetter(WantedList::all),
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, Day.CODEC).optionalFieldOf("days", Map.of()).forGetter(WantedList::days),
            Claim.CODEC.listOf().optionalFieldOf("claims", List.of()).forGetter(WantedList::claims),
            Codec.LONG.optionalFieldOf("next_claim", 1L).forGetter(WantedList::nextClaim)).apply(list, WantedList::new));
    private static final WorldData<WantedList> DATA = WorldData.define("wanted", () -> new WantedList(Map.of(), Map.of(), List.of(), 1), CODEC);

    private static Map<Key, Wanted> keyed(Collection<Wanted> wanted) {
        return wanted.stream().collect(Collectors.toMap(Key::of, Function.identity()));
    }

    static WantedList of(MinecraftServer server) {
        return DATA.get(server);
    }

    @Nullable Wanted find(UUID who, Issuer issuer) {
        return all.get(new Key(who, issuer));
    }

    static void put(MinecraftServer server, Wanted wanted) {
        WantedList list = of(server);
        var changed = new HashMap<>(list.all);
        changed.put(Key.of(wanted), wanted);
        DATA.set(server, new WantedList(changed, list.days, list.claims, list.nextClaim));
    }

    static void remove(MinecraftServer server, UUID who, Issuer issuer) {
        WantedList list = of(server);
        var changed = new HashMap<>(list.all);
        changed.remove(new Key(who, issuer));
        DATA.set(server, new WantedList(changed, list.days, list.claims, list.nextClaim));
    }

    static void addClaim(MinecraftServer server, UUID hunter, long amount, long bounty, Issuer issuer) {
        WantedList list = of(server);
        var changed = new ArrayList<>(list.claims);
        changed.add(new Claim(list.nextClaim, hunter, amount, bounty, issuer));
        DATA.set(server, new WantedList(list.all, list.days, List.copyOf(changed), list.nextClaim + 1));
    }

    static void forget(MinecraftServer server, Predicate<Claim> settled) {
        WantedList list = of(server);
        var kept = list.claims.stream().filter(settled.negate()).toList();
        if (kept.size() < list.claims.size()) DATA.set(server, new WantedList(list.all, list.days, kept, list.nextClaim));
    }

    /** Quello di oggi, vuoto se l'ultimo è di un altro giorno. */
    Day day(UUID who, long today) {
        Day last = days.get(who);
        return last != null && last.day == today ? last : new Day(today, Set.of(), 0, false);
    }

    static void putDay(MinecraftServer server, UUID who, Day day) {
        WantedList list = of(server);
        var changed = new HashMap<>(list.days);
        // I giorni passati non servono più a nessuno.
        changed.values().removeIf(old -> old.day != day.day);
        changed.put(who, day);
        DATA.set(server, new WantedList(list.all, changed, list.claims, list.nextClaim));
    }
}
