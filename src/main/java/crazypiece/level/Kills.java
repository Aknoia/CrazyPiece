package crazypiece.level;

import crazypiece.CrazyPiece;
import crazypiece.combat.Defeat;
import crazypiece.combat.Defeats;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Enemy;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

/** Gli XP dei mob ostili, divisi fra i giocatori che li hanno feriti in base al danno fatto. */
final class Kills {
    /** Quanto vale ogni mob: {@code data/<namespace>/data_maps/entity_type/xp.json}. */
    private static final DataMapType<EntityType<?>, Integer> XP =
            DataMapType.builder(CrazyPiece.id("xp"), Registries.ENTITY_TYPE, ExtraCodecs.NON_NEGATIVE_INT).build();
    private static final float HEALTH_PER_XP = 4;

    private Kills() {}

    static void register(IEventBus modBus) {
        modBus.addListener((RegisterDataMapTypesEvent event) -> event.register(XP));
        Defeats.addListener(Kills::pay);
    }

    private static void pay(Defeat defeat) {
        if (!(defeat.loser() instanceof Mob mob)) return;
        double worth = worth(mob);
        defeat.shares().forEach((player, share) -> {
            int points = (int) Math.round(worth * share);
            if (points > 0) Experience.add(player, points);
        });
    }

    /** Un mob ostile che non è nel file, come quelli di altre mod, vale in base alla sua vita. */
    static double worth(Mob mob) {
        Integer listed = mob.getType().builtInRegistryHolder().getData(XP);
        double worth = listed != null ? listed : mob instanceof Enemy ? mob.getMaxHealth() / HEALTH_PER_XP : 0;
        return mob.getSpawnType() == MobSpawnType.SPAWNER ? worth * LevelConfig.spawnerXp() : worth;
    }
}