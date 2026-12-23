package crazypiece.fruit.yuki;

import net.minecraft.tags.DamageTypeTags;
import crazypiece.fruit.DevilFruit;
import crazypiece.combat.Focus;
import crazypiece.combat.Heat;
import net.neoforged.bus.api.IEventBus;
import crazypiece.fruit.RogiaBody;

/** Il corpo di Monet: i colpi passano nella neve, il calore la ferisce. */
public final class YukiBody {
    private YukiBody() {}

    public static void register(IEventBus gameBus) {
        new RogiaBody(DevilFruit.YUKI, YukiFx.BODY, source -> source.is(Heat.DAMAGE), source -> source.is(DamageTypeTags.IS_FREEZING)).register(gameBus);
        Focus.needs(gameBus, YukiMoves.SNOW_EMBRACE);
    }
}
