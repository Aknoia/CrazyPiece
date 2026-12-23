package crazypiece.data;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.function.Consumer;

/**
 * Le regole di soldi, fazioni e taglie, in {@code crazypiece-world.toml}. Il server le manda ai client. Ogni sistema aggiunge le
 * proprie voci prima di {@link #register}.
 */
public final class WorldConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    private static ModConfigSpec spec;

    private WorldConfig() {}

    public static void section(String name, Consumer<ModConfigSpec.Builder> entries) {
        BUILDER.push(name);
        entries.accept(BUILDER);
        BUILDER.pop();
    }

    public static void register(ModContainer mod) {
        spec = BUILDER.build();
        // Il nome serve: quello predefinito è già di LevelConfig.
        mod.registerConfig(ModConfig.Type.SERVER, spec, "crazypiece-world.toml");
    }

    /** Il valore scelto, o quello predefinito quando il file non è caricato: lo schermo si disegna anche mentre il mondo si chiude. */
    public static <T> T read(ModConfigSpec.ConfigValue<T> value) {
        return spec.isLoaded() ? value.get() : value.getDefault();
    }
}
