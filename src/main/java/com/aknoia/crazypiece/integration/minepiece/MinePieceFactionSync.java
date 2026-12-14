package com.aknoia.crazypiece.integration.minepiece;

import java.lang.reflect.Field;

import com.aknoia.crazypiece.faction.UnifiedFaction;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;

/**
 * MinePiece's faction tags, stored in the entity persistent data ({@code ForgeData}) and read by
 * its combat logic: {@code Pirate} (double, crew id, 0 = not a pirate), {@code Marine} and
 * {@code Revolutionary} (booleans). Key names and types were checked in a test save (2026-12-08).
 * <p>
 * Only NBT and reflection are used, so no MinePiece class is loaded. Callers must check that
 * MinePiece is installed.
 */
public final class MinePieceFactionSync {
    private static final String PIRATE = "Pirate";
    private static final String MARINE = "Marine";
    private static final String REVOLUTIONARY = "Revolutionary";

    private static final String VARIABLES_CLASS = "net.mcreator.minepiece.network.MinepieceModVariables";
    /** Character chosen with MinePiece's skill selector; 0 = none. */
    private static final String CHARACTER_FIELD = "PlayerSkill1";

    /**
     * Crew id MinePiece gives every player with a character (shared with the Straw Hat and Heart
     * pirates NPCs, so they are allies).
     */
    private static final double PLAYER_PIRATE_ID = 10.0d;

    private MinePieceFactionSync() {}

    /** The three MinePiece faction tags of an entity. */
    public record Tags(double pirate, boolean marine, boolean revolutionary) {}

    /** The tags of a player or of a MinePiece NPC (all false/0 for entities without them). */
    public static Tags read(Entity entity) {
        CompoundTag data = entity.getPersistentData();
        return new Tags(data.getDouble(PIRATE), data.getBoolean(MARINE), data.getBoolean(REVOLUTIONARY));
    }

    public static void write(Player player, Tags tags) {
        CompoundTag data = player.getPersistentData();
        data.putDouble(PIRATE, tags.pirate());
        data.putBoolean(MARINE, tags.marine());
        data.putBoolean(REVOLUTIONARY, tags.revolutionary());
    }

    /**
     * The tags the player should have for {@code faction}, given the current ones.
     * <ul>
     * <li>Pirate: keeps a crew id already set; otherwise uses MinePiece's own rule (crew 10 only
     * for players with a MinePiece character, civilian without one).</li>
     * <li>Bounty Hunter and Celestial Dragon: no MinePiece faction, so MinePiece's Marines do not
     * attack them.</li>
     * <li>{@link UnifiedFaction#NONE}: the current tags (not managed).</li>
     * </ul>
     */
    public static Tags desired(Player player, UnifiedFaction faction, Tags current) {
        return switch (faction) {
            case NONE -> current;
            case PIRATE -> new Tags(current.pirate() > 0.0d ? current.pirate()
                    : (hasCharacter(player) ? PLAYER_PIRATE_ID : 0.0d), false, false);
            case MARINE -> new Tags(0.0d, true, false);
            case REVOLUTIONARY -> new Tags(0.0d, false, true);
            case BOUNTY_HUNTER -> new Tags(0.0d, false, false);
            // As Void Century writes them: no MinePiece faction
            case CELESTIAL_DRAGON -> new Tags(0.0d, false, false);
        };
    }

    /** Writes the tags for {@code faction} if they differ. Returns true if something was written. */
    public static boolean apply(Player player, UnifiedFaction faction) {
        Tags current = read(player);
        Tags target = desired(player, faction, current);
        if (target.equals(current)) return false;
        write(player, target);
        return true;
    }

    /** Whether the player has a MinePiece character ({@code PlayerSkill1 != 0}); true if unreadable. */
    private static boolean hasCharacter(Player player) {
        try {
            Field capField = Class.forName(VARIABLES_CLASS).getField("PLAYER_VARIABLES_CAPABILITY");
            @SuppressWarnings("unchecked")
            Capability<Object> cap = (Capability<Object>) capField.get(null);
            if (cap == null) return true;
            Object vars = player.getCapability(cap, (Direction) null).resolve().orElse(null);
            if (vars == null) return true;
            return vars.getClass().getField(CHARACTER_FIELD).getDouble(vars) != 0.0d;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            // Unknown layout: behave as MinePiece does for players with a character
            return true;
        }
    }
}
