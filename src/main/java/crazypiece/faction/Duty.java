package crazypiece.faction;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;

/**
 * Un incarico preso e a che punto è.
 *
 * @param count  quanti ne chiede: sta anche qui perché il client non conosce i file degli incarichi
 * @param unseen vero se un testimone lo fa fallire
 * @param trial  il rango che si ottiene, se è una prova
 */
public record Duty(ResourceLocation assignment, int done, int count, boolean unseen, Optional<Rank> trial) {
    static final Codec<Duty> CODEC = RecordCodecBuilder.create(duty -> duty.group(
            ResourceLocation.CODEC.fieldOf("assignment").forGetter(Duty::assignment),
            Codec.INT.fieldOf("done").forGetter(Duty::done),
            Codec.INT.fieldOf("count").forGetter(Duty::count),
            Codec.BOOL.fieldOf("unseen").forGetter(Duty::unseen),
            Rank.CODEC.optionalFieldOf("trial").forGetter(Duty::trial)).apply(duty, Duty::new));

    Duty advance() {
        return new Duty(assignment, done + 1, count, unseen, trial);
    }

    public Component title() {
        return title(assignment);
    }

    public Component description() {
        return description(assignment, count);
    }

    static Component title(ResourceLocation assignment) {
        return Component.translatable(assignment.toLanguageKey("assignment").replace('/', '.'));
    }

    static Component description(ResourceLocation assignment, int count) {
        return Component.translatable(assignment.toLanguageKey("assignment").replace('/', '.') + ".description", count);
    }
}
