package crazypiece.people;

import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

/** Che cosa fa un personaggio. */
public enum Job implements StringRepresentable {
    MERCHANT("merchant"),
    MARINE_OFFICE("marine_office"),
    PIRATE_RECRUITER("pirate_recruiter"),
    HUNTER_RECRUITER("hunter_recruiter"),
    CROSS_GUILD_CONTACT("cross_guild_contact"),
    /** Per gli altri è un mercante qualunque: il suo vero lavoro non arriva ai client. */
    REVOLUTIONARY_CONTACT("revolutionary_contact");

    public static final Codec<Job> CODEC = StringRepresentable.fromEnum(Job::values);

    private final String name;

    Job(String name) {
        this.name = name;
    }

    /** Il lavoro che dice di fare. */
    public Job shown() {
        return this == REVOLUTIONARY_CONTACT ? MERCHANT : this;
    }

    public Component title() {
        return Component.translatable("person.crazypiece." + name);
    }

    Component greeting() {
        return Component.translatable("person.crazypiece." + name + ".greeting");
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
