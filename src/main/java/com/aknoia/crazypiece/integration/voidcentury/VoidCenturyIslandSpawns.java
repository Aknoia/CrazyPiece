package com.aknoia.crazypiece.integration.voidcentury;

import java.lang.reflect.Method;
import java.util.function.BiPredicate;

import org.slf4j.Logger;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.voidcentury.VoidCenturyIslands.Island;
import com.mojang.logging.LogUtils;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The island spawns of Void Century in our island dimensions. Every 10 seconds Void Century spawns the people of
 * Dressrosa, Whole Cake Island and Elbaph around each player inside the island's area, but only in the overworld at
 * the island's map position. Here the same private methods of its spawn class are called (by reflection, with the
 * obfuscated names of each known build) with the area of the island in our dimension, in the same order and with the
 * same arguments as Void Century's own tick. With an unknown build nothing spawns and a warning is logged once.
 */
@Mod.EventBusSubscriber(modid = CrazyPiece.MODID)
public final class VoidCenturyIslandSpawns {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String PACKAGE = "net.mcreator.voidcentury.o.";
    /** Void Century's own interval. */
    private static final int INTERVAL_TICKS = 200;

    /** Names of one build: spawn class, then the methods (see {@link Calls}). */
    private record Names(String owner, String dressrosa, String area, String villager, String spawner,
                         String elbaphGiants, String elbaphPeople) {}

    private static final Names[] BUILDS = {
            new Names("hzk", "tzpx", "exr", "exr", "exr", "bxi", "pxvu"),     // 6.5-fix
            new Names("xenq", "eocf", "xkdi", "xkdi", "xkdi", "awd", "ric"),  // 6.52
    };

    /**
     * dressrosa(level, player, area): townspeople, toys and Donquixote groups; area(level, area): random groups
     * around the island; villager(): the island villager type; spawner(level, player, area, type, max, perRound,
     * filter); elbaphGiants / elbaphPeople(level, player, area).
     */
    private record Calls(Method dressrosa, Method area, Method villager, Method spawner, Method elbaphGiants,
                         Method elbaphPeople) {}

    private static Calls calls;
    private static boolean failed;
    private static int ticks;

    private VoidCenturyIslandSpawns() {}

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ++ticks % INTERVAL_TICKS != 0) return;
        if (failed || !VoidCenturyIslands.available()) return;
        MinecraftServer server = event.getServer();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.isSpectator()) continue;
            ServerLevel level = player.serverLevel();
            Island island = Island.byDimension(level.dimension());
            if (island == null || !level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) continue;
            AABB area = VoidCenturyIslands.area(island, level);
            if (!area.contains(player.position())) continue;
            Calls c = calls();
            if (c == null) return;
            try {
                switch (island) {
                    case DRESSROSA -> {
                        c.dressrosa.invoke(null, level, player, area);
                        c.area.invoke(null, level, area);
                    }
                    case WHOLE_CAKE -> {
                        c.spawner.invoke(null, level, player, area, c.villager.invoke(null), 100, 10, null);
                        c.area.invoke(null, level, area);
                    }
                    case ELBAPH -> {
                        c.elbaphGiants.invoke(null, level, player, area);
                        c.elbaphPeople.invoke(null, level, player, area);
                    }
                }
            } catch (ReflectiveOperationException | RuntimeException e) {
                failed = true;
                LOGGER.warn("Void Century island spawns turned off: spawning on {} failed", island, e);
            }
        }
    }

    private static Calls calls() {
        if (calls != null || failed) return calls;
        for (Names n : BUILDS) {
            try {
                Class<?> owner = Class.forName(PACKAGE + n.owner(), false, VoidCenturyIslandSpawns.class.getClassLoader());
                Calls c = new Calls(
                        method(owner, n.dressrosa(), ServerLevel.class, ServerPlayer.class, AABB.class),
                        method(owner, n.area(), ServerLevel.class, AABB.class),
                        method(owner, n.villager()),
                        method(owner, n.spawner(), ServerLevel.class, ServerPlayer.class, AABB.class, EntityType.class,
                                int.class, int.class, BiPredicate.class),
                        method(owner, n.elbaphGiants(), ServerLevel.class, ServerPlayer.class, AABB.class),
                        method(owner, n.elbaphPeople(), ServerLevel.class, ServerPlayer.class, AABB.class));
                if (c.villager().getReturnType() != EntityType.class) continue;
                calls = c;
                return c;
            } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
                // another build: try the next names
            }
        }
        failed = true;
        LOGGER.warn("Void Century island spawns turned off: unknown Void Century build");
        return null;
    }

    private static Method method(Class<?> owner, String name, Class<?>... params) throws NoSuchMethodException {
        Method m = owner.getDeclaredMethod(name, params);
        m.setAccessible(true);
        return m;
    }

    static boolean loaded() {
        return Mods.isLoaded(Mods.VOID_CENTURY);
    }
}
