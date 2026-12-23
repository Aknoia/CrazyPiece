package crazypiece.fruit.suna;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import crazypiece.fruit.DevilFruit;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.world.entity.LivingEntity;
import crazypiece.fruit.RogiaBody;

/** Il corpo di Crocodile: i colpi passano nella sabbia finché è asciutta. L'acqua lo rende di carne, e anche il sangue. */
public final class SunaBody {
    private SunaBody() {}

    public static void register(IEventBus gameBus) {
        Thirst.register(gameBus);
        new RogiaBody(DevilFruit.SUNA, SunaFx.BODY, SunaBody::isBloody, source -> source.is(DamageTypes.CACTUS), Thirst::isWet).register(gameBus);
    }

    /** Il sangue bagna la sabbia, capitolo 204: chi è ridotto male lo colpisce a mani nude. */
    private static boolean isBloody(DamageSource source) {
        return source.getDirectEntity() instanceof LivingEntity attacker && attacker.getHealth() < attacker.getMaxHealth() / 2
                && attacker.getMainHandItem().isEmpty();
    }
}
