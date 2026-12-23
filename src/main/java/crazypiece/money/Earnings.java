package crazypiece.money;

import crazypiece.CrazyPiece;
import crazypiece.combat.Defeat;
import crazypiece.combat.Defeats;
import crazypiece.data.WorldConfig;
import crazypiece.level.Levels;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.common.ModConfigSpec;

/** I Belly dei nemici che hanno tasche, divisi come gli XP e misurati su quelli: così non c'è una seconda tabella da tenere uguale. */
final class Earnings {
    private static final TagKey<EntityType<?>> CARRIES_BELLY = TagKey.create(Registries.ENTITY_TYPE, CrazyPiece.id("carries_belly"));
    private static ModConfigSpec.IntValue bellyPerXp;

    private Earnings() {}

    static void register() {
        WorldConfig.section("earnings", builder -> bellyPerXp = builder.comment("Belly carried by an enemy for every XP it is worth.")
                .defineInRange("bellyPerXp", 100, 0, 1_000_000));
        Defeats.addListener(Earnings::pay);
    }

    private static void pay(Defeat defeat) {
        if (!(defeat.loser() instanceof Mob mob) || !mob.getType().is(CARRIES_BELLY)) return;
        double carried = Levels.worth(mob) * WorldConfig.read(bellyPerXp);
        defeat.shares().forEach((player, share) -> {
            long part = Math.round(carried * share);
            if (part <= 0) return;
            Wallet.earn(player, part);
            player.displayClientMessage(Component.translatable("message.crazypiece.earned", Belly.text(part)), true);
        });
    }
}
