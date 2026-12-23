package crazypiece.client;

import crazypiece.CrazyPiece;
import crazypiece.client.gui.Brush;
import crazypiece.client.gui.Ink;
import crazypiece.fx.FxHold;
import crazypiece.fx.FxHolds;
import crazypiece.fx.FxPhase;
import crazypiece.fx.FxSlot;
import crazypiece.move.Move;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * Sotto il mirino, la carica della mossa che si tiene premuta: si riempie, e al massimo diventa oro. Di una mossa continua
 * mostra invece quanto può ancora durare. Quando comincia e quando è piena lo dice il server, con l'effetto acceso sul corpo.
 */
public final class ChargeHud {
    private static final int WIDTH = 72;
    /** Sotto il mirino resta il posto per l'indicatore d'attacco di Minecraft. */
    private static final int BELOW_CENTER = 22;
    private static final int FLASH_TICKS = 5;

    /** @param fraction carica, da 0 a 1; per una mossa continua già partita, il tempo che resta */
    public record Charge(Move move, float fraction, boolean full) {}

    private static @Nullable Move held;
    private static FxPhase phase = FxPhase.WINDUP;
    /** Tick del giocatore a cui è cominciata la fase. */
    private static int since;

    private ChargeHud() {}

    static void register(IEventBus modBus) {
        modBus.addListener((RegisterGuiLayersEvent event) -> event.registerAboveAll(CrazyPiece.id("charge"), ChargeHud::draw));
    }

    /** La mossa che il proprio giocatore tiene premuta adesso, se ne tiene una. */
    public static Optional<Charge> now(float partialTick) {
        LocalPlayer player = Minecraft.getInstance().player;
        FxHold hold = player == null ? null : player.getExistingData(FxHolds.TYPE).map(holds -> holds.active().get(FxSlot.MOVE)).orElse(null);
        Move move = hold == null ? null : ClientMoves.all().stream().filter(known -> known.isHeldWith(hold.cue())).findFirst().orElse(null);
        if (move == null) {
            held = null;
            return Optional.empty();
        }
        if (held != move || phase != hold.phase() || player.tickCount < since) {
            held = move;
            phase = hold.phase();
            since = player.tickCount;
        }
        float age = player.tickCount - since + partialTick;
        if (phase == FxPhase.WINDUP) return Optional.of(new Charge(move, Mth.clamp(age / move.windup(), 0, 0.99f), false));
        if (move instanceof Move.Sustained sustained) return Optional.of(new Charge(move, Mth.clamp(1 - age / sustained.maxTicks(), 0, 1), false));
        return Optional.of(new Charge(move, 1, true));
    }

    private static void draw(GuiGraphics graphics, DeltaTracker delta) {
        var minecraft = Minecraft.getInstance();
        if (minecraft.options.hideGui) return;
        float partial = delta.getGameTimeDeltaPartialTick(false);
        now(partial).ifPresent(charge -> Brush.paint(graphics, ClientMoves.color(charge.move()), brush -> {
            int x = (graphics.guiWidth() - WIDTH) / 2, y = graphics.guiHeight() / 2 + BELOW_CENTER;
            brush.fill(x - 1, y - 1, WIDTH + 2, 7, Ink.fade(Ink.BASE, 0.7f));
            brush.bar(x, y, WIDTH, charge.fraction(), charge.full() ? Ink.GOLD : brush.accent());
            if (!charge.full()) return;
            float faded = (minecraft.player.tickCount - since + partial) / FLASH_TICKS;
            if (faded < 1) brush.fill(x - 1, y - 1, WIDTH + 2, 7, Ink.fade(Ink.TEXT, 0.9f * (1 - faded)));
            brush.center(Component.translatable("hud.crazypiece.charge.full"), x, y + 9, WIDTH, Ink.GOLD);
        }));
    }
}