package crazypiece.combat;

import com.google.common.collect.MapMaker;
import net.minecraft.world.entity.Entity;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

/**
 * Un appunto per ogni corpo, che sparisce con lui. Non usa {@code equals}: per Minecraft due entità con lo stesso numero sono
 * uguali, quindi in una mappa qualunque il giocatore del client si confonde con quello del server, e chi rinasce con chi è morto.
 */
public final class PerBody {
    private PerBody() {}

    public static <K extends Entity, V> Map<K, V> map() {
        return new MapMaker().weakKeys().makeMap();
    }

    public static <K extends Entity> Set<K> set() {
        return Collections.newSetFromMap(map());
    }
}
