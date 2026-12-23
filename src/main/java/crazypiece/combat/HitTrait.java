package crazypiece.combat;

import crazypiece.CrazyPiece;
import crazypiece.haki.Haki;
import crazypiece.haki.HakiType;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;

/**
 * Ciò che un colpo porta con sé e che un corpo da Rogia non può ignorare. Un tipo di danno o un'arma lo dichiarano con il
 * tag {@code crazypiece:haki} o {@code crazypiece:seastone}.
 */
public enum HitTrait {
    HAKI("haki"),
    SEASTONE("seastone");

    private final TagKey<DamageType> damage;
    private final TagKey<Item> weapons;

    HitTrait(String name) {
        damage = TagKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id(name));
        weapons = TagKey.create(Registries.ITEM, CrazyPiece.id(name));
    }

    /** Vero se il danno tocca un corpo fatto di fuoco, fumo, fulmine. */
    public static boolean reachesRogia(DamageSource source) {
        for (HitTrait trait : values()) {
            if (trait.touches(source)) return true;
        }
        return false;
    }

    /** Vero se il colpo lo porta, nel tipo di danno o nell'arma. */
    public boolean touches(DamageSource source) {
        return isIn(source) || Hits.isMelee(source) && isCarriedBy((LivingEntity) source.getEntity());
    }

    /** Vero se è il tipo di danno a portarlo. */
    public boolean isIn(DamageSource source) {
        return source.is(damage);
    }

    /** In mischia conta l'arma, e per l'Ambizione anche il rivestimento. Un arco non li trasmette alla freccia. */
    private boolean isCarriedBy(LivingEntity attacker) {
        return attacker.getMainHandItem().is(weapons) || this == HAKI && Haki.isActive(attacker, HakiType.ARMAMENT);
    }
}
