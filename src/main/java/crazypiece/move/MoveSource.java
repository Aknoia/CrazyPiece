package crazypiece.move;

import net.minecraft.world.entity.LivingEntity;

import java.util.List;

/**
 * Un sistema che dà mosse: il frutto, uno stile, l'Ambizione. Le calcola ogni volta dal proprio stato, così chi perde un
 * potere ne perde anche le mosse. Deve rispondere allo stesso modo su server e client, quindi usa solo dati sincronizzati.
 */
public interface MoveSource {
    List<Move> movesOf(LivingEntity owner);

    /** Vero se le mosse si conoscono ma adesso non funzionano, come un frutto nell'acqua. */
    default boolean isBlocked(LivingEntity owner) {
        return false;
    }
}
