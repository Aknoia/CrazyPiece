package crazypiece.haki;

import crazypiece.move.Move;
import crazypiece.move.MoveSource;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.List;

/** Le tecniche dell'Ambizione, che si aggiungono a quelle del frutto. */
final class HakiMoves implements MoveSource {
    static final Move HAOSHOKU = new Haoshoku();

    private static final Move KENBUNSHOKU = new Switch("kenbunshoku", HakiType.OBSERVATION);
    private static final Move KOKA = new Switch("busoshoku_koka", HakiType.ARMAMENT);
    private static final Move RYUO = new Ryuo();
    private static final Move NAIBU_HAKAI = new NaibuHakai();
    private static final Move KING_COAT = new Switch("haoshoku_coat", HakiType.CONQUEROR);

    @Override
    public List<Move> movesOf(LivingEntity owner) {
        var moves = new ArrayList<Move>();
        if (Haki.knows(owner, HakiType.OBSERVATION)) moves.add(KENBUNSHOKU);
        if (Haki.knows(owner, HakiType.ARMAMENT)) moves.add(KOKA);
        if (HakiForm.EMISSION.isKnown(owner)) moves.add(RYUO);
        if (HakiForm.INTERNAL_DESTRUCTION.isKnown(owner)) moves.add(NAIBU_HAKAI);
        if (Haki.knows(owner, HakiType.CONQUEROR)) moves.add(HAOSHOKU);
        if (HakiForm.CONQUEROR_COAT.isKnown(owner)) moves.add(KING_COAT);
        return moves;
    }

    @Override
    public boolean isBlocked(LivingEntity owner) {
        return Haki.exhaustedTicks(owner) > 0;
    }

    /** Accende e spegne un tipo di Ambizione. */
    private static final class Switch extends Move.Quick {
        private final HakiType type;

        private Switch(String name, HakiType type) {
            super(name, 10);
            this.type = type;
        }

        @Override
        protected void cast(LivingEntity caster) {
            Haki.toggle(caster, type);
        }
    }

    private static final class Ryuo extends Move.Charged {
        private static final double COST = 15;

        private Ryuo() {
            super("ryuo", 60, HakiFx.EMISSION_CHARGE, 15);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            if (Haki.pay(caster, COST)) Armament.emit(caster, charge);
        }
    }

    /** Accende e spegne la distruzione interna, che esiste solo sopra l'Armatura. */
    private static final class NaibuHakai extends Move.Quick {
        private NaibuHakai() {
            super("naibu_hakai", 10);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Haki.toggleInternal(caster);
        }
    }
    private static final class Haoshoku extends Move.Charged {
        private Haoshoku() {
            super("haoshoku", 200, HakiFx.CONQUEROR_CHARGE, 25);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            Conqueror.burst(caster, charge);
        }
    }
}
