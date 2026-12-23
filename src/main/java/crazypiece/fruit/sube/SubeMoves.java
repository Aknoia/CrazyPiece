package crazypiece.fruit.sube;

import crazypiece.combat.Blows;
import crazypiece.CrazyPiece;
import net.minecraft.world.damagesource.DamageType;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import net.minecraft.world.entity.LivingEntity;
import crazypiece.move.Move;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;

import java.util.List;

/** L'unica mossa del Sube Sube no Mi: il manga ne mostra una. Tutto il resto è il corpo. La ricerca è in docs/frutti/sube.md. */
public final class SubeMoves {
    static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("sube_slide"));

    public static final List<Move> ALL = List.of(new SubeSpur());

    private SubeMoves() {}

    /** Capitolo 100: Alvida si toglie i sandali e scende. Non ha freni: anche dopo aver smesso scivola ancora un secondo. */
    private static final class SubeSpur extends Move.Quick {
        private SubeSpur() {
            super("sube_spur", 60);
        }

        @Override
        protected void cast(LivingEntity caster) {
            if (Forms.of(caster) == Form.SUBE_SLIDE) {
                Forms.set(caster, Form.SUBE_COAST);
            } else if (SubeSlide.isBarefoot(caster)) {
                Blows.onGround(caster, SubeFx.SUBE_SPUR, 1);
                SubeSlide.start(caster);
            } else {
                Blows.tell(caster, "sube.needs_bare_feet");
            }
        }
    }
}
