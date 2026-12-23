package crazypiece.client.body;

import net.minecraft.world.entity.Entity;
import crazypiece.fx.FxAnchor;
import crazypiece.fx.FxBurst;
import crazypiece.fx.FxCue;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;
import crazypiece.combat.PerBody;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;

/** Da quanto ogni corpo ha cominciato un gesto: lo dice lo stesso pacchetto che fa partire l'effetto. */
public final class Recent {
    /** @param target dove mirava, se mirava */
    public record Gesture(int since, @Nullable Vec3 target) {}

    private static final Map<Entity, Map<ResourceLocation, Gesture>> SEEN = PerBody.map();

    private Recent() {}

    public static void note(FxBurst burst) {
        var level = Minecraft.getInstance().level;
        int id = switch (burst.anchor()) {
            case FxAnchor.Body body -> body.entityId();
            case FxAnchor.Ground ground -> ground.entityId();
            case FxAnchor.Point point -> -1;
        };
        Entity body = level == null || id < 0 ? null : level.getEntity(id);
        if (body != null) SEEN.computeIfAbsent(body, who -> new HashMap<>()).put(burst.cue(), new Gesture(body.tickCount, burst.target().orElse(null)));
    }

    public static @Nullable Gesture of(Entity body, FxCue cue) {
        var gestures = SEEN.get(body);
        return gestures == null ? null : gestures.get(cue.id());
    }

    /** Tick passati dall'inizio, o meno di zero se quel gesto è finito da un pezzo o non c'è mai stato. */
    public static float age(Entity body, FxCue cue, float partialTick, int lasts) {
        Gesture gesture = of(body, cue);
        if (gesture == null) return -1;
        float age = body.tickCount - gesture.since + partialTick;
        return age < 0 || age > lasts ? -1 : age;
    }
}
