package crazypiece.fruit.bane;

import crazypiece.fruit.DevilFruit;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import crazypiece.combat.PerBody;
import crazypiece.fruit.Toughness;

import java.util.Map;

/** Le gambe a molla assorbono ogni caduta. In volo invece è scoperto: Rufy lo ferma così al 232. */
public final class BaneBody {
    private static final float CAUGHT = 2;
    private static final int COMPRESSED = 40;
    private static final Map<LivingEntity, Integer> LANDED = PerBody.map();

    private BaneBody() {}

    public static void register(IEventBus gameBus) {
        gameBus.addListener((LivingFallEvent event) -> {
            if (!Toughness.has(event.getEntity(), DevilFruit.BANE)) return;
            event.setDamageMultiplier(0);
            if (event.getDistance() > 3) LANDED.put(event.getEntity(), event.getEntity().tickCount);
        });
        gameBus.addListener((LivingIncomingDamageEvent event) -> {
            if (event.getSource().getDirectEntity() == null || !BaneFlight.knockDown(event.getEntity())) return;
            event.setAmount(event.getAmount() * CAUGHT);
        });
    }

    /** Appena atterrato da in alto le molle sono già mezze chiuse. */
    static boolean isCompressed(LivingEntity caster) {
        Integer landed = LANDED.get(caster);
        return landed != null && caster.tickCount - landed < COMPRESSED;
    }
}
