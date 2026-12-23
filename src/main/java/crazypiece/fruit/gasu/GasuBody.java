package crazypiece.fruit.gasu;

import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import crazypiece.fruit.DevilFruit;
import net.minecraft.world.entity.Entity;
import crazypiece.combat.Focus;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.combat.Heat;
import net.neoforged.bus.api.IEventBus;
import crazypiece.fruit.RogiaBody;

/** Il corpo di Caesar: i colpi lo attraversano, il fuoco no, e brucia anche lui. */
public final class GasuBody {
    private GasuBody() {}

    public static void register(IEventBus gameBus) {
        new RogiaBody(DevilFruit.GASU, GasuFx.BODY, source -> source.is(Heat.DAMAGE), source -> source.is(GasuMoves.GAS)).register(gameBus);
        // Togliere l'aria chiede concentrazione: Brownbeard lo colpisce e l'aria torna, capitolo 674.
        Focus.needs(gameBus, GasuMoves.KARAKUNI);
        gameBus.addListener((AttackEntityEvent event) -> {
            if (event.getEntity().level().isClientSide || Forms.of(event.getEntity()) != Form.GASU_SWORD) return;
            Entity victim = event.getTarget();
            victim.igniteForSeconds(4);
            GasuMoves.flame(event.getEntity(), victim.getBoundingBox());
        });
    }
}
