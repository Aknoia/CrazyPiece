package crazypiece.bounty;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;

import java.util.UUID;

/**
 * Una cattura riuscita, da riscuotere all'ufficio.
 *
 * @param number unico nel mondo, non si riusa: il portafoglio di chi riscuote se lo segna
 * @param amount quanto spetta a questo cacciatore
 * @param bounty quanto valeva in tutto il ricercato
 */
record Claim(long number, UUID hunter, long amount, long bounty, Issuer issuer) {
    static final Codec<Claim> CODEC = RecordCodecBuilder.create(claim -> claim.group(
            Codec.LONG.fieldOf("number").forGetter(Claim::number),
            UUIDUtil.CODEC.fieldOf("hunter").forGetter(Claim::hunter),
            Codec.LONG.fieldOf("amount").forGetter(Claim::amount),
            Codec.LONG.fieldOf("bounty").forGetter(Claim::bounty),
            Issuer.CODEC.optionalFieldOf("issuer", Issuer.WORLD_GOVERNMENT).forGetter(Claim::issuer)).apply(claim, Claim::new));
}
