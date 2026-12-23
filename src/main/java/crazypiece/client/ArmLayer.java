package crazypiece.client;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;

/**
 * Uno strato che sta sulle braccia. Durante una mossa la prima persona mostra solo le braccia del corpo intero, e Player
 * Animation Library vi disegna solo oggetti e corazza: questi strati li aggiunge la mod.
 */
public interface ArmLayer {
    /** Appena prima che il corpo venga disegnato, con la posa già decisa: qui si può nascondere un arto. */
    default void beforeBody(AbstractClientPlayer player, PlayerModel<AbstractClientPlayer> model) {}
}