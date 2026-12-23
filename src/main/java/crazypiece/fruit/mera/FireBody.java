package crazypiece.fruit.mera;

import crazypiece.fruit.DevilFruit;
import crazypiece.fruit.RogiaBody;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Il corpo di fuoco: le fiamme non lo bruciano, e la lava, che è magma, vince sul fuoco. */
public final class FireBody {
    private FireBody() {}

    public static void register(IEventBus gameBus) {
        var body = new RogiaBody(DevilFruit.MERA, MeraFx.FIRE_BODY, source -> source.is(DamageTypes.LAVA),
                source -> source.is(DamageTypeTags.IS_FIRE) || source.is(MeraFire.DAMAGE));
        body.register(gameBus);
        gameBus.addListener((PlayerTickEvent.Post event) -> {
            if (event.getEntity().isOnFire() && !event.getEntity().isInLava() && body.isMadeOfIt(event.getEntity())) {
                event.getEntity().clearFire();
            }
        });
    }
}
