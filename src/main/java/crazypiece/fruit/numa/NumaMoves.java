package crazypiece.fruit.numa;

import net.minecraft.world.phys.AABB;
import crazypiece.move.Aim;
import net.minecraft.core.BlockPos;
import crazypiece.combat.Blows;
import crazypiece.combat.Borrowed;
import crazypiece.combat.Breath;
import net.minecraft.world.level.ClipContext;
import crazypiece.CrazyPiece;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.phys.EntityHitResult;
import crazypiece.combat.Haze;
import net.minecraft.world.entity.LivingEntity;
import crazypiece.move.Move;
import crazypiece.move.MoveUse;
import crazypiece.combat.Ongoing;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Le mosse di Caribou. Stile: affonda, porta via, combatti con ciò che hai messo da parte. La ricerca è in docs/frutti/numa.md. */
public final class NumaMoves {
    static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("numa_mud"));
    private static final ResourceKey<DamageType> BULLET = ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("numa_bullet"));

    public static final List<Move> ALL = List.of(new BottomlessSwamp(), new SwampSwallow(), new SwampStore(), new NumaGatling(), new MudMask());

    private NumaMoves() {}

    /** Il pavimento diventa palude, capitoli 608 e 612. */
    private static final class BottomlessSwamp extends Move.Charged {
        private BottomlessSwamp() {
            super("bottomless_swamp", 400, NumaFx.BOTTOMLESS_SWAMP_CHARGE, 30);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            LivingEntity victim = Aim.victim(caster, 14);
            Vec3 at = victim == null ? Aim.end(caster, caster.getEyePosition(), 14) : victim.position();
            BlockPos ground = Borrowed.ground(caster, BlockPos.containing(at.add(0, 0.1, 0)));
            if (caster.level().getBlockState(ground.below()).getCollisionShape(caster.level(), ground.below()).isEmpty()) return;
            Blows.onGround(caster, NumaFx.BOTTOMLESS_SWAMP, 1);
            new Swamp(caster, Vec3.atBottomCenterOf(ground), 2.5 + 2.5 * charge).open();
        }
    }

    /** Tira qualcuno dentro il proprio corpo, capitolo 612. Finché si tiene premuto lo porta con sé. */
    private static final class SwampSwallow extends Move.Sustained {
        private SwampSwallow() {
            super("swamp_swallow", 500, NumaFx.SWAMP_SWALLOW, 3, 60);
        }

        @Override
        protected void sustain(LivingEntity caster, int tick) {
            if (tick == 0) {
                LivingEntity victim = Aim.victim(caster, 3);
                if (victim == null || !Belly.swallow(caster, victim)) MoveUse.interrupt(caster);
                else Ongoing.start(age -> {
                    if (MoveUse.isUsing(caster, this) && Belly.isFull(caster)) return false;
                    Belly.spitFrom(caster);
                    MoveUse.interrupt(caster);
                    return true;
                });
            }
        }
    }

    /** La carne per Luffy esce da qui, capitolo 1021. */
    private static final class SwampStore extends Move.Quick {
        private SwampStore() {
            super("swamp_store", 20);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Blows.burst(caster, NumaFx.SWAMP_STORE, null, 1);
            if (caster instanceof Player player) Store.open(player);
        }
    }

    /** Una mitragliatrice a manovella esce dalla pancia, capitolo 652. È un'arma vera: uno scudo la ferma e un Rogia non la sente. */
    private static final class NumaGatling extends Move.Sustained {
        private static final double RANGE = 32;
        private static final int TICKS_BETWEEN = 2, SHOTS_FOR_ROUND = 4;

        private NumaGatling() {
            super("numa_gatling", 280, NumaFx.NUMA_GATLING, 8, 80);
        }

        @Override
        protected void sustain(LivingEntity caster, int tick) {
            Blows.slow(caster, 4, 1);
            if (tick % TICKS_BETWEEN != 0) return;
            if (tick / TICKS_BETWEEN % SHOTS_FOR_ROUND == 0 && caster instanceof Player player && !Store.takeRound(player)) {
                Blows.tell(caster, "numa.no_rounds");
                MoveUse.interrupt(caster);
                return;
            }
            var random = caster.getRandom();
            Vec3 from = caster.getEyePosition(), way = Aim.look(caster).add(random.nextGaussian() * 0.02, random.nextGaussian() * 0.02, random.nextGaussian() * 0.02);
            Vec3 to = caster.level().clip(new ClipContext(from, from.add(way.scale(RANGE)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster)).getLocation();
            EntityHitResult hit = ProjectileUtil.getEntityHitResult(caster.level(), caster, from, to, new AABB(from, to).inflate(1),
                    body -> body instanceof LivingEntity && body.isAlive() && !body.isSpectator(), 0.2f);
            Blows.burst(caster, NumaFx.BULLET, hit == null ? to : hit.getLocation(), 1);
            if (hit == null) return;
            LivingEntity victim = (LivingEntity) hit.getEntity();
            if (!Blows.isGuarding(victim, from)) Blows.hurt(caster, victim, BULLET, 1.7f);
        }
    }

    /** Una sfera di fango chiude la testa. Il capitolo non è stato trovato. */
    private static final class MudMask extends Move.Quick {
        private static final int LASTS = 60, CHOKES_FROM = 24;

        private MudMask() {
            super("mud_mask", 300);
        }

        @Override
        protected void cast(LivingEntity caster) {
            LivingEntity victim = Aim.victim(caster, 8);
            Blows.burst(caster, NumaFx.MUD_MASK, victim == null ? Aim.end(caster, caster.getEyePosition(), 8) : victim.getEyePosition(), 1);
            if (victim == null || !Blows.canHold(caster, victim)) return;
            Ongoing.start(age -> {
                int on = age - NumaFx.MUD_MASK.travelTicks();
                if (on < 0) return false;
                if (on >= LASTS || !victim.isAlive() || !caster.isAlive()) return true;
                if (on % 10 == 0) {
                    Blows.burst(victim, NumaFx.MASK, null, 1);
                    Haze.over(victim, Haze.MUD);
                }
                if (Breath.needsAir(victim)) {
                    victim.setAirSupply(Math.max(victim.getAirSupply() - 14, 0));
                    if (on >= CHOKES_FROM && on % 12 == 0) Blows.hurt(caster, victim, DAMAGE, 2);
                }
                return false;
            });
        }
    }
}
