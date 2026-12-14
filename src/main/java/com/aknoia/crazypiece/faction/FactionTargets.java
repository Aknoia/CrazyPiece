package com.aknoia.crazypiece.faction;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.minepiece.MinePieceFactionSync;
import com.aknoia.crazypiece.integration.mmnm.MineMineNoMiBridge;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

/**
 * Which side an NPC belongs to, for the loyalty rules ({@link FactionLoyalty}). Checked in order:
 * <ol>
 * <li>entity type tags {@code crazypiece:pirates}, {@code crazypiece:marines},
 * {@code crazypiece:revolutionaries} (datapack; used for True Prime Piece, whose mobs have no
 * faction data);</li>
 * <li>MinePiece tags in the persistent data ({@code Marine}, {@code Revolutionary},
 * {@code Pirate} &gt; 0);</li>
 * <li>Mine Mine no Mi faction of the NPC.</li>
 * </ol>
 * Players are not classified: they never give loyalty.
 */
public final class FactionTargets {
    public enum Side { NONE, PIRATE, MARINE, REVOLUTIONARY }

    public static final TagKey<EntityType<?>> PIRATES = tag("pirates");
    public static final TagKey<EntityType<?>> MARINES = tag("marines");
    public static final TagKey<EntityType<?>> REVOLUTIONARIES = tag("revolutionaries");

    private static final String MMNM_PIRATE = Mods.MINE_MINE_NO_MI + ":pirate";
    private static final String MMNM_MARINE = Mods.MINE_MINE_NO_MI + ":marine";
    private static final String MMNM_REVOLUTIONARY = Mods.MINE_MINE_NO_MI + ":revolutionary_army";

    private FactionTargets() {}

    private static TagKey<EntityType<?>> tag(String path) {
        return TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(CrazyPiece.MODID, path));
    }

    public static Side classify(LivingEntity entity) {
        EntityType<?> type = entity.getType();
        if (type.is(MARINES)) return Side.MARINE;
        if (type.is(REVOLUTIONARIES)) return Side.REVOLUTIONARY;
        if (type.is(PIRATES)) return Side.PIRATE;

        if (Mods.isLoaded(Mods.MINE_PIECE)) {
            // Some MinePiece Warlords have a crew id and Marine = true: they count as Marines
            MinePieceFactionSync.Tags tags = MinePieceFactionSync.read(entity);
            if (tags.marine()) return Side.MARINE;
            if (tags.revolutionary()) return Side.REVOLUTIONARY;
            if (tags.pirate() > 0.0d) return Side.PIRATE;
        }

        if (Mods.isLoaded(Mods.MINE_MINE_NO_MI)) {
            String faction = MineMineNoMiBridge.getFactionId(entity);
            if (faction.equals(MMNM_MARINE)) return Side.MARINE;
            if (faction.equals(MMNM_REVOLUTIONARY)) return Side.REVOLUTIONARY;
            if (faction.equals(MMNM_PIRATE)) return Side.PIRATE;
        }
        return Side.NONE;
    }
}
