package crazypiece.level;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Le regole della crescita, in {@code crazypiece-server.toml}. Il server le manda ai client. I valori restano quelli
 * dell'ultimo caricamento, perché la barra a schermo li legge anche mentre il mondo si chiude.
 */
final class LevelConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    private static final ModConfigSpec.IntValue MAX_LEVEL = BUILDER
            .comment("Highest level a player can reach. Players online follow a change at the next login.")
            .defineInRange("maxLevel", 50, 1, 500);
    private static final ModConfigSpec.IntValue XP_STEP = BUILDER
            .comment("Going from level L to L+1 takes L times this much XP.")
            .defineInRange("xpStep", 20, 1, 1000);
    private static final ModConfigSpec.DoubleValue SPAWNER_XP = BUILDER
            .comment("Share of XP given by mobs born from a monster spawner.")
            .defineInRange("spawnerXp", 0.25, 0, 1);
    private static final ModConfigSpec.IntValue TP_PER_LEVEL = BUILDER
            .comment("TP a player gets at each level, to spend on stats. One TP raises a stat by one point.")
            .defineInRange("tpPerLevel", 3, 0, 100);
    private static final ModConfigSpec.IntValue MAX_STAT_POINTS = BUILDER
            .comment("Highest number of points in a single stat.")
            .defineInRange("maxStatPoints", 50, 1, 1000);
    private static final ModConfigSpec SPEC = BUILDER.build();

    private static volatile int maxLevel = MAX_LEVEL.getDefault();
    private static volatile int xpStep = XP_STEP.getDefault();
    private static volatile double spawnerXp = SPAWNER_XP.getDefault();
    private static volatile int tpPerLevel = TP_PER_LEVEL.getDefault();
    private static volatile int maxStatPoints = MAX_STAT_POINTS.getDefault();

    private LevelConfig() {}

    static void register(IEventBus modBus, ModContainer mod) {
        mod.registerConfig(ModConfig.Type.SERVER, SPEC);
        modBus.addListener((ModConfigEvent.Loading event) -> read(event));
        modBus.addListener((ModConfigEvent.Reloading event) -> read(event));
    }

    private static void read(ModConfigEvent event) {
        if (event.getConfig().getSpec() != SPEC) return;
        maxLevel = MAX_LEVEL.get();
        xpStep = XP_STEP.get();
        spawnerXp = SPAWNER_XP.get();
        tpPerLevel = TP_PER_LEVEL.get();
        maxStatPoints = MAX_STAT_POINTS.get();
    }

    static int maxLevel() {
        return maxLevel;
    }

    static int xpStep() {
        return xpStep;
    }

    static double spawnerXp() {
        return spawnerXp;
    }

    static int tpPerLevel() {
        return tpPerLevel;
    }

    static int maxStatPoints() {
        return maxStatPoints;
    }
}
