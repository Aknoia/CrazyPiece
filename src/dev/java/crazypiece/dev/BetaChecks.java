package crazypiece.dev;

import net.neoforged.neoforge.attachment.AttachmentType;
import crazypiece.fruit.beta.BetaBody;
import crazypiece.combat.Blows;
import net.minecraft.client.CameraType;
import crazypiece.combat.Clinging;
import crazypiece.CrazyPiece;
import crazypiece.fruit.DevilFruit;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.LivingEntity;
import crazypiece.move.Move;
import crazypiece.move.MoveUse;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import crazypiece.combat.Zone;

import java.util.List;

/** Prove del Beta Beta no Mi, con {@code gradlew runCheckBeta}. Quelle uguali per ogni frutto sono in {@link FruitChecks}. */
final class BetaChecks extends BodyChecks {
    private FakePlayer rival;

    BetaChecks() {
        super(DevilFruit.BETA);
    }

    @Override
    void beforeShot(Move move) {
        clean();
        target = move.name().equals("beta_meteora") ? null : tough(7);
    }

    /** Senza strato e senza muco in giro. */
    private void clean() {
        noWall();
        fresh();
        for (Zone zone : puddles()) zone.close();
        layer(0);
    }

    private List<Zone> puddles() {
        return Zone.touching(Zone.class, level, player.getBoundingBox().inflate(40));
    }

    /** Il dato è visibile solo dentro il suo frutto: qui lo si scrive dal registro. */
    @SuppressWarnings("unchecked")
    private void layer(float left) {
        player.setData((AttachmentType<Float>) NeoForgeRegistries.ATTACHMENT_TYPES.get(CrazyPiece.id("beta_layer")), left);
    }

    @Override
    void planMoves() {
        clearGround();
        part(this::planMeetings, "meetings");
        against(DevilFruit.SUBE, 6, "beta_launcher", 30, 1, other -> rival = other, "mucus does not stick to who slides", lost -> Clinging.MUCUS.of(rival) == 0);
        part(this::planLayer, "layer");
        part(this::planChain, "chain", "beta_chain", "beta_meteora");
        part(this::planGlobs, "globs", "beta_launcher", "beta_ignite");
        part(this::planJet, "jet", "hanamizu");
        view("muco_terza_persona", CameraType.THIRD_PERSON_FRONT, 20, () -> {
            clean();
            layer(30);
        });
        then(5, this::clean);
    }

    private void planLayer() {
        then(5, () -> {
            clean();
            target = spawn(3);
            layer(30);
            float first = taken(hakiPunch(target), 20);
            check("the layer takes it, Haki or not: " + first, first == 0);
            float second = taken(level.damageSources().mobAttack(target), 20);
            check("when it is over the rest passes: " + second, near(second, 10));
            float third = taken(level.damageSources().mobAttack(target), 10);
            check("then it is a thin man: " + third, near(third, 10));
            target.discard();
            target = tough(3);
            layer(30);
        });
        shot("strato_scoppia", 5, () -> hit(fire()), 14);
        then(1, () -> {
            check("fire blows the layer up: " + lost(), lost() > 6);
            check("all of it", BetaBody.layer(player) == 0);
            clean();
        });
        then(220, () -> {
            check("it grows back slowly: " + BetaBody.layer(player), BetaBody.layer(player) > 5 && BetaBody.layer(player) < 30);
            clean();
        });
    }

    private void planChain() {
        sideCamera(12, 6);
        then(5, () -> {
            clean();
            target = loose(12);
        });
        shot("filo", 5, () -> use("beta_chain"), 24);
        then(1, () -> {
            target.moveTo(target.getX(), target.getY(), player.getZ() + 14);
        });
        then(40, () -> {
            check("the strand pulls back: " + target.distanceTo(player), target.distanceTo(player) < 8.5);
            forgetCooldowns();
            MoveUse.press(player, move("beta_meteora"));
        });
        shot("meteora", 34, () -> MoveUse.release(player), 50);
        then(20, () -> {
            check("he swings and hurls: " + lost() + ", " + target.distanceTo(player), lost() > 8 && target.distanceTo(player) > 9);
            clean();
            target = loose(8);
            use("beta_chain");
        });
        then(10, () -> {
            hold(target, Items.IRON_SWORD);
            target.swing(InteractionHand.MAIN_HAND);
        });
        then(4, () -> target.moveTo(target.getX(), target.getY(), player.getZ() + 14));
        then(20, () -> {
            check("a blade cuts the strand: " + target.distanceTo(player), target.distanceTo(player) > 12);
            clean();
            target = tough(12);
            MoveUse.press(player, move("beta_meteora"));
        });
        shot("masso", 34, () -> MoveUse.release(player), 24);
        then(1, () -> {
            check("with nobody tied a boulder flies: " + lost(), lost() > 12);
            clean();
        });
    }

    private void planGlobs() {
        sideCamera(12, 6);
        then(5, () -> {
            clean();
            target = loose(9);
        });
        shot("palle", 5, () -> MoveUse.press(player, move("beta_launcher")), 50);
        then(1, () -> {
            check("many globs pin: " + Clinging.MUCUS.of(target), Clinging.MUCUS.of(target) >= 7 && Blows.isDown(target));
            MoveUse.release(player);
            remember(target.getHealth());
        });
        shot("accendino", 1, () -> use("beta_ignite"), 24);
        then(1, () -> {
            check("the lighter blows them up: " + (remembered() - target.getHealth()), remembered() - target.getHealth() > 12);
            check("nothing is left", Clinging.MUCUS.of(target) == 0);
            clean();
            // Cento grumi per terra.
            player.setXRot(35);
        });
        for (int i = 0; i < 4; i++) {
            then(5, () -> {
                forgetCooldowns();
                MoveUse.press(player, move("beta_launcher"));
            });
            then(56, () -> MoveUse.release(player));
        }
        shot("cento_grumi", 5, () -> check("a hundred globs, few puddles: " + puddles().size(), !puddles().isEmpty() && puddles().size() <= 6), 3);
        shot("cento_scoppi", 1, () -> use("beta_ignite"), 24);
        then(1, () -> {
            check("all gone", puddles().isEmpty());
            clean();
        });
        then(5, () -> {
            rival = rival(DevilFruit.MERA, 8);
            MoveUse.press(player, move("beta_launcher"));
        });
        then(30, () -> MoveUse.release(player));
        then(8, () -> {
            remember(rival.getHealth());
            rival.setRemainingFireTicks(40);
        });
        then(4, () -> {
            check("anyone's fire lights it: " + (remembered() - rival.getHealth()) + ", " + Clinging.MUCUS.of(rival), Clinging.MUCUS.of(rival) == 0);
            leave(rival);
            clean();
        });
    }

    private void planJet() {
        sideCamera(9, 5);
        then(5, () -> {
            clean();
            target = tough(9);
        });
        shot("getto", 5, () -> use("hanamizu"), 14);
        then(1, () -> {
            check("the jet pierces: " + lost(), lost() > 7);
            clean();
            rival = facing(rival(DevilFruit.GOMU, 6));
            remember(rival.getHealth());
            hold(rival, Items.SHIELD);
            rival.startUsingItem(InteractionHand.MAIN_HAND);
            // Un giocatore finto non fa passare il tempo che serve ad alzare lo scudo.
            ObfuscationReflectionHelper.setPrivateValue(LivingEntity.class, rival, 71990, "useItemRemaining");
            check("the rival guards", rival.isBlocking());
        });
        then(8, () -> use("hanamizu"));
        then(8, () -> {
            check("a shield stops it: " + (remembered() - rival.getHealth()), rival.getHealth() == remembered());
            leave(rival);
            clean();
        });
    }

    /** Gli incontri con gli altri frutti, con le loro mosse vere. */
    private void planMeetings() {
        then(5, () -> {
            clean();
            layer(30);
            rival = facing(rival(DevilFruit.MERA, 9));
            MoveUse.press(rival, move("hiken"));
        });
        then(24, () -> MoveUse.release(rival));
        then(16, () -> {
            check("Hiken blows the layer up: " + BetaBody.layer(player), BetaBody.layer(player) == 0);
            check("and hurts him: " + player.getHealth(), player.getHealth() < player.getMaxHealth());
            leave(rival);
            clean();
        });
    }
}
