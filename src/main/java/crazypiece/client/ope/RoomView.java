package crazypiece.client.ope;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import crazypiece.fruit.ope.Room;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * La sfera della Room: orlo luminoso, parete di un blu più scuro del cielo, così si vede anche da dentro, un velo chiaro che
 * scende lungo la parete e una fascia di luce dove tocca il terreno. Resta accesa a lungo, quindi è una mesh sola, senza
 * particelle, e il terreno si rilegge una volta al secondo.
 */
public final class RoomView {
    private static final int RINGS = 40;
    private static final int SIDES = 56;
    private static final int WALL = 0x1583C4, EDGE = 0x9FF1FF;
    /** Quanto copre la parete guardata dritta, guardata di taglio, e il velo che la percorre. */
    private static final float WALL_ALPHA = 0.2f, EDGE_ALPHA = 0.6f, VEIL_ALPHA = 0.22f;
    private static final int TICKS_A_VEIL = 70;
    private static final int OPENS_IN = 8;
    private static final int TICKS_BETWEEN_LOOKS = 20;
    private static final float LINE = 0.12f;
    /** Quanto sale la fascia di luce dal terreno. */
    private static final float GLOW = 2.2f;

    /** Una stanza vista: da quando, e dove tocca il terreno. */
    private static final class Seen {
        final Room room;
        final int since;
        Vec3[] ground = {};
        int lookedAt = -TICKS_BETWEEN_LOOKS;

        Seen(Room room, int since) {
            this.room = room;
            this.since = since;
        }
    }

    private static final Map<AbstractClientPlayer, Seen> SEEN = new WeakHashMap<>();

    private RoomView() {}

    public static void register(IEventBus gameBus) {
        gameBus.addListener((RenderLevelStageEvent event) -> {
            if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES) draw(event);
        });
    }

    private static void draw(RenderLevelStageEvent event) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        Vec3 camera = event.getCamera().getPosition();
        for (AbstractClientPlayer owner : level.players()) {
            Room room = Room.of(owner);
            if (room == null) {
                SEEN.remove(owner);
                continue;
            }
            Seen seen = SEEN.get(owner);
            if (seen == null || !seen.room.equals(room)) SEEN.put(owner, seen = new Seen(room, owner.tickCount));
            float age = owner.tickCount - seen.since + event.getPartialTick().getGameTimeDeltaPartialTick(true);
            float open = Mth.clamp(age / OPENS_IN, 0, 1);
            float radius = room.radius() * (1 - (1 - open) * (1 - open));
            if (owner.tickCount - seen.lookedAt >= TICKS_BETWEEN_LOOKS || seen.lookedAt > owner.tickCount) {
                seen.ground = ground(level, room);
                seen.lookedAt = owner.tickCount;
            }
            draw(room.center().subtract(camera), radius, open == 1 ? seen.ground : new Vec3[0], camera, age / TICKS_A_VEIL % 1);
        }
    }

    private static void draw(Vec3 center, float radius, Vec3[] ground, Vec3 camera, float veil) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder mesh = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int ring = 0; ring < RINGS; ring++) {
            for (int side = 0; side < SIDES; side++) {
                corner(mesh, center, radius, ring, side, veil);
                corner(mesh, center, radius, ring + 1, side, veil);
                corner(mesh, center, radius, ring + 1, side + 1, veil);
                corner(mesh, center, radius, ring, side + 1, veil);
            }
        }
        for (int i = 0; i < ground.length; i++) {
            Vec3 from = ground[i], to = ground[(i + 1) % ground.length];
            if (from == null || to == null || Math.abs(from.y - to.y) > 2) continue;
            glow(mesh, from.subtract(camera), to.subtract(camera));
            line(mesh, from.subtract(camera), to.subtract(camera));
        }
        BufferUploader.drawWithShader(mesh.buildOrThrow());
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    /** @param veil a che punto è il velo, da 0, la cima, a 1, il fondo */
    private static void corner(BufferBuilder mesh, Vec3 center, float radius, int ring, int side, float veil) {
        float up = Mth.PI * ring / RINGS, around = Mth.TWO_PI * side / SIDES;
        float x = Mth.sin(up) * Mth.cos(around), y = Mth.cos(up), z = Mth.sin(up) * Mth.sin(around);
        double px = center.x + x * radius, py = center.y + y * radius, pz = center.z + z * radius;
        double away = Math.max(Math.sqrt(px * px + py * py + pz * pz), 0.01);
        float facing = (float) Math.abs((px * x + py * y + pz * z) / away);
        float edge = 1 - facing;
        edge *= edge * edge;
        float near = Math.max(1 - Math.abs((float) ring / RINGS - veil * 0.6f) * 12, 0);
        float light = Math.max(edge, near);
        int color = FastColor.ARGB32.lerp(light, WALL, EDGE);
        mesh.addVertex((float) px, (float) py, (float) pz).setColor(FastColor.ARGB32.color((int) (255 * Math.min(WALL_ALPHA + EDGE_ALPHA * edge + VEIL_ALPHA * near, 1)), color));
    }

    private static void glow(BufferBuilder mesh, Vec3 from, Vec3 to) {
        for (Vec3 low : new Vec3[]{from, to}) mesh.addVertex((float) low.x, (float) low.y, (float) low.z).setColor(FastColor.ARGB32.color(190, EDGE));
        for (Vec3 low : new Vec3[]{to, from}) mesh.addVertex((float) low.x, (float) low.y + GLOW, (float) low.z).setColor(FastColor.ARGB32.color(0, EDGE));
    }

    private static void line(BufferBuilder mesh, Vec3 from, Vec3 to) {
        Vec3 aside = to.subtract(from).cross(new Vec3(0, 1, 0)).normalize().scale(LINE);
        for (Vec3 spot : new Vec3[]{from.add(aside), to.add(aside), to.subtract(aside), from.subtract(aside)}) {
            mesh.addVertex((float) spot.x, (float) spot.y, (float) spot.z).setColor(0xEA, 0xFB, 0xFF, 220);
        }
    }

    /** In ogni direzione, il primo punto della sfera, scendendo dall'alto, che sta appena sopra un blocco. */
    private static Vec3[] ground(ClientLevel level, Room room) {
        var spots = new Vec3[96];
        var pos = new BlockPos.MutableBlockPos();
        int steps = Mth.ceil(room.radius() * 4);
        for (int i = 0; i < spots.length; i++) {
            float around = Mth.TWO_PI * i / spots.length;
            boolean open = false;
            for (int step = 0; step <= steps; step++) {
                float up = Mth.PI * step / steps;
                double x = room.center().x + Mth.sin(up) * Mth.cos(around) * room.radius();
                double y = room.center().y + Mth.cos(up) * room.radius();
                double z = room.center().z + Mth.sin(up) * Mth.sin(around) * room.radius();
                boolean solid = level.getBlockState(pos.set(x, y, z)).isSolidRender(level, pos);
                if (solid && open) {
                    spots[i] = new Vec3(x, pos.getY() + 1.03, z);
                    break;
                }
                open |= !solid;
            }
        }
        return spots;
    }
}
