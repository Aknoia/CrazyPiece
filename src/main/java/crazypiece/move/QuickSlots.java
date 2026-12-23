package crazypiece.move;

import com.mojang.serialization.Codec;
import crazypiece.data.SavedData;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Le mosse pronte da lanciare, scelte dal giocatore. Finché non ne sceglie nessuna sono le prime che conosce.
 *
 * @param names sempre {@link #COUNT} nomi, vuoti dove non c'è nulla. Una mossa persa resta scritta: torna con il potere
 */
public record QuickSlots(List<String> names) {
    public static final int COUNT = 6;
    private static final String EMPTY = "";

    private static final Codec<QuickSlots> CODEC = Codec.STRING.listOf().xmap(QuickSlots::new, QuickSlots::names);
    private static final StreamCodec<ByteBuf, QuickSlots> STREAM_CODEC =
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list(COUNT)).map(QuickSlots::new, QuickSlots::names);

    private static final DeferredHolder<AttachmentType<?>, AttachmentType<QuickSlots>> TYPE =
            SavedData.register("quick_slots", () -> new QuickSlots(List.of()), CODEC, STREAM_CODEC);

    public QuickSlots {
        var exact = new ArrayList<>(names.subList(0, Math.min(names.size(), COUNT)));
        while (exact.size() < COUNT) exact.add(EMPTY);
        names = List.copyOf(exact);
    }

    static void load() {}

    /** Una voce per casella; vuota se non c'è nulla o se la mossa adesso non si conosce. */
    public static List<Optional<Move>> of(Player player) {
        List<Move> known = Moves.of(player);
        return currentOf(player, known).names.stream()
                .map(name -> known.stream().filter(move -> move.name().equals(name)).findFirst()).toList();
    }

    /** Mette la mossa nella casella, togliendola da un'altra se c'era già; un nome vuoto la svuota. */
    static void put(Player player, int slot, String name) {
        var changed = new ArrayList<>(currentOf(player, Moves.of(player)).names);
        if (!name.equals(EMPTY)) changed.replaceAll(other -> other.equals(name) ? EMPTY : other);
        changed.set(slot, name);
        player.setData(TYPE, new QuickSlots(changed));
    }

    private static QuickSlots currentOf(Player player, List<Move> known) {
        return player.getExistingData(TYPE).orElseGet(() -> new QuickSlots(known.stream().map(Move::name).toList()));
    }
}
