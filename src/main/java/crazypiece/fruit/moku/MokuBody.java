package crazypiece.fruit.moku;

import net.minecraft.world.damagesource.DamageTypes;
import crazypiece.fruit.DevilFruit;
import crazypiece.combat.Heat;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import crazypiece.fruit.RogiaBody;

/** Il corpo di Smoker: i colpi e le fiamme passano nel fumo. */
public final class MokuBody {
    private MokuBody() {}

    public static void register(IEventBus gameBus) {
        var body = new RogiaBody(DevilFruit.MOKU, MokuFx.BODY, source -> source.is(DamageTypes.LAVA), source -> source.is(Heat.DAMAGE));
        body.register(gameBus);
        gameBus.addListener((PlayerTickEvent.Post event) -> {
            Player smoke = event.getEntity();
            if (smoke.isOnFire() && !smoke.isInLava() && body.isMadeOfIt(smoke)) smoke.clearFire();
        });
    }
}
