package crazypiece.bounty;

import com.mojang.authlib.GameProfile;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.ExtraCodecs;

/**
 * Un ricercato.
 *
 * @param profile nome e volto, che servono anche quando è uscito dal gioco
 * @param mayName vero se può scegliere l'epiteto: succede quando la taglia nasce o sale
 * @param amount  quanto è ricercato. Non scende mai
 * @param paid    quanto di quella cifra è già stato pagato a qualcuno
 */
public record Wanted(GameProfile profile, String epithet, boolean mayName, long amount, long paid, Issuer issuer) {
    /** Sotto questa somma la minaccia si accumula in silenzio. */
    public static final long FIRST_POSTER = 1_000_000;
    static final Codec<Wanted> CODEC = RecordCodecBuilder.create(wanted -> wanted.group(
            ExtraCodecs.GAME_PROFILE.fieldOf("profile").forGetter(Wanted::profile),
            Codec.STRING.optionalFieldOf("epithet", "").forGetter(Wanted::epithet),
            Codec.BOOL.optionalFieldOf("may_name", false).forGetter(Wanted::mayName),
            Codec.LONG.fieldOf("amount").forGetter(Wanted::amount),
            Codec.LONG.optionalFieldOf("paid", 0L).forGetter(Wanted::paid),
            Issuer.CODEC.optionalFieldOf("issuer", Issuer.WORLD_GOVERNMENT).forGetter(Wanted::issuer)).apply(wanted, Wanted::new));

    public Wanted {
        if (amount < 0 || paid < 0 || paid > amount) throw new IllegalArgumentException("Not a bounty: " + paid + " of " + amount);
    }

    public boolean isPosted() {
        return amount >= FIRST_POSTER;
    }

    /** Quanto paga l'ufficio a chi lo prende adesso. */
    public long owed() {
        return isPosted() ? amount - paid : 0;
    }

    Wanted raise(long by) {
        long total = by > Long.MAX_VALUE - amount ? Long.MAX_VALUE : amount + by;
        return new Wanted(profile, epithet, total >= FIRST_POSTER, total, paid, issuer);
    }

    Wanted settle() {
        return new Wanted(profile, epithet, mayName, amount, amount, issuer);
    }

    Wanted named(String chosen) {
        return new Wanted(profile, chosen, false, amount, paid, issuer);
    }
}
