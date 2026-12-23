package crazypiece.client.fx;

import com.lowdragmc.photon.client.fx.FX;
import com.lowdragmc.photon.client.fx.FXEffectExecutor;
import com.lowdragmc.photon.client.gameobject.IFXObject;
import crazypiece.fx.FxCue;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Effetto fermo nel mondo, che non si spegne se il terreno sotto cambia.
 *
 * <p>L'asse X dell'effetto punta al bersaglio. Tre nomi nell'albero degli oggetti hanno un significato:
 * {@value #TRAVEL} vola dall'origine al bersaglio in {@link FxCue#travelTicks} tick, {@value #IMPACT} sta sul bersaglio,
 * {@value #REACH} è lungo un blocco e si tende fino a lì.
 */
final class WorldFxExecutor extends FXEffectExecutor {
    static final String TRAVEL = "travel";
    static final String IMPACT = "impact";
    static final String REACH = "reach";

    private final @Nullable Entity owner;
    private final Vec3 origin;
    private final float distance;
    private final int travelTicks;
    private int age;

    WorldFxExecutor(FX fx, Level level, @Nullable Entity owner, Vec3 origin, Vec3 direction, int travelTicks) {
        super(fx, level);
        this.owner = owner;
        this.origin = origin;
        this.travelTicks = travelTicks;
        this.distance = (float) direction.length();
        Vec3 aim = direction.normalize();
        setRotation(new Quaternionf()
                .rotateY((float) Mth.atan2(-aim.z, aim.x))
                .rotateZ((float) Math.asin(Mth.clamp(aim.y, -1, 1))));
    }

    @Override
    public @Nullable Entity owner() {
        return owner;
    }

    @Override
    public void start() {
        runtime = fx.createRuntime();
        var root = runtime.getRoot();
        root.setWorldPosition(origin.x + offset.x, origin.y + offset.y, origin.z + offset.z);
        root.updateRotation(rotation);
        root.updateScale(scale);
        place(IMPACT, 1);
        place(TRAVEL, 0);
        for (var object : runtime.getObjects().values()) {
            if (REACH.equals(object.getName())) object.transform().localScale(new Vector3f(distance / scale.x, 1, 1));
        }
        runtime.emit(this, delay, startSection);
    }

    @Override
    public void updateFXObjectTick(IFXObject object) {
        if (runtime != null && object == runtime.getRoot()) {
            age++;
            place(TRAVEL, Math.min((float) age / travelTicks, 1));
        }
    }

    @Override
    public void updateFXObjectFrame(IFXObject object, float partialTicks) {
        if (runtime != null && object == runtime.getRoot()) {
            place(TRAVEL, Math.min((age + partialTicks) / travelTicks, 1));
        }
    }

    private void place(String name, float progress) {
        for (var object : runtime.getObjects().values()) {
            if (name.equals(object.getName())) {
                object.transform().localPosition(new Vector3f(distance * progress / scale.x, 0, 0));
            }
        }
    }
}
