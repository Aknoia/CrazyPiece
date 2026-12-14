package com.aknoia.crazypiece.integration.mmnm;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import xyz.pixelatedw.mineminenomi.api.abilities.Ability;
import xyz.pixelatedw.mineminenomi.api.abilities.AbilityCore;
import xyz.pixelatedw.mineminenomi.api.abilities.AbilityCoreUnlockWrapper;
import xyz.pixelatedw.mineminenomi.api.abilities.IAbility;
import xyz.pixelatedw.mineminenomi.api.events.ability.AbilityCanUseEvent;
import xyz.pixelatedw.mineminenomi.data.entity.ability.AbilityCapability;
import xyz.pixelatedw.mineminenomi.data.entity.ability.IAbilityData;
import xyz.pixelatedw.mineminenomi.data.entity.stats.EntityStatsCapability;
import xyz.pixelatedw.mineminenomi.init.ModAbilityComponents;
import xyz.pixelatedw.mineminenomi.init.ModNetwork;
import xyz.pixelatedw.mineminenomi.packets.server.ability.SEquipAbilityPacket;
import xyz.pixelatedw.mineminenomi.packets.server.ability.SRemoveAbilityPacket;

/**
 * Direct (compile-time) access to the Mine Mine no Mi ability API.
 * <p>
 * This class imports MMNM classes: call it ONLY after checking
 * {@code Mods.isLoaded(Mods.MINE_MINE_NO_MI)} (or {@link MineMineNoMiBridge#isLoaded()}).
 * <p>
 * MMNM only ticks, saves and syncs to the client the abilities that are equipped in its own
 * ability data (cooldown, charge and continuous state live on the equipped instance). So an
 * ability used from the CrazyPiece hotbar that the player has not equipped in MMNM's bar is
 * equipped by the server in one of the {@link #RESERVED_SLOTS} last MMNM slots, which MMNM's
 * own bars do not show with the default configuration.
 */
public final class MmnmAbilities {
    /** Abilities with less remaining cooldown than this (ticks) are considered usable. */
    private static final float COOLDOWN_TOLERANCE = 10.0f;

    /**
     * MMNM stores 80 equipped ability slots (10 bars of 8) but shows only the first
     * {@code "Ability Bars"} bars (server config, default 4). The last slots are used for the
     * abilities of the CrazyPiece hotbar. To be re-checked when MMNM is updated.
     */
    private static final int FIRST_RESERVED_SLOT = 70;
    private static final int RESERVED_SLOTS = 10;

    /** Passive of the fishman race: night vision while under water. */
    private static final String FISHMAN_PASSIVE = "mineminenomi:fishman_passive_bonuses";
    /** End of the id of the passives that give night vision (Neko fruit, and fruits of MMNM addons). */
    private static final String NIGHT_VISION_SUFFIX = "_night_vision";

    private MmnmAbilities() {}

    /** Ability id used by the CrazyPiece hotbar (the MMNM registry key). */
    public static String abilityId(AbilityCore<?> core) {
        return core.getRegistryKey().toString();
    }

    /**
     * Remaining cooldown, in ticks, of the ability with the given id; 0 if it is ready, not
     * equipped or unknown. Cheap enough for the HUD: no ability instance is created.
     */
    /** The player's cola and maximum cola as synced by Mine Mine no Mi, or null if the player is not a Cyborg. */
    @org.jetbrains.annotations.Nullable
    public static int[] getCola(Player player) {
        return EntityStatsCapability.get(player).filter(stats -> stats.isCyborg())
                .map(stats -> new int[] {stats.getCola(), stats.getMaxCola()}).orElse(null);
    }

    public static float getCooldownTicks(Player player, String id) {
        ResourceLocation key = ResourceLocation.tryParse(id);
        if (key == null) return 0.0f;
        AbilityCore<?> core = AbilityCore.get(key);
        if (core == null) return 0.0f;
        IAbilityData data = AbilityCapability.get(player).orElse(null);
        if (data == null) return 0.0f;

        IAbility ability = data.getEquippedAbility(core);
        if (ability == null) return 0.0f;
        // No cast to AbilityComponentKey: it would lose the generic type of the component
        return ability.getComponent(ModAbilityComponents.COOLDOWN.get())
                .map(comp -> comp.isOnCooldown() ? comp.getCooldown() : 0.0f)
                .orElse(0.0f);
    }

    /** Client-side pre-check: same cooldown test MMNM runs before sending its own packet. */
    public static boolean isOnCooldown(Player player, String id) {
        return getCooldownTicks(player, id) > COOLDOWN_TOLERANCE;
    }

    /** Whether the player has a passive made to see in the dark or under water. */
    public static boolean hasNightVisionPassive(Player player) {
        IAbilityData data = AbilityCapability.get(player).orElse(null);
        if (data == null) return false;
        for (IAbility passive : data.getPassiveAbilities()) {
            String id = abilityId(passive.getCore());
            if (id.equals(FISHMAN_PASSIVE) || id.endsWith(NIGHT_VISION_SUFFIX)) return true;
        }
        return false;
    }

    /**
     * Server-side: uses an unlocked ability the same way MMNM's {@code CUseAbilityPacket} does.
     * Abilities the player has not unlocked are ignored, so a modified client cannot use them.
     */
    public static void useAbility(ServerPlayer player, String id) {
        IAbilityData data = AbilityCapability.get(player).orElse(null);
        if (data == null) return;

        Ability ability = findOrEquipAbility(player, data, id);
        if (ability == null) return;

        // Same check as CUseAbilityPacket: other mods may veto the use
        if (MinecraftForge.EVENT_BUS.post(new AbilityCanUseEvent(player, ability))) return;

        ability.use(player);
    }

    /**
     * Returns the equipped instance of the player's unlocked ability with the given id,
     * equipping it in a reserved slot first if needed. {@code null} if the ability is not
     * unlocked or no reserved slot can be freed right now.
     */
    private static Ability findOrEquipAbility(ServerPlayer player, IAbilityData data, String id) {
        for (AbilityCoreUnlockWrapper<?> wrapper : data.getUnlockedAbilities(core -> abilityId(core).equals(id))) {
            AbilityCore<?> core = wrapper.getAbilityCore();
            IAbility inst = data.getEquippedAbility(core);
            if (inst == null) inst = equipInReservedSlot(player, data, core);
            if (inst instanceof Ability a) return a;
        }
        return null;
    }

    /** Equips a new instance of {@code core} in a reserved slot and syncs it like MMNM does. */
    private static IAbility equipInReservedSlot(ServerPlayer player, IAbilityData data, AbilityCore<?> core) {
        int slot = findReservedSlot(data);
        if (slot < 0) return null;

        IAbility previous = data.getEquippedAbility(slot);
        if (previous != null) {
            data.setEquippedAbility(slot, null);
            ModNetwork.sendToAllTrackingAndSelf(new SRemoveAbilityPacket(player.getId(), slot), player);
        }

        if (!data.setEquippedAbility(slot, core.createAbility())) return null;
        ModNetwork.sendToAllTrackingAndSelf(new SEquipAbilityPacket(player.getId(), slot, core), player);
        return data.getEquippedAbility(slot);
    }

    /**
     * First empty reserved slot, otherwise the first one whose ability can be replaced without
     * losing state; -1 if every reserved slot is busy.
     */
    private static int findReservedSlot(IAbilityData data) {
        int replaceable = -1;
        for (int slot = FIRST_RESERVED_SLOT; slot < FIRST_RESERVED_SLOT + RESERVED_SLOTS; slot++) {
            IAbility ability = data.getEquippedAbility(slot);
            if (ability == null) return slot;
            if (replaceable < 0 && isIdle(ability)) replaceable = slot;
        }
        return replaceable;
    }

    /**
     * Same conditions MMNM checks before letting the player replace an equipped ability:
     * replacing a busy one would reset its cooldown or leave its effect running.
     */
    private static boolean isIdle(IAbility ability) {
        if (ability instanceof Ability a
                && (a.isOnCooldown() || a.isContinuous() || a.isCharging() || a.isDisabled())) {
            return false;
        }
        boolean stacksUsed = ability.getComponent(ModAbilityComponents.STACK.get())
                .map(comp -> comp.getDefaultStacks() > 0 && comp.getStacks() != comp.getDefaultStacks())
                .orElse(false);
        return !stacksUsed;
    }
}
