package crazypiece.faction;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.crafting.Ingredient;

/** Che cosa chiede un incarico. */
public sealed interface Goal {
    Codec<Goal> CODEC = Codec.STRING.dispatch("type", goal -> goal instanceof Defeat ? "defeat" : "deliver",
            type -> type.equals("defeat") ? Defeat.CODEC : Deliver.CODEC);

    int count();

    record Defeat(HolderSet<EntityType<?>> who, int count) implements Goal {
        private static final MapCodec<Defeat> CODEC = RecordCodecBuilder.mapCodec(goal -> goal.group(
                RegistryCodecs.homogeneousList(Registries.ENTITY_TYPE).fieldOf("who").forGetter(Defeat::who),
                ExtraCodecs.POSITIVE_INT.fieldOf("count").forGetter(Defeat::count)).apply(goal, Defeat::new));
    }

    record Deliver(Ingredient what, int count) implements Goal {
        private static final MapCodec<Deliver> CODEC = RecordCodecBuilder.mapCodec(goal -> goal.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("what").forGetter(Deliver::what),
                ExtraCodecs.POSITIVE_INT.fieldOf("count").forGetter(Deliver::count)).apply(goal, Deliver::new));
    }
}
