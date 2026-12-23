package crazypiece.client;

import crazypiece.client.gui.Ink;
import crazypiece.fruit.DevilFruit;
import crazypiece.move.Cooldowns;
import crazypiece.move.Move;
import crazypiece.move.Moves;
import crazypiece.move.QuickSlots;
import crazypiece.move.SetQuickSlot;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/** Le mosse del proprio giocatore viste dal client. Di suo tiene solo la casella scelta: il resto lo decide il server. */
public final class ClientMoves {
    private static int chosenSlot;

    private ClientMoves() {}

    /** Tutte le mosse che il giocatore conosce. */
    public static List<Move> all() {
        var player = Minecraft.getInstance().player;
        return player == null ? List.of() : Moves.of(player);
    }

    public static List<Optional<Move>> slots() {
        var player = Minecraft.getInstance().player;
        return player == null ? List.of() : QuickSlots.of(player);
    }

    /** La casella scelta o, se adesso è vuota, la prima piena: chi perde una mossa può ancora usare le altre. */
    public static int chosenSlot() {
        var slots = slots();
        if (slots.isEmpty() || slots.get(chosenSlot).isPresent()) return chosenSlot;
        return IntStream.range(0, slots.size()).filter(slot -> slots.get(slot).isPresent()).findFirst().orElse(chosenSlot);
    }

    public static void chooseSlot(int slot) {
        chosenSlot = slot;
    }

    /** La mossa nella casella scelta: è quella che parte con il tasto. */
    public static Optional<Move> chosen() {
        var slots = slots();
        return slots.isEmpty() ? Optional.empty() : slots.get(chosenSlot());
    }

    /** @param move vuoto per svuotare la casella */
    public static void putInSlot(int slot, Optional<Move> move) {
        PacketDistributor.sendToServer(new SetQuickSlot(slot, move.map(Move::name).orElse("")));
    }

    /** Tick che mancano per riusare la mossa; 0 se è pronta. */
    public static int cooldown(Move move) {
        return Cooldowns.left(Minecraft.getInstance().player, move);
    }

    /** Il colore di chi la dà: il frutto o l'Haki. */
    public static int color(Move move) {
        DevilFruit fruit = DevilFruit.of(Minecraft.getInstance().player);
        return fruit != null && fruit.moves().contains(move) ? fruit.color() : Ink.HAKI;
    }

    public static Component name(Move move) {
        return Component.translatable("move.crazypiece." + move.name());
    }
}
