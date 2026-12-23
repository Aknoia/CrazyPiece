package crazypiece.people;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** La palla di un fucile. È un proiettile vero, quindi la gomma la rimanda e i corpi di fuoco o fulmine la lasciano passare. */
public final class Bullet extends ThrowableItemProjectile {
    private static final float DAMAGE = 4;

    Bullet(EntityType<? extends Bullet> type, Level level) {
        super(type, level);
    }

    Bullet(Level level, LivingEntity shooter) {
        super(People.BULLET.get(), shooter, level);
    }

    @Override
    protected Item getDefaultItem() {
        return Items.IRON_NUGGET;
    }

    @Override
    protected double getDefaultGravity() {
        return 0.01;
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        hit.getEntity().hurt(damageSources().mobProjectile(this, getOwner() instanceof LivingEntity shooter ? shooter : null), DAMAGE);
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (!level().isClientSide) discard();
    }
}
