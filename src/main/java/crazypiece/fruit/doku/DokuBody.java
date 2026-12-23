package crazypiece.fruit.doku;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import crazypiece.combat.Blows;
import crazypiece.CrazyPiece;
import net.minecraft.world.damagesource.DamageType;
import crazypiece.fruit.DevilFruit;
import net.minecraft.world.entity.Entity;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import crazypiece.move.MoveUse;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;

/** Magellan è di carne, ma nessun veleno gli fa male, e chi lo tocca quando ne è coperto lo prende. */
public final class DokuBody {
    private static final TagKey<DamageType> POISON = TagKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("poison"));
    /** Dopo il Venom Demon arriva il conto: è una proposta accettata da federico. */
    public static final Form.Life DEMON = new Form.Life() {
        @Override
        public boolean goesOn(LivingEntity owner, int age) {
            return true;
        }

        @Override
        public void end(LivingEntity owner) {
            owner.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 1));
            owner.addEffect(new MobEffectInstance(MobEffects.HUNGER, 200, 2));
        }
    };

    private DokuBody() {}

    public static void register(IEventBus gameBus) {
        Venom.register(gameBus);
        gameBus.addListener((MobEffectEvent.Applicable event) -> {
            if (event.getEffectInstance().is(MobEffects.POISON) && Venom.isImmune(event.getEntity()) && !(event.getEntity() instanceof ArmorStand)) {
                event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
            }
        });
        gameBus.addListener((LivingIncomingDamageEvent event) -> {
            LivingEntity owner = event.getEntity();
            if (owner.level().isClientSide || DevilFruit.of(owner) != DevilFruit.DOKU || !DevilFruit.isActive(owner)) return;
            if (event.getSource().is(POISON)) {
                event.setCanceled(true);
                return;
            }
            Entity direct = event.getSource().getDirectEntity();
            if (direct instanceof LivingEntity attacker && attacker != owner && isCovered(owner) && attacker.getMainHandItem().isEmpty()) {
                Venom.infect(owner, attacker, Venom.Kind.VIOLET, 20, 80);
            }
            if (MoveUse.isUsing(owner, DokuMoves.DOKU_FUGU) && event.getSource().getEntity() instanceof LivingEntity attacker && attacker != owner) {
                event.setAmount(event.getAmount() * 0.3f);
                DokuMoves.shootBack(owner, attacker);
            }
        });
        gameBus.addListener((AttackEntityEvent event) -> {
            Player owner = event.getEntity();
            if (owner.level().isClientSide || Forms.of(owner) != Form.DOKU_DEMON || !(event.getTarget() instanceof LivingEntity victim)) return;
            Venom.infect(owner, victim, Venom.Kind.RED, 0, 120);
            Pool.spill(owner, victim.position().add(0, 0.2, 0), 2, Venom.Kind.RED, true);
            Blows.burstAt(owner, DokuFx.DEMON_HIT, Blows.centerOf(victim), 1);
            DokuMoves.eatWax(owner, victim.getBoundingBox().inflate(1.5));
        });
        // Contro un muro di cera basta colpirlo, capitolo 547.
        gameBus.addListener((PlayerInteractEvent.LeftClickBlock event) -> {
            if (!event.getLevel().isClientSide && Forms.of(event.getEntity()) == Form.DOKU_DEMON) {
                DokuMoves.eatWax(event.getEntity(), new AABB(event.getPos()).inflate(1.5));
            }
        });
    }

    private static boolean isCovered(LivingEntity owner) {
        return Forms.of(owner) == Form.DOKU_DEMON || MoveUse.isUsing(owner, DokuMoves.DOKU_FUGU) || MoveUse.isUsing(owner, DokuMoves.DOKU_GUMO);
    }
}
