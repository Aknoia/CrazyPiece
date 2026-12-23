package crazypiece.combat;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

import java.util.Map;

/**
 * Chi ha sconfitto qualcuno e con quale parte del danno, da 0 a 1. Una volta sola per sconfitta.
 *
 * @param shares solo chi è nel gioco adesso: la parte di chi è uscito manca, quindi la somma può essere meno di 1
 * @param alive  vero se è stato arrestato invece di morire
 */
public record Defeat(LivingEntity loser, DamageSource last, Map<ServerPlayer, Float> shares, boolean alive) {
    public Defeat {
        shares = Map.copyOf(shares);
    }
}