package com.aknoia.crazypiece.arena;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.item.ArenaKeyItem;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Summons a {@link BossSummon} where the player stood when they chose it, after
 * {@link #DELAY_SECONDS} so they can get ready. One summon at a time for each player.
 */
@Mod.EventBusSubscriber(modid = CrazyPiece.MODID)
public final class BossSummoner {
    public static final int DELAY_SECONDS = 10;
    private static final int TICKS_PER_SECOND = 20;
    /** Distance from the chosen point at which the enemies appear around it. */
    private static final double SPAWN_RADIUS = 2.0;

    private record Pending(BossSummon summon, ResourceKey<Level> dimension, Vec3 pos, int ticksLeft) {}

    private static final Map<UUID, Pending> PENDING = new HashMap<>();

    private BossSummoner() {}

    /** The player chose {@code index} in the arena key screen. */
    public static void request(ServerPlayer player, int index) {
        BossSummon[] all = BossSummon.values();
        if (index < 0 || index >= all.length) return;
        if (!(player.getMainHandItem().getItem() instanceof ArenaKeyItem)
                && !(player.getOffhandItem().getItem() instanceof ArenaKeyItem)) return;
        if (player.level().dimension() == ArenaLayout.DIMENSION) return;
        BossSummon summon = all[index];
        if (!summon.isAvailable()) return;
        if (PENDING.containsKey(player.getUUID())) {
            player.displayClientMessage(Component.translatable("message.crazypiece.summon.pending"), true);
            return;
        }
        PENDING.put(player.getUUID(), new Pending(summon, player.level().dimension(), player.position(),
                DELAY_SECONDS * TICKS_PER_SECOND));
        player.sendSystemMessage(Component.translatable("message.crazypiece.summon.starting",
                Component.translatable(summon.translationKey()), DELAY_SECONDS).withStyle(ChatFormatting.GOLD));
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || PENDING.isEmpty()) return;
        Iterator<Map.Entry<UUID, Pending>> it = PENDING.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Pending> entry = it.next();
            Pending pending = entry.getValue();
            ServerPlayer player = event.getServer().getPlayerList().getPlayer(entry.getKey());
            ServerLevel level = event.getServer().getLevel(pending.dimension());
            if (player == null || level == null) {
                it.remove();
                continue;
            }
            int left = pending.ticksLeft() - 1;
            if (left <= 0) {
                it.remove();
                spawn(level, pending);
                player.displayClientMessage(Component.translatable("message.crazypiece.summon.arrived",
                        Component.translatable(pending.summon().translationKey())).withStyle(ChatFormatting.RED), true);
                continue;
            }
            if (left % TICKS_PER_SECOND == 0) {
                player.displayClientMessage(Component.translatable("message.crazypiece.summon.countdown",
                        left / TICKS_PER_SECOND).withStyle(ChatFormatting.YELLOW), true);
            }
            entry.setValue(new Pending(pending.summon(), pending.dimension(), pending.pos(), left));
        }
    }

    /** The enemies in a ring around the chosen point, as if spawned by an event (their mods' spawn setup runs). */
    private static void spawn(ServerLevel level, Pending pending) {
        int total = pending.summon().enemies().stream().mapToInt(BossSummon.Enemy::count).sum();
        int index = 0;
        for (BossSummon.Enemy enemy : pending.summon().enemies()) {
            EntityType<?> type = enemy.type().orElse(null);
            for (int i = 0; i < enemy.count(); i++, index++) {
                if (type == null) continue;
                double angle = 2 * Math.PI * index / Math.max(1, total);
                double radius = total == 1 ? 0.0 : SPAWN_RADIUS;
                Vec3 pos = pending.pos().add(Math.cos(angle) * radius, 0.0, Math.sin(angle) * radius);
                Entity entity = type.spawn(level, BlockPos.containing(pos), MobSpawnType.EVENT);
                if (entity == null) continue;
                entity.moveTo(pos.x, pos.y, pos.z, entity.getYRot(), entity.getXRot());
                if (entity instanceof Mob mob) mob.setPersistenceRequired();
            }
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        PENDING.clear();
    }
}