package com.aknoia.crazypiece.integration.tpp;

import java.util.List;

import com.aknoia.crazypiece.network.ModNetwork;
import com.aknoia.crazypiece.network.packets.PacketSyncCooldown;

import net.mcreator.trueprimepiecetwo.init.TrueprimepiecetwoModMobEffects;
import net.mcreator.trueprimepiecetwo.network.TrueprimepiecetwoModVariables;
import net.mcreator.trueprimepiecetwo.procedures.BasecombatskillsactionProcedure;
import net.mcreator.trueprimepiecetwo.procedures.BlacklegskillsactionProcedure;
import net.mcreator.trueprimepiecetwo.procedures.DragonskillsactionProcedure;
import net.mcreator.trueprimepiecetwo.procedures.GomuskillsactionProcedure;
import net.mcreator.trueprimepiecetwo.procedures.GoroskillsactionProcedure;
import net.mcreator.trueprimepiecetwo.procedures.GuraskillsactionProcedure;
import net.mcreator.trueprimepiecetwo.procedures.GuruskillsactionProcedure;
import net.mcreator.trueprimepiecetwo.procedures.LeopardskillsactionProcedure;
import net.mcreator.trueprimepiecetwo.procedures.MaguskillsactionProcedure;
import net.mcreator.trueprimepiecetwo.procedures.MasteryCallProcedure;
import net.mcreator.trueprimepiecetwo.procedures.MeraskillsactionProcedure;
import net.mcreator.trueprimepiecetwo.procedures.MochiskillsactionProcedure;
import net.mcreator.trueprimepiecetwo.procedures.OneswordskillsactionProcedure;
import net.mcreator.trueprimepiecetwo.procedures.OpeskillsactionProcedure;
import net.mcreator.trueprimepiecetwo.procedures.PawskillsactionProcedure;
import net.mcreator.trueprimepiecetwo.procedures.PikaskillsactionProcedure;
import net.mcreator.trueprimepiecetwo.procedures.ToriskillsactionProcedure;
import net.mcreator.trueprimepiecetwo.procedures.TwoswordskillsactionProcedure;
import net.mcreator.trueprimepiecetwo.procedures.VenomskillsactionProcedure;
import net.mcreator.trueprimepiecetwo.procedures.ZushiskillsactionProcedure;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Server-side use of the True Prime Piece abilities from the CrazyPiece hotbar. Only the
 * "Combat" moves are supported for now.
 * <p>
 * This class imports TPP classes: use it ONLY after checking
 * {@code Mods.isLoaded(Mods.TRUE_PRIME_PIECE)}.
 * <p>
 * TPP's own trigger ({@code AbilityUseTriggerProcedure}) only works on its 7 ability slots, so the
 * procedure of the fighting style is called directly: TPP's slots and combat mode are not touched.
 */
public final class TppAbilities {
    private static final String COMBAT_TYPE = "Combat";

    /**
     * TPP has two procedures that each lower a cooldown by 1 per tick, so its cooldowns last half
     * of their value in ticks. Same speed here.
     */
    private static final double COOLDOWN_STEP = 2.0;
    private static final double TICKS_PER_SECOND = 20.0;

    /**
     * A running cooldown is sent again to the client this often: it covers the moves used with TPP's
     * own key, the login and the dimension changes.
     */
    private static final int SYNC_INTERVAL_TICKS = 10;

    /** {@code number} is the value TPP uses to pick the move inside the procedure of its style. */
    private record Move(String id, String type, String name, String masteryField, int requiredMastery, double number) {}

    private static final List<Move> COMBAT_MOVES = TPPAbilitysList.ABILITIES.stream()
    		.filter(a -> a.containsKey("move"))
    		.map(a -> new Move(
    					TPPAbilityProvider.makeId(a.get("type"), a.get("name")),
    					a.get("type"), a.get("name"), a.get("masteryField"),
    					Integer.parseInt(a.get("req")), Double.parseDouble(a.get("move"))
    				)
    			).toList();

    private TppAbilities() {}

    /**
     * Uses the ability with the given full id ({@code tpp:combat/strike}). Unknown abilities and
     * those above the player's mastery are ignored, so a modified client cannot use them.
     */
    public static void useAbility(ServerPlayer player, String id) {
        Move move = findMove(id);
        if (move == null || !player.isAlive()) return;

        TrueprimepiecetwoModVariables.PlayerVariables vars = variables(player);
        if (vars == null) return;
        CompoundTag tag = (CompoundTag) vars.writeNBT();
        if (!TPPAbilityProvider.isOwned(move.type, tag)) return;
        if (tag.getDouble(move.masteryField()) < move.requiredMastery()) return;

        // Same check as TPP's key handler: another move is still running
        if (player.hasEffect((MobEffect) TrueprimepiecetwoModMobEffects.MOVEINUSE.get())) return;

        // TPP keeps the cooldown in the player's persistent data, under the name of the ability
        double cooldown = player.getPersistentData().getDouble(move.name());
        if (cooldown > 0.0) {
            int seconds = (int) Math.ceil(cooldown / COOLDOWN_STEP / TICKS_PER_SECOND);
            player.displayClientMessage(
                    Component.translatable("message.crazypiece.ability.on_cooldown", seconds), true);
            return;
        }

        // Runs the move and starts its cooldown, then gives the mastery experience like TPP does
        runMove(player, move);
        MasteryCallProcedure.execute(player,  move.type());
        /*BasecombatskillsactionProcedure.execute(player.level(), player.getX(), player.getY(), player.getZ(),
                player, move.number(), move.name());
        MasteryCallProcedure.execute(player, COMBAT_TYPE);*/
        syncCooldown(player, move);
    }

    /** Sends the remaining cooldown of the move, so the client can draw it on the hotbar. */
    private static void syncCooldown(ServerPlayer player, Move move) {
        double cooldown = player.getPersistentData().getDouble(move.name());
        int ticks = (int) Math.ceil(cooldown / COOLDOWN_STEP);
        ModNetwork.sendToPlayer(new PacketSyncCooldown(move.id(), ticks), player);
    }
    
    private static void runMove(ServerPlayer player, Move move) {
        Level w = player.level();
        double x = player.getX(), y = player.getY(), z = player.getZ();
        double n = move.number();
        String name = move.name();
        switch (move.type()) {
            case "Combat" -> BasecombatskillsactionProcedure.execute(w, x, y, z, player, n, name);
            case "Blackleg" -> BlacklegskillsactionProcedure.execute(w, x, y, z, player, n, name);
            case "Oness" -> OneswordskillsactionProcedure.execute(w, x, y, z, player, n, name);
            case "Twoss" -> TwoswordskillsactionProcedure.execute(w, x, y, z, player, n, name);
            case "Mera" -> MeraskillsactionProcedure.execute(w, x, y, z, player, n, name);
            case "Gomu" -> GomuskillsactionProcedure.execute(w, x, y, z, player, n, name);
            case "Goro" -> GoroskillsactionProcedure.execute(w, x, y, z, player, n, name);
            case "Gura" -> GuraskillsactionProcedure.execute(w, x, y, z, player, n, name);
            case "Guru" -> GuruskillsactionProcedure.execute(w, x, y, z, player, n, name);
            case "Leopard" -> LeopardskillsactionProcedure.execute(w, x, y, z, player, n, name);
            case "Mochi" -> MochiskillsactionProcedure.execute(w, x, y, z, player, n, name);
            case "Nikyu" -> PawskillsactionProcedure.execute(w, x, y, z, player, n, name);
            case "Ope" -> OpeskillsactionProcedure.execute(w, x, y, z, player, n, name);
            case "Pika" -> PikaskillsactionProcedure.execute(w, x, y, z, player, n, name);
            case "Tori" -> ToriskillsactionProcedure.execute(w, x, y, z, player, n, name);
            case "Doku" -> VenomskillsactionProcedure.execute(w, x, y, z, player, n, name);
            case "Zushi" -> ZushiskillsactionProcedure.execute(w, x, y, z, player, n, name);
            // these two do not take the coordinates
            case "Dragon" -> DragonskillsactionProcedure.execute(w, player, n, name);
            case "Magu" -> MaguskillsactionProcedure.execute(w, player, n, name);
        }
    }

    /**
     * Lowers the cooldown of the moves that are not in one of TPP's slots (TPP only does it for the
     * ones that are) and keeps the client up to date. Registered by {@code CrazyPiece} only if TPP is installed.
     */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;

        CompoundTag data = player.getPersistentData();
        TrueprimepiecetwoModVariables.PlayerVariables vars = null;
        for (Move move : COMBAT_MOVES) {
            double cooldown = data.getDouble(move.name());
            if (cooldown <= 0.0) continue;
            if (player.tickCount % SYNC_INTERVAL_TICKS == 0) syncCooldown(player, move);

            if (vars == null) vars = variables(player);
            if (vars == null) return;
            if (isInTppSlot(vars, move.name())) continue;
            data.putDouble(move.name(), Math.max(0.0, cooldown - COOLDOWN_STEP));
        }
    }

    /** Sends all of TPP's player variables to the client, after they were changed from outside TPP. */
    public static void syncVariables(ServerPlayer player) {
        TrueprimepiecetwoModVariables.PlayerVariables vars = variables(player);
        if (vars != null) vars.syncPlayerVariables(player);
    }

    private static Move findMove(String id) {
        for (Move move : COMBAT_MOVES) {
            if (move.id().equals(id)) return move;
        }
        return null;
    }

    private static boolean isInTppSlot(TrueprimepiecetwoModVariables.PlayerVariables vars, String name) {
        return name.equals(vars.Slot1String) || name.equals(vars.Slot2String)
                || name.equals(vars.Slot3String) || name.equals(vars.Slot4String)
                || name.equals(vars.Slot5String) || name.equals(vars.Slot6String)
                || name.equals(vars.Slot7String);
    }

    private static TrueprimepiecetwoModVariables.PlayerVariables variables(ServerPlayer player) {
        return player.getCapability(TrueprimepiecetwoModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElse(null);
    }
}
