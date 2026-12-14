package com.aknoia.crazypiece.integration.mmnm;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;

import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.minepiece.MinePieceAbilities;
import com.aknoia.crazypiece.integration.minepiece.MinePieceHakiProgress;
import com.aknoia.crazypiece.integration.voidcentury.VoidCenturyHaki;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import xyz.pixelatedw.mineminenomi.abilities.haki.BusoshokuHakiEmissionAbility;
import xyz.pixelatedw.mineminenomi.abilities.haki.BusoshokuHakiFullBodyHardeningAbility;
import xyz.pixelatedw.mineminenomi.abilities.haki.BusoshokuHakiHardeningAbility;
import xyz.pixelatedw.mineminenomi.abilities.haki.BusoshokuHakiImbuingAbility;
import xyz.pixelatedw.mineminenomi.abilities.haki.BusoshokuHakiInternalDestructionAbility;
import xyz.pixelatedw.mineminenomi.abilities.haki.HaoshokuHakiAbility;
import xyz.pixelatedw.mineminenomi.abilities.haki.HaoshokuHakiInfusionAbility;
import xyz.pixelatedw.mineminenomi.abilities.haki.KenbunshokuHakiAuraAbility;
import xyz.pixelatedw.mineminenomi.abilities.haki.KenbunshokuHakiFutureSightAbility;
import xyz.pixelatedw.mineminenomi.api.abilities.AbilityCore;
import xyz.pixelatedw.mineminenomi.api.events.ability.UnlockAbilityEvent;
import xyz.pixelatedw.mineminenomi.api.events.stats.HakiExpEvent;
import xyz.pixelatedw.mineminenomi.config.ServerConfig;
import xyz.pixelatedw.mineminenomi.data.entity.ability.AbilityCapability;
import xyz.pixelatedw.mineminenomi.data.entity.haki.HakiCapability;
import xyz.pixelatedw.mineminenomi.data.entity.haki.IHakiData;
import xyz.pixelatedw.mineminenomi.handlers.ability.ProgressionHandler;
import xyz.pixelatedw.mineminenomi.init.ModNetwork;
import xyz.pixelatedw.mineminenomi.packets.server.SSyncHakiDataPacket;

/**
 * Makes the Haki of MinePiece (with Void Century and HakMinePiece) the only one the player trains:
 * Mine Mine no Mi's Haki abilities unlock from it, its haki exp follows the MinePiece levels, and while
 * the CrazyPiece battle mode is on the Haki the player owns counts as active for MMNM's techniques.
 * Mobs keep MMNM's own Haki.
 * <p>
 * Imports MMNM and MinePiece classes: registered on the Forge bus by {@code CrazyPiece}, and used by the
 * MMNM mixins, only when {@link #isEnabled()}.
 */
public final class MmnmHakiLink {
    private static final int SYNC_INTERVAL_TICKS = 20;

    private static final int HARDENING_LEVEL = 1;
    /** Level of Void Century's own full-body hardening. */
    private static final int FULL_BODY_LEVEL = 5;
    private static final int AURA_LEVEL = 1;

    /** Haki last applied to each player, to look for new unlocks only when it changes. */
    private static final Map<UUID, Integer> LAST_STATE = new HashMap<>();

    private MmnmHakiLink() {}

    public static boolean isEnabled() {
        return Mods.isLoaded(Mods.MINE_MINE_NO_MI) && Mods.isLoaded(Mods.MINE_PIECE);
    }

    /** Created on first use, when MMNM's abilities are registered. */
    private static final class Requirements {
        private static final Map<AbilityCore<?>, Predicate<ServerPlayer>> BY_ABILITY = create();

        private static Map<AbilityCore<?>, Predicate<ServerPlayer>> create() {
            Map<AbilityCore<?>, Predicate<ServerPlayer>> map = new HashMap<>();
            Predicate<ServerPlayer> hardening = p -> MinePieceHakiProgress.armamentLevel(p) >= HARDENING_LEVEL;
            map.put(BusoshokuHakiHardeningAbility.INSTANCE.get(), hardening);
            map.put(BusoshokuHakiImbuingAbility.INSTANCE.get(), hardening);
            map.put(BusoshokuHakiFullBodyHardeningAbility.INSTANCE.get(),
                    p -> MinePieceHakiProgress.armamentLevel(p) >= FULL_BODY_LEVEL);
            map.put(BusoshokuHakiEmissionAbility.INSTANCE.get(), MmnmHakiLink::hasAdvancedArmament);
            map.put(BusoshokuHakiInternalDestructionAbility.INSTANCE.get(), MmnmHakiLink::hasAdvancedArmament);
            map.put(KenbunshokuHakiAuraAbility.INSTANCE.get(),
                    p -> MinePieceHakiProgress.observationLevel(p) >= AURA_LEVEL);
            map.put(KenbunshokuHakiFutureSightAbility.INSTANCE.get(), MmnmHakiLink::hasFutureSight);
            map.put(HaoshokuHakiAbility.INSTANCE.get(), MinePieceHakiProgress::hasHaoshoku);
            map.put(HaoshokuHakiInfusionAbility.INSTANCE.get(), MmnmHakiLink::hasInfusion);
            return map;
        }
    }

    // The advanced Haki come from Void Century; without it the highest level takes their place

    private static boolean hasAdvancedArmament(ServerPlayer player) {
        return Mods.isLoaded(Mods.VOID_CENTURY) ? VoidCenturyHaki.hasRyuo(player)
                : MinePieceHakiProgress.armamentLevel(player) >= MinePieceHakiProgress.MAX_LEVEL;
    }

    private static boolean hasFutureSight(ServerPlayer player) {
        return Mods.isLoaded(Mods.VOID_CENTURY) ? VoidCenturyHaki.hasFutureSight(player)
                : MinePieceHakiProgress.observationLevel(player) >= MinePieceHakiProgress.MAX_LEVEL;
    }

    private static boolean hasInfusion(ServerPlayer player) {
        return Mods.isLoaded(Mods.VOID_CENTURY) ? VoidCenturyHaki.hasInfusion(player)
                : MinePieceHakiProgress.hasHaoshoku(player)
                        && MinePieceHakiProgress.armamentLevel(player) >= MinePieceHakiProgress.MAX_LEVEL;
    }

    /**
     * Our answer to "can this entity unlock this ability"; null if it is up to MMNM. The client does
     * not know the advancements: there it answers with what the server has already unlocked.
     */
    public static Boolean canUnlock(LivingEntity entity, AbilityCore<?> core) {
        if (!(entity instanceof Player)) return null;
        Predicate<ServerPlayer> requirement = Requirements.BY_ABILITY.get(core);
        if (requirement == null) return null;
        if (!(entity instanceof ServerPlayer player)) return AbilityCapability.hasUnlockedAbility(entity, core);
        if (requirement.test(player)) return true;
        // MMNM checks its unlocks while a player is being respawned, maybe before MinePiece has given the
        // levels back: what was unlocked stays until the first sync
        return player.tickCount < SYNC_INTERVAL_TICKS && AbilityCapability.hasUnlockedAbility(player, core);
    }

    /** Whether the player's own Haki stands in for an active MMNM Haki ability. Server only. */
    public static boolean isActive(LivingEntity entity, AbilityCore<?> core) {
        return entity instanceof ServerPlayer player
                && MinePieceAbilities.isHotbarBattleMode(player)
                && Boolean.TRUE.equals(canUnlock(player, core));
    }

    /** Covers also the abilities MMNM would give through its ability tree. */
    @SubscribeEvent
    public static void onUnlockCheck(UnlockAbilityEvent event) {
        Boolean unlocked = canUnlock(event.getEntity(), event.getAbilityCore());
        if (unlocked != null) event.setResult(unlocked ? Event.Result.ALLOW : Event.Result.DENY);
    }

    /** Players no longer gain or lose MMNM haki exp: {@link #sync} sets it from the MinePiece levels. */
    @SubscribeEvent
    public static void onHakiExpChange(HakiExpEvent.Pre event) {
        if (event.getEntity() instanceof ServerPlayer) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.tickCount >= SYNC_INTERVAL_TICKS && player.tickCount % SYNC_INTERVAL_TICKS == 0) sync(player);
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        LAST_STATE.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        LAST_STATE.remove(event.getEntity().getUUID());
    }

    private static void sync(ServerPlayer player) {
        IHakiData data = HakiCapability.get(player).orElse(null);
        if (data == null) return;

        int armament = MinePieceHakiProgress.armamentLevel(player);
        int observation = MinePieceHakiProgress.observationLevel(player);
        float armamentExp = toExp(armament);
        float observationExp = toExp(observation);
        boolean expChanged = data.getBusoshokuHakiExp() != armamentExp || data.getKenbunshokuHakiExp() != observationExp;
        if (expChanged) {
            data.setBusoshokuHakiExp(armamentExp);
            data.setKenbunshokuHakiExp(observationExp);
            ModNetwork.sendTo(new SSyncHakiDataPacket(player), player);
        }

        int state = state(player, armament, observation);
        Integer previous = LAST_STATE.put(player.getUUID(), state);
        if (expChanged || previous == null || previous != state) ProgressionHandler.checkForHakiUnlocks(player);
    }

    private static float toExp(int level) {
        int capped = Math.max(0, Math.min(level, MinePieceHakiProgress.MAX_LEVEL));
        return ServerConfig.getHakiExpLimit() * capped / (float) MinePieceHakiProgress.MAX_LEVEL;
    }

    /** Everything the unlocks depend on, packed in one number. */
    private static int state(ServerPlayer player, int armament, int observation) {
        int state = armament * 100 + observation;
        state = state * 2 + (MinePieceHakiProgress.hasHaoshoku(player) ? 1 : 0);
        state = state * 2 + (hasAdvancedArmament(player) ? 1 : 0);
        state = state * 2 + (hasFutureSight(player) ? 1 : 0);
        return state * 2 + (hasInfusion(player) ? 1 : 0);
    }
}
