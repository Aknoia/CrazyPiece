package com.aknoia.crazypiece.arena;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import com.aknoia.crazypiece.CrazyPiece;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Bosses and groups of enemies the arena key can summon where the player stands
 * ({@link BossSummoner}). To add one: a constant here and its name in the lang files
 * ({@code summon.crazypiece.<name>}).
 */
public enum BossSummon {
    ALVIDA(List.of(
            Enemy.of(1, "minepiece:alvida", "trueprimepiecetwo:alvida", "mineminenomi:alvida")));

    /**
     * {@code count} copies of the first entity of {@code ids} that is installed: the same character
     * can come from more than one mod.
     */
    public record Enemy(int count, List<ResourceLocation> ids) {
        public static Enemy of(int count, String... ids) {
            return new Enemy(count, List.of(ids).stream().map(ResourceLocation::new).toList());
        }

        /** The entity to summon, or empty if none of the mods is installed. */
        public Optional<EntityType<?>> type() {
            return ids.stream().filter(ForgeRegistries.ENTITY_TYPES::containsKey)
                    .<EntityType<?>>map(ForgeRegistries.ENTITY_TYPES::getValue).findFirst();
        }
    }

    private final List<Enemy> enemies;

    BossSummon(List<Enemy> enemies) {
        this.enemies = enemies;
    }

    public List<Enemy> enemies() {
        return enemies;
    }

    /** Translation key of the name, e.g. {@code summon.crazypiece.alvida}. */
    public String translationKey() {
        return "summon." + CrazyPiece.MODID + "." + name().toLowerCase(Locale.ROOT);
    }

    /** Whether at least one of its enemies can be summoned with the installed mods. */
    public boolean isAvailable() {
        return enemies.stream().anyMatch(enemy -> enemy.type().isPresent());
    }
}