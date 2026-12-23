package crazypiece.fruit.ope;

import crazypiece.CrazyPiece;
import crazypiece.combat.Hits;
import crazypiece.combat.Ongoing;
import crazypiece.data.SavedData;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Ciò che manca a un corpo operato da Law: è vivo e intero, ma a pezzi. Senza braccia non si colpisce, senza gambe non si
 * cammina. Lo sa chiunque veda quel corpo e non si salva.
 */
public final class Operated {
    public enum Part { ARMS, LEGS, HEART }

    /** Un bit per parte. */
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> TYPE =
            SavedData.registerVisible("operated", () -> 0, ByteBufCodecs.VAR_INT.cast());
    /** Quando torna ogni parte. Un taglio nuovo allunga quello vecchio. */
    private static final Map<LivingEntity, Map<Part, Long>> BACK_AT = new WeakHashMap<>();
    private static final AttributeModifier NO_LEGS = new AttributeModifier(CrazyPiece.id("no_legs"), -1, Operation.ADD_MULTIPLIED_TOTAL);

    private Operated() {}

    static void register(IEventBus gameBus) {
        stop(gameBus, AttackEntityEvent.class);
        stop(gameBus, PlayerInteractEvent.EntityInteract.class);
        stop(gameBus, PlayerInteractEvent.EntityInteractSpecific.class);
        stop(gameBus, PlayerInteractEvent.RightClickItem.class);
        stop(gameBus, PlayerInteractEvent.RightClickBlock.class);
        stop(gameBus, PlayerInteractEvent.LeftClickBlock.class);
        // Un mob non passa dagli eventi del giocatore, e una mossa di gomma o di artigli è pur sempre un braccio.
        gameBus.addListener((LivingIncomingDamageEvent event) -> {
            if (Hits.isMelee(event.getSource()) && lacks(event.getSource().getEntity(), Part.ARMS)) event.setCanceled(true);
        });
    }

    private static <E extends PlayerEvent & ICancellableEvent> void stop(IEventBus gameBus, Class<E> action) {
        gameBus.addListener(action, event -> {
            if (lacks(event.getEntity(), Part.ARMS)) event.setCanceled(true);
        });
    }

    public static boolean lacks(Entity body, Part part) {
        return (body.getExistingData(TYPE).orElse(0) & 1 << part.ordinal()) != 0;
    }

    /** I boss non si smontano: sarebbe la fine dello scontro. */
    static boolean canBe(LivingEntity victim) {
        return !victim.getType().is(Tags.EntityTypes.BOSSES);
    }

    static void take(LivingEntity victim, Part part, int ticks) {
        long now = victim.level().getGameTime();
        var backAt = BACK_AT.computeIfAbsent(victim, body -> new EnumMap<>(Part.class));
        backAt.merge(part, now + ticks, Math::max);
        if (lacks(victim, part)) return;
        set(victim, part, true);
        victim.stopUsingItem();
        Ongoing.start(age -> {
            if (!lacks(victim, part)) return true;
            if (part == Part.ARMS) victim.stopUsingItem();
            if (part == Part.LEGS && victim instanceof Mob mob) mob.getNavigation().stop();
            if (victim.isAlive() && victim.level().getGameTime() < backAt.getOrDefault(part, 0L)) return false;
            giveBack(victim, part);
            return true;
        });
    }

    static void giveBack(LivingEntity victim, Part part) {
        var backAt = BACK_AT.get(victim);
        if (backAt != null) backAt.remove(part);
        if (lacks(victim, part)) set(victim, part, false);
    }

    private static void set(LivingEntity victim, Part part, boolean gone) {
        int bit = 1 << part.ordinal(), before = victim.getExistingData(TYPE).orElse(0);
        victim.setData(TYPE, gone ? before | bit : before & ~bit);
        if (part != Part.LEGS) return;
        for (var attribute : List.of(Attributes.MOVEMENT_SPEED, Attributes.JUMP_STRENGTH)) {
            var steps = victim.getAttribute(attribute);
            if (steps == null) continue;
            if (gone) steps.addOrUpdateTransientModifier(NO_LEGS);
            else steps.removeModifier(NO_LEGS);
        }
    }
}
