package crazypiece.data;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;

/** Il giorno di gioco, che non torna mai indietro: dormire e {@code /time set} spostano il sole, non questo. */
public final class GameDay {
    public static final long TICKS = 24000;

    private GameDay() {}

    public static long of(MinecraftServer server) {
        return of(server.overworld());
    }

    /** Vale anche sul client: il tempo di gioco è lo stesso in ogni mondo. */
    public static long of(Level level) {
        return level.getGameTime() / TICKS;
    }
}
