package crazypiece.haki;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

import java.util.List;
import java.util.Set;

/** Le tre Ambizioni che Rayleigh spiega nel capitolo 597, nell'ordine in cui ci si risveglia. */
public enum HakiType implements StringRepresentable {
    /** Kenbunshoku: sente le presenze e anticipa i colpi. */
    OBSERVATION("observation", 10, 0.7),
    /** Busoshoku: riveste il corpo e tocca chi ha un corpo da Rogia. */
    ARMAMENT("armament", 15, 1),
    /** Haoshoku: l'Ambizione del Re conquistatore. Tenerla accesa vuol dire rivestirne i colpi. */
    CONQUEROR("conqueror", 35, 3);

    static final Codec<Set<HakiType>> SET_CODEC =
            StringRepresentable.fromEnum(HakiType::values).listOf().xmap(Set::copyOf, List::copyOf);
    private static final StreamCodec<ByteBuf, HakiType> STREAM_CODEC =
            ByteBufCodecs.idMapper(id -> values()[id], HakiType::ordinal);
    static final StreamCodec<ByteBuf, Set<HakiType>> SET_STREAM_CODEC =
            STREAM_CODEC.apply(ByteBufCodecs.list()).map(Set::copyOf, List::copyOf);

    private final String name;
    private final int minLevel;
    private final double upkeep;

    /**
     * @param minLevel il livello sotto il quale non ci si può risvegliare
     * @param upkeep   Spirito al secondo per tenerla accesa
     */
    HakiType(String name, int minLevel, double upkeep) {
        this.name = name;
        this.minLevel = minLevel;
        this.upkeep = upkeep;
    }

    public int minLevel() {
        return minLevel;
    }

    double upkeep() {
        return upkeep;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
