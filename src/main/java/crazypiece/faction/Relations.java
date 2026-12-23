package crazypiece.faction;

import crazypiece.people.Fighter;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import static crazypiece.faction.Faction.BOUNTY_HUNTERS;
import static crazypiece.faction.Faction.CELESTIAL_DRAGONS;
import static crazypiece.faction.Faction.MARINES;
import static crazypiece.faction.Faction.PIRATES;
import static crazypiece.faction.Faction.REVOLUTIONARIES;

/** Chi è nemico di chi: una tabella sola per mob, mercanti e uffici. Guarda il volto pubblico, quindi un rivoluzionario nascosto passa. */
public final class Relations {
    private Relations() {}

    /** Le due fazioni si possono scrivere in qualunque ordine; {@code null} è un civile. */
    public static Stance between(@Nullable Faction one, @Nullable Faction other) {
        if (one == null || other == null) return Stance.NEUTRAL;
        if (one.ordinal() > other.ordinal()) return between(other, one);
        return switch (one) {
            case PIRATES -> other == MARINES || other == BOUNTY_HUNTERS || other == CELESTIAL_DRAGONS ? Stance.ENEMY : Stance.NEUTRAL;
            case MARINES -> other == REVOLUTIONARIES ? Stance.ENEMY : other == BOUNTY_HUNTERS ? Stance.NEUTRAL : Stance.ALLY;
            case REVOLUTIONARIES -> other == REVOLUTIONARIES ? Stance.ALLY : other == CELESTIAL_DRAGONS ? Stance.ENEMY : Stance.NEUTRAL;
            case BOUNTY_HUNTERS -> Stance.NEUTRAL;
            case CELESTIAL_DRAGONS -> Stance.ALLY;
        };
    }

    public static Stance between(LivingEntity one, LivingEntity other) {
        // La ciurma vale più della tabella.
        if (one instanceof Player first && other instanceof Player second && Crews.areMates(first, second)) return Stance.ALLY;
        Faction mine = factionOf(one);
        Faction theirs = factionOf(other);
        // Un ricercato è una preda per chi serve o vende alla Marina, da qualunque parte stia.
        if (hunts(mine) && isWanted(other) || hunts(theirs) && isWanted(one)) return Stance.ENEMY;
        return between(mine, theirs);
    }

    /** Chi la Marina non serve. */
    public static boolean isMarineEnemy(Player player) {
        return PublicFace.of(player).bounty() > 0 || between(MARINES, PublicFace.of(player).faction()) == Stance.ENEMY;
    }

    private static boolean hunts(@Nullable Faction faction) {
        return faction == MARINES || faction == BOUNTY_HUNTERS;
    }

    private static @Nullable Faction factionOf(LivingEntity who) {
        return who instanceof Fighter fighter ? fighter.kind().faction() : PublicFace.of(who).faction();
    }

    private static boolean isWanted(LivingEntity who) {
        return who instanceof Fighter fighter ? fighter.bounty() > 0 : PublicFace.of(who).bounty() > 0;
    }
}
