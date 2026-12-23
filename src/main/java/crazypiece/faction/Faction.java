package crazypiece.faction;

import com.mojang.serialization.Codec;
import crazypiece.people.Job;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;

/** Da che parte sta un giocatore. Chi non ne ha una è un civile. */
public enum Faction implements StringRepresentable {
    PIRATES("pirates", 0xFFFF7A6E, Job.PIRATE_RECRUITER),
    MARINES("marines", 0xFF7DB2FF, Job.MARINE_OFFICE),
    REVOLUTIONARIES("revolutionaries", 0xFFE0C95A, Job.REVOLUTIONARY_CONTACT),
    BOUNTY_HUNTERS("bounty_hunters", 0xFFD9AE72, Job.HUNTER_RECRUITER),
    CELESTIAL_DRAGONS("celestial_dragons", 0xFFE7D9FF, null);

    public static final Codec<Faction> CODEC = StringRepresentable.fromEnum(Faction::values);

    private final String name;
    private final int color;
    private final @Nullable Job recruiter;

    /** @param color del suo nome; si deve leggere sul fondo scuro dei pannelli  @param recruiter con chi si parla per entrare e per gli incarichi */
    Faction(String name, int color, @Nullable Job recruiter) {
        this.name = name;
        this.color = color;
        this.recruiter = recruiter;
    }

    public int color() {
        return color;
    }

    public @Nullable Job recruiter() {
        return recruiter;
    }

    /** Dal più basso al più alto. */
    public List<Rank> ranks() {
        return Arrays.stream(Rank.values()).filter(rank -> rank.faction() == this).toList();
    }

    public Component title() {
        return Component.translatable("faction.crazypiece." + name);
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
