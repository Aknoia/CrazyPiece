package crazypiece.fx;

import net.minecraft.resources.ResourceLocation;

/**
 * Il nome di un effetto.
 *
 * @param range       distanza in blocchi da cui si vede
 * @param travelTicks tick che l'oggetto {@code travel} impiega dall'origine al bersaglio, a ogni distanza
 * @param upright     un effetto continuo che resta dritto invece di seguire lo sguardo
 */
public record FxCue(ResourceLocation id, int range, int travelTicks, boolean upright) {
    public FxCue(ResourceLocation id, int range, int travelTicks) {
        this(id, range, travelTicks, false);
    }
}
