package com.aknoia.crazypiece.integration.minepiece;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.network.ModNetwork;
import com.aknoia.crazypiece.network.packets.PacketSyncTechniques;
import com.aknoia.crazypiece.network.packets.PacketTechniqueKey;

import net.mcreator.minepiece.init.MinepieceModMobEffects;
import net.mcreator.minepiece.network.MinepieceModVariables;
import net.mcreator.minepiece.procedures.KeyChangeTechniqueOnKeyPressedProcedure;
import net.mcreator.minepiece.procedures.KeyStartTechniqueOnKeyPressedProcedure;
import net.mcreator.minepiece.procedures.KeyStartTechniqueOnKeyReleasedProcedure;
import net.mcreator.minepiece.procedures.LogicCantJustGuardProcedure;
import net.mcreator.minepiece.procedures.LogicGuardJustProcedure;
import net.mcreator.minepiece.procedures.LogicGuardProcedure;
import net.mcreator.minepiece.procedures.LogicStartProcedure;
import net.mcreator.minepiece.procedures.OverlayHaveTechniqueProcedure;
import net.mcreator.minepiece.procedures.StartGuardProcedure;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Lists and uses MinePiece techniques. Imports MinePiece classes: call it only after
 * {@code Mods.isLoaded(Mods.MINE_PIECE)}.
 * <p>
 * MinePiece has no list of techniques: its "change technique" procedure moves the selection to the
 * next number the player can use, looking at character, fruit, weapon and advancements. The same
 * procedure is used here, both to build the list and to check a technique before using it.
 */
public final class MinePieceAbilities {
    private static final String ID_PREFIX = MinePieceAbilityProvider.SOURCE + ":";
    private static final String STYLE_KEY = "style_";
    private static final TagKey<Item> DEVIL_FRUITS =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath(Mods.MINE_PIECE, "devil_fruit"));

    /** Name MinePiece gives to the selection when there is no technique. */
    private static final String NO_TECHNIQUE = "-----";
    /** Highest technique number; after it MinePiece starts again from 0. */
    private static final int MAX_NUMBER = 30;
    /** The basic attacks have the numbers from 0 to this one, in every set. */
    private static final int LAST_BASIC_ATTACK = 2;

    /** With these characters MinePiece offers only the techniques of the fruit. */
    private static final int NO_CHARACTER = 0;
    private static final int FRUIT_FIGHTER = 6;

    private static final int TICKS_PER_SECOND = 20;

    /** Building the list makes MinePiece send several packets: requests closer than this are ignored. */
    private static final int MIN_LIST_INTERVAL_TICKS = 10;
    private static final Map<UUID, Long> LAST_LIST = new HashMap<>();

    /**
     * Highest technique cost of each MinePiece bounty grade and the grade's bounty in millions. Without a
     * grade the limit is 200, so a held back technique always needs at least the first grade.
     */
    private static final int[][] BOUNTY_GRADES = {
            {250, 30}, {300, 100}, {400, 300}, {500, 400}, {600, 500}, {1000, 1500}};
    /** The last grade allows any cost. */
    private static final int MAX_GRADE_MILLIONS = 3000;
    /** True only on the server thread, while {@link #listTechniques} lists the techniques of every cost. */
    private static boolean listingAllCosts;

    /** MinePiece's persistent data key: whether the technique key is held. */
    private static final String KEY_PRESSED = "PRESS_Z";

    /** Shortest time the battle mode stays on after using a technique from the hotbar. */
    private static final int BATTLE_MODE_TICKS = 40;
    /** Players whose battle mode was turned on by the hotbar, and the game time until which it stays on. */
    private static final Map<UUID, Long> BATTLE_MODE_UNTIL = new HashMap<>();

    /** Players whose CrazyPiece battle mode is on, as told by their client. */
    private static final Set<UUID> HOTBAR_BATTLE_MODE = new HashSet<>();
    /** Players whose MinePiece battle mode is on because the CrazyPiece one is ({@link #followHotbarBattleMode}). */
    private static final Set<UUID> FOLLOWING_HOTBAR = new HashSet<>();
    /** MinePiece starts or renews the guard of a sneaking player every this many ticks. */
    private static final int GUARD_INTERVAL_TICKS = 2;

    /** The techniques of the character or those of the fruit; {@code key} is the first part of the id path. */
    private record TechniqueSet(String key, boolean fruit) {}

    /** MinePiece's energy, spent by its techniques. */
    public record Energy(long current, long max) {}

    /**
     * State of MinePiece's guard: {@code PERFECT} in the first moments, when it also counterattacks;
     * {@code COOLDOWN} when a new guard would not be a perfect one.
     */
    public enum Guard { NONE, NORMAL, PERFECT, COOLDOWN }
    /** MinePiece's current selection, to put it back after trying other numbers. */
    private record Selection(double number, double cost, double baseCost, boolean physical, boolean passive,
                             boolean noChange, String name, String overlayCost, String overlayEnergy,
                             boolean fruitTechniques) {

        static Selection of(MinepieceModVariables.PlayerVariables vars) {
            return new Selection(vars.PlayerSelectNumber, vars.PlayerSelectCost, vars.PlayerSelectCostOrgin,
                    vars.PhysicalAttack, vars.PassiveTechnique, vars.noChangeTechnique, vars.PlayerSelectName,
                    vars.OverlayCost, vars.OverlayEnergy, vars.UseDevilAbilities);
        }

        void restore(ServerPlayer player, MinepieceModVariables.PlayerVariables vars) {
            vars.PlayerSelectNumber = number;
            vars.PlayerSelectCost = cost;
            vars.PlayerSelectCostOrgin = baseCost;
            vars.PhysicalAttack = physical;
            vars.PassiveTechnique = passive;
            vars.noChangeTechnique = noChange;
            vars.PlayerSelectName = name;
            vars.OverlayCost = overlayCost;
            vars.OverlayEnergy = overlayEnergy;
            vars.UseDevilAbilities = fruitTechniques;
            vars.syncPlayerVariables(player);
        }
    }

    private MinePieceAbilities() {}

    // ==========================================
    // LIST (server)
    // ==========================================

    /** Sends the player the techniques usable now. */
    public static void sendTechniques(ServerPlayer player) {
        long now = player.level().getGameTime();
        Long last = LAST_LIST.get(player.getUUID());
        if (last != null && now >= last && now - last < MIN_LIST_INTERVAL_TICKS) return;
        LAST_LIST.put(player.getUUID(), now);

        ModNetwork.sendToPlayer(new PacketSyncTechniques(listTechniques(player)), player);
    }

    /**
     * The usable techniques, then in their place those that MinePiece holds back only because of the
     * bounty, marked with the bounty they need.
     */
    private static List<MinePieceTechnique> listTechniques(ServerPlayer player) {
        MinepieceModVariables.PlayerVariables vars = variables(player);
        if (vars == null || !OverlayHaveTechniqueProcedure.execute(player)) return new ArrayList<>();

        Selection previous = Selection.of(vars);
        try {
            Map<String, MinePieceTechnique> usable = new LinkedHashMap<>();
            for (MinePieceTechnique technique : listPass(player, vars)) usable.put(technique.id(), technique);

            List<MinePieceTechnique> all;
            listingAllCosts = true;
            try {
                all = listPass(player, vars);
            } finally {
                listingAllCosts = false;
            }

            List<MinePieceTechnique> out = new ArrayList<>();
            for (MinePieceTechnique technique : all) {
                MinePieceTechnique found = usable.remove(technique.id());
                out.add(found != null ? found : technique);
            }
            out.addAll(usable.values());   // none expected: the second pass only removes a limit
            return out;
        } finally {
            previous.restore(player, vars);
        }
    }

    /**
     * One walk through the numbers of every technique set, as MinePiece's "change technique" key does.
     * While {@link #listingAllCosts} is on, every technique found is marked with the bounty its cost needs.
     */
    private static List<MinePieceTechnique> listPass(ServerPlayer player, MinepieceModVariables.PlayerVariables vars) {
        List<MinePieceTechnique> out = new ArrayList<>();
        boolean first = true;
        for (TechniqueSet set : techniqueSets(vars)) {
            // The basic attacks are the same in both sets: listed once
            int next = first ? 0 : LAST_BASIC_ATTACK + 1;
            first = false;
            while (next <= MAX_NUMBER && select(player, vars, set, next)) {
                int found = (int) vars.PlayerSelectNumber;
                if (found < next) break;   // started again from the first one
                // MinePiece compares the limit with the base cost, not with the one shown to the player
                int required = listingAllCosts ? requiredBountyMillions((int) Math.round(vars.PlayerSelectCostOrgin)) : 0;
                out.add(new MinePieceTechnique(makeId(set, found), vars.PlayerSelectName,
                        (int) Math.round(vars.PlayerSelectCost), vars.PhysicalAttack, required));
                next = found + 1;
            }
        }
        return out;
    }

    /** Whether the techniques held back by the bounty are being listed: see {@code ChangeTechniqueTestProcedureMixin}. */
    public static boolean isListingAllCosts() {
        return listingAllCosts;
    }

    /**
     * Bounty, in millions, of the lowest MinePiece grade that allows a technique of this cost: the
     * {@code minepiece:grade_*_m} advancements, as their descriptions state.
     */
    private static int requiredBountyMillions(int cost) {
        for (int[] grade : BOUNTY_GRADES) {
            if (cost <= grade[0]) return grade[1];
        }
        return MAX_GRADE_MILLIONS;
    }

    private static List<TechniqueSet> techniqueSets(MinepieceModVariables.PlayerVariables vars) {
        List<TechniqueSet> sets = new ArrayList<>();
        int character = (int) vars.PlayerSkill1;
        if (character != NO_CHARACTER && character != FRUIT_FIGHTER) {
            sets.add(new TechniqueSet(STYLE_KEY + character, false));
        }
        if (vars.PlayerDevilFruit.is(DEVIL_FRUITS)) {
            ResourceLocation fruit = ForgeRegistries.ITEMS.getKey(vars.PlayerDevilFruit.getItem());
            if (fruit != null) sets.add(new TechniqueSet(fruit.getPath(), true));
        }
        return sets;
    }

    /**
     * Selects the first usable technique of the set from {@code number} on.
     *
     * @return false if there is none
     */
    private static boolean select(ServerPlayer player, MinepieceModVariables.PlayerVariables vars,
                                  TechniqueSet set, int number) {
        vars.UseDevilAbilities = set.fruit();
        vars.PlayerSelectNumber = number;
        vars.PlayerSelectName = NO_TECHNIQUE;
        vars.noChangeTechnique = true;   // start from this number instead of the next one

        // While sneaking MinePiece goes through the numbers backwards
        boolean sneaking = player.isShiftKeyDown();
        if (sneaking) player.setShiftKeyDown(false);
        try {
            KeyChangeTechniqueOnKeyPressedProcedure.execute(player.level(), player);
        } finally {
            if (sneaking) player.setShiftKeyDown(true);
        }
        return !NO_TECHNIQUE.equals(vars.PlayerSelectName);
    }

    private static String makeId(TechniqueSet set, int number) {
        return ID_PREFIX + set.key() + "/" + number;
    }

    // ==========================================
    // USE (server)
    // ==========================================

    /**
     * Selects the technique with the given full id and starts it, like MinePiece's own key.
     * Energy, cooldown and effects are handled by MinePiece. The technique stays selected in
     * MinePiece too, as if the player had chosen it there.
     */
    public static void useAbility(ServerPlayer player, String id) {
        MinepieceModVariables.PlayerVariables vars = variables(player);
        if (vars == null || !player.isAlive()) return;

        int separator = id.lastIndexOf('/');
        if (!id.startsWith(ID_PREFIX) || separator < ID_PREFIX.length()) return;
        String key = id.substring(ID_PREFIX.length(), separator);
        int number;
        try {
            number = Integer.parseInt(id.substring(separator + 1));
        } catch (NumberFormatException e) {
            return;
        }
        if (number < 0 || number > MAX_NUMBER) return;

        TechniqueSet set = techniqueSets(vars).stream().filter(s -> s.key().equals(key)).findFirst().orElse(null);
        if (set == null) {
            message(player, Component.translatable("message.crazypiece.ability.not_available"));
            return;
        }

        lendBattleMode(player, vars);
        Selection previous = Selection.of(vars);
        if (!select(player, vars, set, number) || (int) vars.PlayerSelectNumber != number) {
            previous.restore(player, vars);
            message(player, Component.translatable("message.crazypiece.ability.not_available"));
            return;
        }
        if (!LogicStartProcedure.execute(player)) {
            int cooldown = cooldownTicks(player, vars.PhysicalAttack, number);
            previous.restore(player, vars);
            int seconds = (int) Math.ceil(cooldown / (double) TICKS_PER_SECOND);
            message(player, cooldown > 0
                    ? Component.translatable("message.crazypiece.ability.on_cooldown", seconds)
                    : Component.translatable("minepiece.message.dont_use"));
            return;
        }

        // MinePiece runs its key on both sides, the client first: the packet must leave after the
        // selection and before the effects added by starting the technique
        ModNetwork.sendToPlayer(new PacketTechniqueKey(true), player);
        KeyStartTechniqueOnKeyPressedProcedure.execute(player);
    }

    /** The player let go of the use key: charged and continuous techniques look at it. */
    public static void releaseKey(ServerPlayer player) {
        KeyStartTechniqueOnKeyReleasedProcedure.execute(player);
        ModNetwork.sendToPlayer(new PacketTechniqueKey(false), player);
    }

    // ==========================================
    // BATTLE MODE (server)
    // ==========================================

    /**
     * Turns MinePiece's battle mode on for a technique used from the CrazyPiece hotbar, which has a
     * battle mode of its own. It stays on until the technique is over and not only while it starts,
     * because Void Century can put off the start by some ticks and MinePiece checks the mode then.
     */
    private static void lendBattleMode(ServerPlayer player, MinepieceModVariables.PlayerVariables vars) {
        if (vars.PlayerBattleMode && !BATTLE_MODE_UNTIL.containsKey(player.getUUID())) return;   // turned on by the player
        BATTLE_MODE_UNTIL.put(player.getUUID(), player.level().getGameTime() + BATTLE_MODE_TICKS);
        if (!vars.PlayerBattleMode) {
            vars.PlayerBattleMode = true;
            vars.syncPlayerVariables(player);
        }
    }

    /** Turns the battle mode off again if it was on only because of {@link #lendBattleMode}. */
    private static void returnBattleMode(ServerPlayer player) {
        if (BATTLE_MODE_UNTIL.remove(player.getUUID()) == null) return;
        if (FOLLOWING_HOTBAR.contains(player.getUUID())) return;   // stays on with the CrazyPiece battle mode
        MinepieceModVariables.PlayerVariables vars = variables(player);
        if (vars == null || !vars.PlayerBattleMode) return;
        vars.PlayerBattleMode = false;
        vars.syncPlayerVariables(player);
    }

    /** The player turned the CrazyPiece battle mode on or off. */
    public static void setHotbarBattleMode(ServerPlayer player, boolean on) {
        if (on) HOTBAR_BATTLE_MODE.add(player.getUUID());
        else HOTBAR_BATTLE_MODE.remove(player.getUUID());
    }

    public static boolean isHotbarBattleMode(ServerPlayer player) {
        return HOTBAR_BATTLE_MODE.contains(player.getUUID());
    }

    /**
     * MinePiece guards only for the players with a character or a fruit when they sneak: this does the
     * same for the others, while the CrazyPiece battle mode is on. The rest is up to MinePiece.
     */
    private static void guardWithoutCharacter(ServerPlayer player) {
        if (player.tickCount % GUARD_INTERVAL_TICKS != 0 || !player.isShiftKeyDown() || !player.isAlive()) return;
        if (!HOTBAR_BATTLE_MODE.contains(player.getUUID()) || OverlayHaveTechniqueProcedure.execute(player)) return;
        StartGuardProcedure.execute(player);
    }

    /**
     * MinePiece starts every player in battle mode, which stops block breaking, and only lets a player
     * with a character turn it off. A player without one could never break blocks: turn it off for them.
     */
    private static void releaseBattleModeWithoutCharacter(ServerPlayer player) {
        if (player.tickCount % GUARD_INTERVAL_TICKS != 0 || BATTLE_MODE_UNTIL.containsKey(player.getUUID())) return;
        MinepieceModVariables.PlayerVariables vars = variables(player);
        if (vars == null || !vars.PlayerBattleMode || OverlayHaveTechniqueProcedure.execute(player)) return;
        vars.PlayerBattleMode = false;
        vars.syncPlayerVariables(player);
    }

    /**
     * MinePiece attacks with the held weapon (its combos and the weapon animations of MinePiece, Void
     * Century and HakMinePiece) only while its own battle mode is on. While the CrazyPiece battle mode
     * is on, MinePiece's is turned on too for a player with a MinePiece character or fruit, and off
     * again with it if it was turned on here.
     */
    private static void followHotbarBattleMode(ServerPlayer player) {
        UUID id = player.getUUID();
        boolean wanted = HOTBAR_BATTLE_MODE.contains(id) && OverlayHaveTechniqueProcedure.execute(player);
        if (wanted == FOLLOWING_HOTBAR.contains(id)) return;
        MinepieceModVariables.PlayerVariables vars = variables(player);
        if (vars == null) return;
        if (wanted) {
            if (vars.PlayerBattleMode && !BATTLE_MODE_UNTIL.containsKey(id)) return;   // turned on by the player
            FOLLOWING_HOTBAR.add(id);
            BATTLE_MODE_UNTIL.remove(id);
            if (!vars.PlayerBattleMode) {
                vars.PlayerBattleMode = true;
                vars.syncPlayerVariables(player);
            }
        } else {
            FOLLOWING_HOTBAR.remove(id);
            if (vars.PlayerBattleMode && !BATTLE_MODE_UNTIL.containsKey(id)) {
                vars.PlayerBattleMode = false;
                vars.syncPlayerVariables(player);
            }
        }
    }

    /** Registered by {@code CrazyPiece} only if MinePiece is installed. */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        guardWithoutCharacter(player);
        if (player.tickCount % GUARD_INTERVAL_TICKS == 0) followHotbarBattleMode(player);
        releaseBattleModeWithoutCharacter(player);

        Long until = BATTLE_MODE_UNTIL.get(player.getUUID());
        if (until == null) return;

        boolean running = player.hasEffect((MobEffect) MinepieceModMobEffects.SKILL.get())
                || player.getPersistentData().getBoolean(KEY_PRESSED);
        if (!running && player.level().getGameTime() >= until) returnBattleMode(player);
    }

    /** Before the player is saved, or the battle mode would still be on at the next login. */
    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        returnBattleMode(player);
        HOTBAR_BATTLE_MODE.remove(player.getUUID());
        followHotbarBattleMode(player);
        LAST_LIST.remove(player.getUUID());
    }

    private static void message(ServerPlayer player, Component text) {
        player.displayClientMessage(text, true);
    }

    // ==========================================
    // CLIENT
    // ==========================================

    /** Client half of MinePiece's key, run when the server has handled the press or the release. */
    public static void applyKeyOnClient(Player player, boolean pressed) {
        if (pressed) {
            KeyStartTechniqueOnKeyPressedProcedure.execute(player);
        } else {
            KeyStartTechniqueOnKeyReleasedProcedure.execute(player);
        }
    }

    /** The player's energy as last synced by MinePiece; null if the player has no character and no fruit. */
    public static Energy getEnergy(Player player) {
        MinepieceModVariables.PlayerVariables vars = variables(player);
        if (vars == null || !OverlayHaveTechniqueProcedure.execute(player)) return null;
        return new Energy(Math.round(vars.PlayerEnergy), Math.round(vars.PlayerEnergyMAX));
    }

    /** The player's guard, read from MinePiece's effects. */
    public static Guard getGuard(Player player) {
        if (LogicGuardJustProcedure.execute(player)) return Guard.PERFECT;
        if (LogicGuardProcedure.execute(player)) return Guard.NORMAL;
        return LogicCantJustGuardProcedure.execute(player) ? Guard.COOLDOWN : Guard.NONE;
    }

    /** Whether MinePiece's battle mode is on in the player's data. */
    public static boolean isBattleMode(Player player) {
        MinepieceModVariables.PlayerVariables vars = variables(player);
        return vars != null && vars.PlayerBattleMode;
    }

    /** Changes only the client copy of the battle mode; the server is not told. */
    public static void setClientBattleMode(Player player, boolean on) {
        MinepieceModVariables.PlayerVariables vars = variables(player);
        if (vars != null) vars.PlayerBattleMode = on;
    }

    /** Remaining cooldown in ticks of a listed technique, read from MinePiece's effects. */
    public static int getCooldownTicks(Player player, String id) {
        MinePieceTechnique technique = MinePieceAbilityProvider.find(id);
        if (technique == null) return 0;
        int number = Integer.parseInt(id.substring(id.lastIndexOf('/') + 1));
        return cooldownTicks(player, technique.physical(), number);
    }

    /** MinePiece has no cooldown per technique: the physical ones share one, all the others another. */
    private static int cooldownTicks(Player player, boolean physical, int number) {
        MobEffectInstance cooldown = player.getEffect((MobEffect) (physical
                ? MinepieceModMobEffects.COOLDOWN_TIME_COMBAT.get()
                : MinepieceModMobEffects.COOLDOWN_TIME.get()));
        if (cooldown == null || cooldown.isInfiniteDuration()) return 0;
        // The basic attacks are stopped only by their own cooldown, which has a higher level
        if (physical && number <= LAST_BASIC_ATTACK && (number == 0 || cooldown.getAmplifier() == 0)) return 0;
        return cooldown.getDuration();
    }

    private static MinepieceModVariables.PlayerVariables variables(Player player) {
        return player.getCapability(MinepieceModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElse(null);
    }
}
