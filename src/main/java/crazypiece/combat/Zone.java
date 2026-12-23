package crazypiece.combat;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import crazypiece.CrazyPiece;
import crazypiece.fx.Fx;
import crazypiece.fx.FxAnchor;
import crazypiece.fx.FxCue;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Un'area che resta sul campo e cambia chi ci sta dentro: gas, veleno, fango, tormenta. Dura secondi e non si salva con il mondo.
 * Che cosa fa lo decide chi la crea; qui c'è solo ciò che è uguale per tutte.
 */
public abstract class Zone {
    /** Un effetto disegnato per una zona ha questo raggio, e la potenza lo adatta. */
    public static final double DRAWN_RADIUS = 4;
    /** Ogni soffio dura poco più di questo: così la zona si muove, si spegne e la vede anche chi arriva dopo. */
    public static final int PUFF_TICKS = 20;
    private static final TagKey<Block> FROZEN = TagKey.create(Registries.BLOCK, CrazyPiece.id("frozen"));
    private static final int MOST_PER_OWNER = 6;
    private static final List<Zone> OPEN = new ArrayList<>();

    protected final LivingEntity owner;
    protected final ServerLevel level;
    protected Vec3 center;
    protected double radius;
    private final int ticks;
    private final FxCue puff;
    private boolean closed;

    protected Zone(LivingEntity owner, Vec3 center, double radius, int ticks, FxCue puff) {
        this.owner = owner;
        this.level = Hits.level(owner);
        this.center = center;
        this.radius = radius;
        this.ticks = ticks;
        this.puff = puff;
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener((ServerStoppedEvent event) -> OPEN.clear());
    }

    /** Oltre il massimo sparisce la più vecchia di chi la apre. */
    public final void open() {
        List<Zone> mine = OPEN.stream().filter(zone -> zone.owner == owner).toList();
        if (mine.size() >= MOST_PER_OWNER) mine.getFirst().close();
        OPEN.add(this);
        Ongoing.start(this::tick);
    }

    /** Le zone aperte di un certo tipo che toccano quello spazio. */
    public static <T extends Zone> List<T> touching(Class<T> kind, ServerLevel level, AABB area) {
        return OPEN.stream().filter(zone -> !zone.closed && zone.level == level && zone.area().intersects(area))
                .filter(kind::isInstance).map(kind::cast).toList();
    }

    private boolean tick(int age) {
        if (age >= ticks) close();
        if (closed) return true;
        pass(age);
        if (closed) return true;
        if (age % PUFF_TICKS == 0) Fx.burst(level, puff, new FxAnchor.Point(center, 0, 0), null, (float) (radius / DRAWN_RADIUS));
        for (LivingEntity body : level.getEntitiesOfClass(LivingEntity.class, area(), body -> body.isAlive() && !body.isSpectator())) {
            if (contains(body)) touch(body, age);
        }
        return false;
    }

    public final void close() {
        closed = true;
        OPEN.remove(this);
    }

    public final AABB area() {
        return AABB.ofSize(center, 0, 0, 0).inflate(radius);
    }

    /** Le zone liquide si fermano quando il ghiaccio di Kuzan ne copre il centro. */
    protected final boolean isFrozenOver() {
        BlockPos at = BlockPos.containing(center);
        return level.getBlockState(at).is(FROZEN) || level.getBlockState(at.below()).is(FROZEN);
    }

    protected boolean contains(LivingEntity body) {
        return body.getBoundingBox().distanceToSqr(center) <= radius * radius;
    }

    /** Ciò che la zona fa da sé a ogni tick: spostarsi, accendersi, chiudersi. */
    protected void pass(int age) {}

    /** A ogni tick, per chi è dentro. Compreso chi l'ha aperta. */
    protected abstract void touch(LivingEntity body, int age);
}
