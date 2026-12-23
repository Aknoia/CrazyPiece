package crazypiece.dev;

import crazypiece.faction.CrewView;
import crazypiece.faction.Membership;
import crazypiece.faction.PublicFace;
import crazypiece.money.Wallet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Nel secondo gioco di {@link LanChecks}: scrive nel log ciò che questo client sa degli altri, ogni volta che cambia, e si chiude quando viene mandato via. */
final class Watcher {
    private static String last = "";

    private Watcher() {}

    static void registerIfRequested(IEventBus gameBus) {
        if (System.getProperty("crazypiece.watch") == null) return;
        gameBus.addListener((ClientTickEvent.Post event) -> {
            var minecraft = Minecraft.getInstance();
            if (minecraft.screen instanceof DisconnectedScreen) {
                minecraft.stop();
                return;
            }
            if (minecraft.player == null || minecraft.level == null) return;
            var seen = new StringBuilder("SEEN screen=" + (minecraft.screen == null ? "none" : minecraft.screen.getClass().getSimpleName()) + " own_money=" + Wallet.of(minecraft.player));
            for (var other : minecraft.level.players()) {
                if (other == minecraft.player) continue;
                seen.append(" | ").append(other.getDisplayName().getString()).append(" rank=").append(PublicFace.of(other).rank()).append(" secret_rank=").append(Membership.of(other).rank())
                        .append(" money=").append(Wallet.of(other)).append(" crew=").append(CrewView.of(other).crew().isPresent());
            }
            if (!last.contentEquals(seen)) Checks.LOGGER.info(last = seen.toString());
        });
    }
}
