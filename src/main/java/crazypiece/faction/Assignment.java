package crazypiece.faction;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Optional;

/**
 * Un incarico: {@code data/<namespace>/assignment/<nome>.json}. Quelli in {@code assignment/trial/<rango>.json} sono le prove per salire.
 *
 * @param faction chi lo dà; vuoto per le prove
 * @param minRank da che gradino in su
 * @param unseen  un testimone lo fa fallire
 */
public record Assignment(Optional<Faction> faction, Optional<Rank> minRank, int minLevel, Goal goal, boolean unseen, long merit, long belly) {
    static final Codec<Assignment> CODEC = RecordCodecBuilder.create(assignment -> assignment.group(
            Faction.CODEC.optionalFieldOf("faction").forGetter(Assignment::faction),
            Rank.CODEC.optionalFieldOf("min_rank").forGetter(Assignment::minRank),
            Codec.intRange(0, 500).optionalFieldOf("min_level", 0).forGetter(Assignment::minLevel),
            Goal.CODEC.fieldOf("goal").forGetter(Assignment::goal),
            Codec.BOOL.optionalFieldOf("unseen", false).forGetter(Assignment::unseen),
            Codec.LONG.validate(Assignment::notNegative).optionalFieldOf("merit", 0L).forGetter(Assignment::merit),
            Codec.LONG.validate(Assignment::notNegative).optionalFieldOf("belly", 0L).forGetter(Assignment::belly)).apply(assignment, Assignment::new));

    private static DataResult<Long> notNegative(long amount) {
        return amount >= 0 ? DataResult.success(amount) : DataResult.error(() -> "Negative reward: " + amount);
    }

    boolean suits(Faction own, Optional<Rank> rank, int level) {
        return faction.isPresent() && own == faction.get() && level >= minLevel
                && (minRank.isEmpty() || rank.orElseThrow().ordinal() >= minRank.get().ordinal());
    }
}
