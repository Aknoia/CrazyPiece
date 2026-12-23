package crazypiece.money;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import crazypiece.data.SavedData;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Il saldo di un giocatore. Nessun altro codice lo scrive. Le taglie già riscosse stanno qui accanto, così soldi e numero finiscono
 * nello stesso file e una taglia non si paga due volte.
 *
 * @param collected i numeri delle taglie già pagate a questo giocatore. Il client non li riceve
 */
public record Wallet(long belly, Set<Long> collected) {
    private static final Wallet EMPTY = new Wallet(0, Set.of());
    private static final Codec<Wallet> CODEC = RecordCodecBuilder.create(wallet -> wallet.group(
            Codec.LONG.xmap(saved -> Math.max(saved, 0), kept -> kept).fieldOf("belly").forGetter(Wallet::belly),
            Codec.LONG_STREAM.xmap(numbers -> numbers.boxed().collect(Collectors.toSet()), set -> set.stream().mapToLong(Long::longValue))
                    .fieldOf("collected").forGetter(Wallet::collected)).apply(wallet, Wallet::new));
    private static final StreamCodec<ByteBuf, Wallet> STREAM_CODEC =
            ByteBufCodecs.VAR_LONG.map(belly -> new Wallet(belly, Set.of()), Wallet::belly);
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Wallet>> TYPE =
            SavedData.register("wallet", () -> EMPTY, CODEC, STREAM_CODEC);

    public Wallet {
        if (belly < 0) throw new IllegalArgumentException("A wallet cannot hold " + belly);
        collected = Set.copyOf(collected);
    }

    static void load() {}

    private static Wallet in(Player player) {
        return player.getExistingData(TYPE).orElse(EMPTY);
    }

    public static long of(Player player) {
        return in(player).belly;
    }

    /** @return falso se non basta: in quel caso non tocca nulla */
    public static boolean pay(ServerPlayer player, long price) {
        checkAmount(price);
        Wallet wallet = in(player);
        if (wallet.belly < price) return false;
        player.setData(TYPE, new Wallet(wallet.belly - price, wallet.collected));
        return true;
    }

    /** Si ferma a {@code Long.MAX_VALUE}. */
    public static void earn(ServerPlayer player, long amount) {
        Wallet wallet = in(player);
        player.setData(TYPE, new Wallet(wallet.after(amount), wallet.collected));
    }

    /** Paga una taglia. @return falso se quel numero è già stato pagato: in quel caso non tocca nulla */
    public static boolean collect(ServerPlayer player, long claim, long amount) {
        Wallet wallet = in(player);
        if (wallet.collected.contains(claim)) return false;
        var numbers = new HashSet<>(wallet.collected);
        numbers.add(claim);
        player.setData(TYPE, new Wallet(wallet.after(amount), numbers));
        return true;
    }

    public static boolean hasCollected(Player player, long claim) {
        return in(player).collected.contains(claim);
    }

    /** Vero se ha riscosso almeno una taglia. */
    public static boolean hasCollected(Player player) {
        return !in(player).collected.isEmpty();
    }

    static void set(ServerPlayer player, long belly) {
        player.setData(TYPE, new Wallet(belly, in(player).collected));
    }

    private long after(long amount) {
        checkAmount(amount);
        return amount > Long.MAX_VALUE - belly ? Long.MAX_VALUE : belly + amount;
    }

    private static void checkAmount(long amount) {
        if (amount < 0) throw new IllegalArgumentException("Not an amount of money: " + amount);
    }
}
