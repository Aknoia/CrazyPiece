package crazypiece.bounty;

import com.mojang.serialization.Codec;
import crazypiece.money.Belly;
import crazypiece.people.Job;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.StringRepresentable;

/** Chi mette la taglia, e quindi chi la paga. */
public enum Issuer implements StringRepresentable {
    WORLD_GOVERNMENT("world_government", Job.MARINE_OFFICE), CROSS_GUILD("cross_guild", Job.CROSS_GUILD_CONTACT);

    public static final Codec<Issuer> CODEC = StringRepresentable.fromEnum(Issuer::values);

    private final String name;
    private final Job payer;

    Issuer(String name, Job payer) {
        this.name = name;
        this.payer = payer;
    }

    /** Il personaggio che ha i suoi manifesti e paga chi ha preso qualcuno. */
    public Job payer() {
        return payer;
    }

    /** Come la scrive sui suoi manifesti: la Cross Guild conta in stelle, da cento milioni, e in corone, da un miliardo. */
    public MutableComponent price(long amount) {
        if (this == WORLD_GOVERNMENT) return Belly.text(amount);
        return Component.literal(amount >= CrossGuild.CROWN ? "\u265B".repeat((int) (amount / CrossGuild.CROWN)) : "\u2605".repeat((int) (amount / CrossGuild.STAR)));
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
