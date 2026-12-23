package crazypiece.dev;

import crazypiece.fruit.mera.MeraMoves;
import crazypiece.level.Reserve;
import crazypiece.move.Aim;
import crazypiece.move.Move;
import crazypiece.move.Moves;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Una mossa che non viene da un frutto: chi tiene un bastone in mano può scattare in avanti, spendendo Vigore. */
final class TrialMove extends Move.Quick {
    static final TrialMove DASH = new TrialMove();

    private TrialMove() {
        super("trial_dash", 40);
    }

    static void register() {
        Moves.addSource(owner -> owner.getMainHandItem().is(Items.STICK) ? List.of(DASH) : List.of());
        // Un mob con la verga di blaze lancia le mosse di Ace: serve a provare chi non è un giocatore.
        Moves.addSource(owner -> owner instanceof Mob && owner.getMainHandItem().is(Items.BLAZE_ROD) ? MeraMoves.ALL : List.of());
    }

    @Override
    protected void cast(LivingEntity caster) {
        if (!Reserve.VIGOR.spend(caster, 30)) return;
        Vec3 look = Aim.look(caster);
        caster.setDeltaMovement(look.x * 1.5, 0.3, look.z * 1.5);
        caster.hurtMarked = true;
    }
}
