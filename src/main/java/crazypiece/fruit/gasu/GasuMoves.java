package crazypiece.fruit.gasu;

import net.minecraft.world.phys.AABB;
import crazypiece.move.Aim;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.core.BlockPos;
import crazypiece.combat.Blows;
import crazypiece.combat.Breath;
import crazypiece.CrazyPiece;
import net.minecraft.world.damagesource.DamageType;
import crazypiece.fruit.DevilFruit;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.combat.Heat;
import crazypiece.combat.Hits;
import net.minecraft.world.entity.LivingEntity;
import crazypiece.move.Move;
import crazypiece.combat.Ongoing;
import crazypiece.combat.PerBody;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.Tags;
import crazypiece.combat.Unconscious;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;

/** Le mosse di Caesar Clown. Stile: riempi l'aria di gas, poi scegli se soffocare o far esplodere. La ricerca è in docs/frutti/gasu.md. */
public final class GasuMoves {
    static final ResourceKey<DamageType> GAS = damage("gasu_gas");
    static final ResourceKey<DamageType> BLAST = damage("gasu_blast");
    static final Move KARAKUNI = new Karakuni();

    public static final List<Move> ALL = List.of(
            new GasRobe(), new Gastanet(), KARAKUNI, new MiokGas(), new BlueSword(), new Gastille());

    private GasuMoves() {}

    private static ResourceKey<DamageType> damage(String name) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id(name));
    }

    /** Lo scoppio del gas è fuoco: scioglie, accende le nubi vicine e senza aria non parte. */
    static void explode(LivingEntity caster, Vec3 center, double radius, float damage, double push) {
        AABB area = AABB.ofSize(center, 0, 0, 0).inflate(radius);
        if (Breath.isMissing(Hits.level(caster), AABB.ofSize(center, 0.5, 0.5, 0.5))) return;
        Blows.burstAt(caster, GasuFx.GAS_BLAST, center, (float) radius / 3);
        Blows.blast(caster, center, radius, BLAST, damage, push, 0.4);
        flame(caster, area);
    }

    /** Le sue nubi scoppiano senza ferirlo; quelle degli altri sentono il calore come ogni fuoco. */
    static void flame(LivingEntity caster, AABB area) {
        GasCloud.lightOwn(caster, area);
        Heat.spread(Hits.level(caster), area);
    }

    /** Il manto di gas, capitolo 671: avanza piano e avvelena chi resta dentro. */
    private static final class GasRobe extends Move.Quick {
        private GasRobe() {
            super("gas_robe", 180);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Vec3 look = Aim.look(caster);
            Blows.burst(caster, GasuFx.GAS_ROBE, null, 1);
            Vec3 start = Aim.end(caster, caster.getEyePosition(), 3.5);
            new GasCloud(caster, start, 3, 160, GasuFx.POISON_CLOUD, 3, 12, 0, look).open();
        }
    }

    /** Le nacchere, capitoli 671 e 674. Accendono anche il gas che c'è già. */
    private static final class Gastanet extends Move.Quick {
        private static final int CLAP = 4;

        private Gastanet() {
            super("gastanet", 140);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Blows.burst(caster, GasuFx.GASTANET, null, 1);
            Ongoing.start(age -> {
                if (age < CLAP) return false;
                // Vicino a lui: chi è davanti deve volare via, non verso le sue mani.
                if (caster.isAlive()) explode(caster, Aim.end(caster, caster.getEyePosition(), 2.2), 3.8, 12, 1.1);
                return true;
            });
        }
    }

    /** Il paese senz'aria, capitoli 671, 674 e 681. Spegne anche le fiamme. Chi esce in tempo si salva. */
    private static final class Karakuni extends Move.Sustained {
        private static final double RADIUS = 8;
        /** Un giocatore resiste di più: deve poter uscire. */
        private static final int FAINTS_AFTER = 40, PLAYER_FAINTS_AFTER = 70;
        private static final int FAINTED = 160, PLAYER_FAINTED = 60;
        private static final Map<LivingEntity, Map<LivingEntity, Integer>> WITHOUT_AIR = PerBody.map();

        private Karakuni() {
            super("karakuni", 600, GasuFx.KARAKUNI, 5, 80);
        }

        @Override
        protected void sustain(LivingEntity caster, int tick) {
            if (tick == 0) WITHOUT_AIR.put(caster, PerBody.map());
            Map<LivingEntity, Integer> without = WITHOUT_AIR.get(caster);
            ServerLevel level = Hits.level(caster);
            Vec3 center = Blows.centerOf(caster);
            Breath.remove(level, AABB.ofSize(center, 0, 0, 0).inflate(RADIUS));
            Blows.slow(caster, 4, 3);
            if (tick % 10 == 0) putOut(level, caster, center);
            List<LivingEntity> inside = Blows.around(caster, center, RADIUS);
            without.keySet().retainAll(inside);
            for (LivingEntity victim : inside) {
                victim.clearFire();
                if (!Breath.needsAir(victim) || DevilFruit.of(victim) == DevilFruit.GASU || victim.getType().is(Tags.EntityTypes.BOSSES)
                        || Unconscious.is(victim)) continue;
                int limit = victim instanceof Player ? PLAYER_FAINTS_AFTER : FAINTS_AFTER;
                int spent = without.merge(victim, 1, Integer::sum);
                victim.setAirSupply(Math.max(victim.getMaxAirSupply() * (limit - spent) / limit, 0));
                if (spent >= limit) Unconscious.knockOut(victim, victim instanceof Player ? PLAYER_FAINTED : FAINTED);
            }
        }

        private static void putOut(ServerLevel level, LivingEntity caster, Vec3 center) {
            int r = (int) RADIUS;
            BlockPos.betweenClosedStream(BlockPos.containing(center).offset(-r, -r, -r), BlockPos.containing(center).offset(r, r, r))
                    .filter(pos -> pos.distToCenterSqr(center) <= RADIUS * RADIUS && level.getBlockState(pos).getBlock() instanceof BaseFireBlock)
                    .map(BlockPos::immutable).toList().forEach(pos -> level.removeBlock(pos, false));
        }
    }

    /** Nenshokei, capitolo 681: riempie l'aria, poi un fiammifero. Chi accende prima gli rovina il piano. */
    private static final class MiokGas extends Move.Charged {
        private static final int MATCH = 30;

        private MiokGas() {
            super("miok_gas", 400, GasuFx.MIOK_GAS_CHARGE, 30);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            Vec3 at = Aim.end(caster, caster.getEyePosition(), 6 + 14 * charge);
            Blows.burst(caster, GasuFx.MIOK_GAS, null, 1);
            new GasCloud(caster, at, 2.5 + 2.5 * charge, MATCH + 20, GasuFx.GAS_CLOUD, 0, 8 + 14 * charge, MATCH, null).open();
        }
    }

    /** L'accendino senza lama, capitolo 681. Che cosa fa un colpo lo decide {@link GasuBody}. */
    private static final class BlueSword extends Move.Quick {
        private BlueSword() {
            super("blue_sword", 300);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Blows.burst(caster, GasuFx.BLUE_SWORD_ON, null, 1);
            Forms.set(caster, Form.GASU_SWORD);
        }
    }

    /** Il raggio dalla bocca, capitoli 690 e 710: scoppia dove arriva. */
    private static final class Gastille extends Move.Charged {
        private Gastille() {
            super("gastille", 320, GasuFx.GASTILLE_CHARGE, 24);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            Vec3 from = caster.getEyePosition(), to = Aim.end(caster, from, 16 + 24 * charge);
            LivingEntity first = Aim.victim(caster, from.distanceTo(to));
            Vec3 end = first == null ? to : Blows.centerOf(first);
            Blows.burst(caster, GasuFx.GASTILLE, end, 1);
            Ongoing.start(age -> {
                if (age < GasuFx.GASTILLE.travelTicks()) return false;
                explode(caster, end, 2.5 + 1.5 * charge, 8 + 10 * charge, 1);
                return true;
            });
        }
    }
}
