package com.aknoia.crazypiece.arena;

import com.aknoia.crazypiece.CrazyPiece;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityMobGriefingEvent;
import net.minecraftforge.event.entity.living.LivingDestroyBlockEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Keeps the arena intact and its occupants inside: no block breaking/placing, explosions or mob
 * griefing in the arena dimension, and anything that leaves {@link ArenaLayout#PLAYER_BOUNDS}
 * is teleported back. Also (re)places the arena structure when the server starts.
 */
@Mod.EventBusSubscriber(modid = CrazyPiece.MODID)
public class ArenaProtection {
    /** Creative operators (permission level 2) may edit the arena. */
    private static final boolean ALLOW_CREATIVE_EDIT = true;
    private static final int EDIT_PERMISSION_LEVEL = 2;
    /** The bounds check runs every this many ticks. */
    private static final int BOUNDS_CHECK_INTERVAL = 5;

    private static boolean isArena(LevelAccessor level) {
        return level instanceof Level l && l.dimension() == ArenaLayout.DIMENSION;
    }

    private static boolean canBypass(Player p) {
        return ALLOW_CREATIVE_EDIT && p != null && p.isCreative() && p.hasPermissions(EDIT_PERMISSION_LEVEL);
    }

    // ---------- No breaking or placing ----------

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent e) {
        if (isArena(e.getLevel()) && !canBypass(e.getPlayer())) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent e) {
        ServerLevel arena = e.getServer().getLevel(ArenaLayout.DIMENSION);
        if (arena != null) {
            ArenaBuilder.place(arena);
            ArenaRepair.takeSnapshot(arena);
        }
    }

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent e) {
        if (!isArena(e.getLevel())) return;
        if (e.getEntity() instanceof Player p && canBypass(p)) return;
        e.setCanceled(true);
    }

    @SubscribeEvent
    public static void onToolUse(BlockEvent.BlockToolModificationEvent e) {
        if (isArena(e.getLevel()) && !canBypass(e.getPlayer())) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void onFluid(BlockEvent.FluidPlaceBlockEvent e) {
        if (isArena(e.getLevel())) e.setCanceled(true);
    }

    /** Explosions do not destroy blocks. */
    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Detonate e) {
        if (isArena(e.getLevel())) e.getAffectedBlocks().clear();
    }

    /** No mob griefing. */
    @SubscribeEvent
    public static void onMobGriefing(EntityMobGriefingEvent e) {
        if (e.getEntity() != null && isArena(e.getEntity().level()))
            e.setResult(Event.Result.DENY);
    }

    @SubscribeEvent
    public static void onLivingDestroy(LivingDestroyBlockEvent e) {
        if (isArena(e.getEntity().level())) e.setCanceled(true);
    }

    // ---------- Teleport back into the arena ----------

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.getServer().getTickCount() % BOUNDS_CHECK_INTERVAL != 0) return;
        ServerLevel arena = e.getServer().getLevel(ArenaLayout.DIMENSION);
        if (arena == null) return;

        Vec3 entry = ArenaLayout.PLAYER_ENTRY;
        for (ServerPlayer p : arena.players()) {
            if (p.isSpectator() || canBypass(p)) continue;
            if (!ArenaLayout.PLAYER_BOUNDS.contains(p.position())) {
                p.teleportTo(arena, entry.x, entry.y, entry.z, 0, 0);
                p.fallDistance = 0;
                p.setDeltaMovement(Vec3.ZERO);
                p.hurtMarked = true;
                p.displayClientMessage(Component.translatable("message.crazypiece.arena.cannot_leave"), true);
            }
        }

        Vec3 mobReturn = ArenaLayout.MOB_RETURN;
        for (Entity ent : arena.getAllEntities()) {
            if (ent instanceof Player) continue;
            if (!(ent instanceof LivingEntity)) continue; // Ignore technical entities
            if (ArenaLayout.PLAYER_BOUNDS.contains(ent.position())) continue;

            ent.teleportTo(mobReturn.x, mobReturn.y, mobReturn.z);
            ent.setDeltaMovement(Vec3.ZERO);
            ent.fallDistance = 0;
            ent.hurtMarked = true;
        }
    }
}
