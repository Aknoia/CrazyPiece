package crazypiece.combat;

import crazypiece.CrazyPiece;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;

/** Che ferita fa un colpo. Ne ha sempre una sola: è ciò a cui un corpo resiste o no. */
public enum Wound {
    BLUNT,
    CUT,
    PIERCE,
    SHOT,
    BLAST,
    /** Fuoco, fulmine, ghiaccio, magia, fame. */
    OTHER;

    /** I danni che schiacciano. Quelli in mischia dipendono anche da chi colpisce e con che cosa. */
    private static final TagKey<DamageType> BLUNT_DAMAGE = TagKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("blunt"));
    private static final TagKey<DamageType> CUT_DAMAGE = TagKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("cut"));
    private static final TagKey<DamageType> PIERCE_DAMAGE = TagKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("pierce"));
    private static final TagKey<Item> CUTTING = TagKey.create(Registries.ITEM, CrazyPiece.id("cutting"));
    private static final TagKey<Item> PIERCING = TagKey.create(Registries.ITEM, CrazyPiece.id("piercing"));
    /** Chi a mani nude usa denti, corna o artigli. */
    private static final TagKey<EntityType<?>> CLAWED = TagKey.create(Registries.ENTITY_TYPE, CrazyPiece.id("clawed"));

    public static Wound of(DamageSource source) {
        if (source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.IS_LIGHTNING) || source.is(DamageTypeTags.IS_FREEZING)) return OTHER;
        if (source.is(DamageTypeTags.IS_EXPLOSION)) return BLAST;
        if (source.is(DamageTypeTags.IS_PROJECTILE)) return SHOT;
        if (source.is(CUT_DAMAGE)) return CUT;
        if (source.is(PIERCE_DAMAGE)) return PIERCE;
        if (!source.is(BLUNT_DAMAGE)) return OTHER;
        if (source.is(Hits.BODY_BLOW) || !(source.getEntity() instanceof LivingEntity attacker)) return BLUNT;
        ItemStack weapon = attacker.getMainHandItem();
        if (weapon.is(PIERCING)) return PIERCE;
        boolean sharp = weapon.is(CUTTING) || attacker.getType().is(CLAWED) || weapon.isEmpty() && BodyTrait.SHARP_HANDED.isOf(attacker);
        return sharp ? CUT : BLUNT;
    }

    /** Vero se quest'arma lascia una ferita aperta. */
    public static boolean isBladed(ItemStack weapon) {
        return weapon.is(CUTTING) || weapon.is(PIERCING);
    }
}
