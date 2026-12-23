package crazypiece.client;

import com.mojang.blaze3d.platform.InputConstants;
import crazypiece.CrazyPiece;
import crazypiece.client.screen.PlayerScreen;
import crazypiece.move.Move;
import crazypiece.move.MoveKey;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * I tasti della mod: uno con la rotella sceglie la casella rapida, uno lancia la sua mossa, uno apre la schermata del
 * giocatore. Al server arrivano solo i comandi.
 */
final class MoveKeys {
    private static final String CATEGORY = "key.categories.crazypiece";
    private static final KeyMapping USE = new KeyMapping("key.crazypiece.use_move", InputConstants.KEY_R, CATEGORY);
    private static final KeyMapping CHOOSE = new KeyMapping("key.crazypiece.choose_move", InputConstants.KEY_V, CATEGORY);
    private static final KeyMapping OPEN = new KeyMapping("key.crazypiece.open_screen", InputConstants.KEY_K, CATEGORY);

    private static boolean useDown;

    private MoveKeys() {}

    static void register(IEventBus modBus) {
        modBus.addListener((RegisterKeyMappingsEvent event) -> {
            event.register(USE);
            event.register(CHOOSE);
            event.register(OPEN);
        });
        modBus.addListener((RegisterGuiLayersEvent event) -> event.registerAboveAll(CrazyPiece.id("moves"), (graphics, delta) -> {
            if (!Minecraft.getInstance().options.hideGui) MoveHud.draw(graphics, CHOOSE.isDown());
        }));
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> tick());
        NeoForge.EVENT_BUS.addListener(MoveKeys::scroll);
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> useDown = false);
    }

    private static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return;
        while (OPEN.consumeClick()) {
            if (minecraft.screen == null) minecraft.setScreen(new PlayerScreen(OPEN));
        }
        if (USE.isDown() == useDown) return;
        useDown = !useDown;
        PacketDistributor.sendToServer(new MoveKey(useDown ? ClientMoves.chosen().map(Move::name) : Optional.empty()));
    }

    /** Gira fra le caselle piene. */
    private static void scroll(InputEvent.MouseScrollingEvent event) {
        List<Integer> filled = filledSlots();
        if (!CHOOSE.isDown() || filled.isEmpty() || event.getScrollDeltaY() == 0) return;
        int step = (int) -Math.signum(event.getScrollDeltaY());
        int at = filled.indexOf(ClientMoves.chosenSlot());
        ClientMoves.chooseSlot(filled.get(Math.floorMod(at + step, filled.size())));
        event.setCanceled(true);
    }

    private static List<Integer> filledSlots() {
        var slots = ClientMoves.slots();
        return IntStream.range(0, slots.size()).filter(slot -> slots.get(slot).isPresent()).boxed().toList();
    }
}
