package crazypiece.fruit.hie;

import crazypiece.fruit.DevilFruit;
import crazypiece.fruit.RogiaBody;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Il corpo di ghiaccio: i colpi lo mandano in pezzi e lui si ricompone, capitolo 320. Camminando gela l'acqua sotto i piedi. */
public final class HieBody {
    private static final int WALK_RADIUS = 2;
    private static final int WALK_TICKS = 200;
    private static final int MAX_LOOK_DOWN = 6;

    private HieBody() {}

    public static void register(IEventBus gameBus) {
        var body = new RogiaBody(DevilFruit.HIE, HieFx.BODY, source -> false, source -> source.is(DamageTypeTags.IS_FREEZING));
        body.register(gameBus);
        Frozen.register(gameBus);
        gameBus.addListener((PlayerTickEvent.Post event) -> {
            if (event.getEntity() instanceof ServerPlayer player && body.isMadeOfIt(player)) walkOnWater(player);
        });
    }

    /** Accovacciarsi vuol dire voler scendere in acqua. */
    private static void walkOnWater(ServerPlayer player) {
        if (player.isShiftKeyDown() || player.isSpectator() || player.isPassenger() || player.getAbilities().flying) return;
        Vec3 speed = player.getKnownMovement();
        // Chi cade veloce salterebbe la superficie fra un tick e l'altro.
        int down = Mth.clamp(Mth.ceil(-speed.y * 2), 0, MAX_LOOK_DOWN) + 1;
        BlockPos feet = BlockPos.containing(player.getX() + speed.x, player.getY() + 0.01, player.getZ() + speed.z);
        for (int step = 1; step <= down; step++) {
            for (int x = -WALK_RADIUS; x <= WALK_RADIUS; x++) {
                for (int z = -WALK_RADIUS; z <= WALK_RADIUS; z++) {
                    BlockPos pos = feet.offset(x, -step, z);
                    if (x * x + z * z <= WALK_RADIUS * WALK_RADIUS + 1 && player.level().getBlockState(pos.above()).isAir()) {
                        MeltingIce.place(player, pos, MeltingIce.Kind.SEA, WALK_TICKS);
                    }
                }
            }
        }
    }
}
