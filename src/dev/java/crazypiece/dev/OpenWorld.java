package crazypiece.dev;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.GameType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Apre il mondo a un secondo gioco sullo stesso computer. I giochi di sviluppo non hanno un account, quindi non lo si chiede. */
final class OpenWorld {
    private OpenWorld() {}

    static void registerIfRequested(IEventBus gameBus) {
        Integer port = Integer.getInteger("crazypiece.lan");
        if (port == null) return;
        gameBus.addListener((ClientTickEvent.Post event) -> {
            var minecraft = Minecraft.getInstance();
            var server = minecraft.getSingleplayerServer();
            if (minecraft.player == null || server == null || server.isPublished()) return;
            Checks.LOGGER.info("world open on port {}: {}", port, server.publishServer(GameType.SURVIVAL, true, port));
            server.setUsesAuthentication(false);
        });
    }
}
