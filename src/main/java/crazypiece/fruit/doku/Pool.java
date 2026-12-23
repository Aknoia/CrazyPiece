package crazypiece.fruit.doku;

import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import crazypiece.combat.Blows;
import crazypiece.combat.Borrowed;
import crazypiece.combat.Heat;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import crazypiece.combat.Zone;

/** Una pozza di veleno. Ferisce chiunque la pesti, amici compresi. Non cambia i blocchi: è una macchia disegnata sopra. */
final class Pool extends Zone {
    /** Quante altre macchie può generare una macchia rossa: sotto la prima, poi basta. */
    private static final int SPREADS = 3;
    private static final int SPREADS_AFTER = 20;

    private final Venom.Kind kind;
    private int left;

    Pool(LivingEntity owner, Vec3 ground, double radius, Venom.Kind kind, boolean spreads) {
        super(owner, ground.add(0, 0.05, 0), radius, kind == Venom.Kind.RED ? 120 : 200, kind == Venom.Kind.RED ? DokuFx.RED_POOL : DokuFx.POOL);
        this.kind = kind;
        this.left = spreads ? SPREADS : 0;
    }

    /** Sul terreno sotto quel punto, se è vicino. */
    static void spill(LivingEntity owner, Vec3 near, double radius, Venom.Kind kind, boolean spreads) {
        BlockPos ground = Borrowed.ground(owner, BlockPos.containing(near));
        if (owner.level().getBlockState(ground.below()).getCollisionShape(owner.level(), ground.below()).isEmpty()) return;
        new Pool(owner, new Vec3(near.x, ground.getY(), near.z), radius, kind, spreads).open();
    }

    @Override
    protected boolean contains(LivingEntity body) {
        double x = body.getX() - center.x, z = body.getZ() - center.z;
        return x * x + z * z <= radius * radius && Math.abs(body.getY() - center.y) < 0.8;
    }

    @Override
    protected void pass(int age) {
        // Il fuoco la consuma, capitolo non trovato: lo dicono due fonti.
        if (age > 2 && Heat.isHot(level, new AABB(center, center).inflate(radius, 0.5, radius))) {
            Blows.burstAt(owner, DokuFx.STEAM, center, (float) radius / 2);
            close();
            return;
        }
        if (isFrozenOver()) {
            close();
            return;
        }
        if (left == 0 || age == 0 || age % SPREADS_AFTER != 0) return;
        left--;
        double turn = owner.getRandom().nextDouble() * Math.PI * 2;
        spill(owner, center.add(Math.cos(turn) * radius * 1.4, 0.2, Math.sin(turn) * radius * 1.4), radius * 0.75, kind, false);
    }

    @Override
    protected void touch(LivingEntity body, int age) {
        if (age % 5 == 0) Venom.infect(owner, body, kind, 20, 80);
    }
}
