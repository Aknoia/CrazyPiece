package crazypiece.fruit;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import crazypiece.fruit.bane.BaneMoves;
import crazypiece.fruit.bomu.BomuFx;
import crazypiece.CrazyPiece;
import crazypiece.fruit.doku.DokuBody;
import crazypiece.fruit.doku.DokuFx;
import crazypiece.fx.FxCue;
import crazypiece.fruit.gasu.GasuFx;
import crazypiece.fruit.gomu.Gears;
import crazypiece.fruit.gomu.GomuFx;
import crazypiece.fruit.goro.GoroFx;
import net.minecraft.core.Holder;
import crazypiece.fruit.kira.KiraBody;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import crazypiece.fruit.sube.SubeSlide;

import java.util.List;

/** Un corpo diverso dal solito, finché dura. Chi è in quale forma lo sa {@link Forms}. */
public enum Form {
    NONE(null, 0),
    /** Enel, 200 milioni di volt: un gigante fatto solo di fulmine. */
    AMARU(GoroFx.AMARU, 400, boost(Attributes.SCALE, 1.4, Operation.ADD_VALUE),
            boost(Attributes.MOVEMENT_SPEED, -0.25, Operation.ADD_MULTIPLIED_BASE),
            boost(Attributes.STEP_HEIGHT, 1, Operation.ADD_VALUE),
            boost(Attributes.KNOCKBACK_RESISTANCE, 1, Operation.ADD_VALUE)),
    /** Rufy: il sangue corre più veloce, capitolo 387. */
    GEAR_SECOND(GomuFx.GEAR_SECOND_AURA, 1200, Gears.SECOND, boost(Attributes.MOVEMENT_SPEED, 0.5, Operation.ADD_MULTIPLIED_BASE),
            boost(Attributes.JUMP_STRENGTH, 0.12, Operation.ADD_VALUE),
            boost(Attributes.ATTACK_SPEED, 0.5, Operation.ADD_MULTIPLIED_BASE)),
    /** Rufy, Boundman: muscoli gonfi e induriti, capitolo 784. */
    GEAR_FOURTH(GomuFx.GEAR_FOURTH_AURA, 600, Gears.FOURTH, boost(Attributes.SCALE, 0.35, Operation.ADD_VALUE),
            boost(Attributes.MOVEMENT_SPEED, 0.35, Operation.ADD_MULTIPLIED_BASE),
            boost(Attributes.JUMP_STRENGTH, 0.4, Operation.ADD_VALUE),
            boost(Attributes.STEP_HEIGHT, 0.5, Operation.ADD_VALUE),
            boost(Attributes.KNOCKBACK_RESISTANCE, 0.6, Operation.ADD_VALUE)),
    /** Rufy dopo il Gear 3: per un po' è piccolo e debole. */
    SHRUNK(null, 100, boost(Attributes.SCALE, -0.5, Operation.ADD_VALUE),
            boost(Attributes.MOVEMENT_SPEED, -0.2, Operation.ADD_MULTIPLIED_BASE),
            boost(Attributes.ATTACK_DAMAGE, -0.5, Operation.ADD_MULTIPLIED_TOTAL)),
    /** Lucci, metà uomo e metà leopardo, capitolo 349. */
    LEOPARD_HYBRID(null, Integer.MAX_VALUE, boost(Attributes.SCALE, 0.35, Operation.ADD_VALUE),
            boost(Attributes.MAX_HEALTH, 8, Operation.ADD_VALUE),
            boost(Attributes.ATTACK_DAMAGE, 4, Operation.ADD_VALUE),
            boost(Attributes.MOVEMENT_SPEED, 0.25, Operation.ADD_MULTIPLIED_BASE),
            boost(Attributes.STEP_HEIGHT, 0.4, Operation.ADD_VALUE)),
    /** Lucci a quattro zampe. Il corpo è basso: la metà di un uomo, così passa in un blocco. */
    LEOPARD_BEAST(null, Integer.MAX_VALUE, boost(Attributes.SCALE, -0.5, Operation.ADD_VALUE),
            boost(Attributes.MOVEMENT_SPEED, 0.9, Operation.ADD_MULTIPLIED_BASE),
            boost(Attributes.JUMP_STRENGTH, 0.14, Operation.ADD_VALUE),
            boost(Attributes.STEP_HEIGHT, 0.5, Operation.ADD_VALUE)),
    /** Lucci, ibrido con i muscoli compressi: più piccolo e svelto, meno robusto. */
    LEOPARD_SLIM(null, Integer.MAX_VALUE, boost(Attributes.SCALE, 0.12, Operation.ADD_VALUE),
            boost(Attributes.MAX_HEALTH, 2, Operation.ADD_VALUE),
            boost(Attributes.ATTACK_DAMAGE, 1, Operation.ADD_VALUE),
            boost(Attributes.MOVEMENT_SPEED, 0.6, Operation.ADD_MULTIPLIED_BASE),
            boost(Attributes.ATTACK_SPEED, 0.6, Operation.ADD_MULTIPLIED_BASE),
            boost(Attributes.JUMP_STRENGTH, 0.1, Operation.ADD_VALUE),
            boost(Attributes.STEP_HEIGHT, 0.4, Operation.ADD_VALUE)),
    /** Alvida senza attrito, capitolo 100: come si muove lo decide {@link SubeSlide}. */
    SUBE_SLIDE(null, Integer.MAX_VALUE, SubeSlide.LIFE, boost(Attributes.STEP_HEIGHT, 0.5, Operation.ADD_VALUE)),
    /** Ha smesso, ma non ha freni. */
    SUBE_COAST(null, 20, SubeSlide.LIFE, boost(Attributes.STEP_HEIGHT, 0.5, Operation.ADD_VALUE)),
    /** Jozu di diamante, capitolo 553. */
    KIRA_DIAMOND(null, Integer.MAX_VALUE, KiraBody.LIFE, boost(Attributes.MOVEMENT_SPEED, -0.33, Operation.ADD_MULTIPLIED_TOTAL),
            boost(Attributes.KNOCKBACK_RESISTANCE, 1, Operation.ADD_VALUE)),
    /** Miss Doublefinger con i muscoli gonfi, capitolo 192. */
    TOGE_DOPED(null, 300, boost(Attributes.ATTACK_DAMAGE, 4, Operation.ADD_VALUE),
            boost(Attributes.ATTACK_KNOCKBACK, 1, Operation.ADD_VALUE)),
    /** Mr. 5 con le mani cariche: ogni pugno e ogni colpo di spada scoppia. */
    BOMU_FISTS(BomuFx.BLAST_FISTS, 240, boost(Attributes.ATTACK_DAMAGE, 2, Operation.ADD_VALUE)),
    /** Bellamy con il braccio a molla già carico, capitolo 707. */
    BANE_LOADED(null, 60, BaneMoves.LOADED_FIST),
    /** Miss Valentine da un chilo e da diecimila, capitolo 112. */
    KIRO_LIGHT(null, 160),
    KIRO_HEAVY(null, 200),
    /** Buggy ricomposto a macchinina, capitolo 100. */
    BARA_CAR(null, Integer.MAX_VALUE, boost(Attributes.MOVEMENT_SPEED, 1.4, Operation.ADD_MULTIPLIED_BASE),
            boost(Attributes.SCALE, -0.45, Operation.ADD_VALUE)),
    /** Caesar con la lama di gas acceso, capitolo 681. */
    GASU_SWORD(GasuFx.BLUE_SWORD, 160, boost(Attributes.ATTACK_DAMAGE, 6, Operation.ADD_VALUE),
            boost(Attributes.ENTITY_INTERACTION_RANGE, 1, Operation.ADD_VALUE)),
    /** Smoker fatto tutto di fumo mentre si lancia, capitolo 559: il corpo non si vede. */
    MOKU_CLOUD(null, 40),
    /** Galdino nell'armatura da pugile, capitolo 125. Il fuoco la scioglie. */
    DORU_CHAMPION(null, 400, boost(Attributes.ARMOR, 14, Operation.ADD_VALUE),
            boost(Attributes.ATTACK_DAMAGE, 6, Operation.ADD_VALUE),
            boost(Attributes.SCALE, 0.2, Operation.ADD_VALUE),
            boost(Attributes.MOVEMENT_SPEED, -0.1, Operation.ADD_MULTIPLIED_BASE),
            boost(Attributes.KNOCKBACK_RESISTANCE, 0.6, Operation.ADD_VALUE)),
    /** Magellan dentro il Venom Demon, capitolo 547. Dopo sta male. */
    DOKU_DEMON(DokuFx.DEMON, 400, DokuBody.DEMON, boost(Attributes.ATTACK_DAMAGE, 11, Operation.ADD_VALUE),
            boost(Attributes.ENTITY_INTERACTION_RANGE, 2.5, Operation.ADD_VALUE),
            boost(Attributes.KNOCKBACK_RESISTANCE, 0.8, Operation.ADD_VALUE),
            boost(Attributes.MOVEMENT_SPEED, -0.1, Operation.ADD_MULTIPLIED_BASE));

    /** Ciò che una forma chiede a chi la usa. */
    public interface Life {
        Life FREE = (owner, age) -> true;

        /** @return falso quando la forma deve finire */
        boolean goesOn(LivingEntity owner, int age);

        /** Il conto da pagare alla fine, comunque finisca. */
        default void end(LivingEntity owner) {}
    }

    record Boost(Holder<Attribute> attribute, AttributeModifier change) {}

    final @Nullable FxCue aura;
    final int ticks;
    final Life life;
    final List<Boost> boosts;

    /** @param ticks quanto dura al massimo */
    Form(@Nullable FxCue aura, int ticks, Boost... boosts) {
        this(aura, ticks, Life.FREE, boosts);
    }

    Form(@Nullable FxCue aura, int ticks, Life life, Boost... boosts) {
        this.aura = aura;
        this.ticks = ticks;
        this.life = life;
        this.boosts = List.of(boosts);
    }

    /** Il corpo intero diventa un altro: ciò che indossa non si vede, ma protegge ancora. */
    public boolean hidesArmor() {
        return switch (this) {
            case AMARU, GEAR_FOURTH, LEOPARD_HYBRID, LEOPARD_BEAST, LEOPARD_SLIM, KIRA_DIAMOND, BARA_CAR, DORU_CHAMPION, DOKU_DEMON -> true;
            default -> false;
        };
    }

    /** Una forma alla volta, quindi tutte possono usare lo stesso nome. */
    private static Boost boost(Holder<Attribute> attribute, double amount, Operation operation) {
        return new Boost(attribute, new AttributeModifier(CrazyPiece.id("form"), amount, operation));
    }
}
