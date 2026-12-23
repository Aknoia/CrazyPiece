package crazypiece.move;

import crazypiece.data.SavedData;
import crazypiece.fx.Fx;
import crazypiece.fx.FxPhase;
import crazypiece.fx.FxSlot;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.Nullable;

/** La mossa che qualcuno sta usando: una alla volta. Esiste solo sul server e non si salva. */
public final class MoveUse {
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<MoveUse>> TYPE =
            SavedData.registerTransient("move_use", MoveUse::new);

    /** Il tasto è giù ma la mossa non è ancora partita: succede durante la ricarica. */
    private @Nullable Move waiting;
    private @Nullable Move current;
    private int age;

    private MoveUse() {}

    static void register(IEventBus gameBus) {
        gameBus.addListener((EntityTickEvent.Post event) -> {
            if (event.getEntity() instanceof LivingEntity owner && !owner.level().isClientSide) {
                owner.getExistingData(TYPE).ifPresent(use -> use.tick(owner));
            }
        });
    }

    public static void press(LivingEntity owner, Move move) {
        MoveUse use = owner.getData(TYPE);
        use.waiting = move;
        use.startWaiting(owner);
    }

    public static void release(LivingEntity owner) {
        MoveUse use = owner.getExistingData(TYPE).orElse(null);
        if (use == null) return;
        use.waiting = null;
        Move move = use.current;
        if (move == null) return;
        float charge = Math.min((float) use.age / move.windup(), 1);
        use.finish(owner);
        if (move instanceof Move.Charged charged && Moves.canUse(owner, move)) charged.cast(owner, charge);
    }

    /** Vero se qualcuno è impegnato in una mossa. */
    public static boolean isBusy(LivingEntity owner) {
        return owner.getExistingData(TYPE).map(use -> use.current != null).orElse(false);
    }

    public static boolean isUsing(LivingEntity owner, Move move) {
        return owner.getExistingData(TYPE).map(use -> use.current == move).orElse(false);
    }

    /** Spezza la mossa in corso, che va comunque in ricarica. */
    public static void interrupt(LivingEntity owner) {
        owner.getExistingData(TYPE).ifPresent(use -> {
            use.waiting = null;
            if (use.current != null) use.finish(owner);
        });
    }

    private void startWaiting(LivingEntity owner) {
        Move move = waiting;
        if (move == null || current != null || !Moves.canUse(owner, move) || Cooldowns.left(owner, move) > 0) return;
        waiting = null;
        current = move;
        age = 0;
        if (move instanceof Move.Quick quick) {
            quick.cast(owner);
            finish(owner);
        } else if (move.holdCue() != null) {
            Fx.hold(owner, FxSlot.MOVE, move.holdCue(), FxPhase.WINDUP, 1);
        }
    }

    private void tick(LivingEntity owner) {
        if (current == null) {
            startWaiting(owner);
            return;
        }
        if (!Moves.canUse(owner, current)) {
            finish(owner);
            return;
        }
        age++;
        if (age == current.windup()) {
            Fx.hold(owner, FxSlot.MOVE, current.holdCue(), FxPhase.LOOP, 1);
        }
        if (current instanceof Move.Sustained sustained && age >= sustained.windup()) {
            int tick = age - sustained.windup();
            if (tick < sustained.maxTicks()) sustained.sustain(owner, tick);
            else finish(owner);
        }
    }

    private void finish(LivingEntity owner) {
        Fx.release(owner, FxSlot.MOVE);
        Cooldowns.start(owner, current);
        current = null;
    }
}
