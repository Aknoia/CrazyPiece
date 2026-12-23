package crazypiece.dev;

import crazypiece.client.ClientMoves;
import crazypiece.fruit.DevilFruit;
import crazypiece.fruit.mera.MeraMoves;
import crazypiece.fx.FxHolds;
import crazypiece.move.Cooldowns;
import crazypiece.move.Move;
import crazypiece.move.MoveUse;
import crazypiece.move.Moves;
import crazypiece.move.QuickSlots;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Optional;

/** Prove delle mosse, delle caselle e del corpo di fuoco, con {@code gradlew runCheck}. */
final class MoveChecks extends Checks {
    private Mob target;
    private float health;

    @Override
    void planFirstRun() {
        then(1, () -> prepare("quick_slots", "cooldowns", "haki"));
        then(40, () -> {
            check("all twelve Mera moves are known", Moves.of(player).equals(MeraMoves.ALL));
            check("untouched slots hold the first moves", slotNames().equals(names(MeraMoves.ALL.subList(0, QuickSlots.COUNT))));
            target = spawn(8);
            health = target.getHealth();
            file("record", true);
            file("hold", true);
        });
        then(25, () -> {
            check("holding the key charges Hiken", !player.getData(FxHolds.TYPE).active().isEmpty());
            file("hold", false);
        });
        then(20, () -> {
            check("Hiken hurts the target", target.getHealth() < health || !target.isAlive());
            check("Hiken is on cooldown", Cooldowns.left(player, move("hiken")) > 0);
            onClient(() -> check("the client sees the same cooldown", ClientMoves.cooldown(move("hiken")) > 0));
            file("record", false);
            target.discard();
        });
        // Le mosse contano i tick, quindi qui il mondo può correre.
        then(5, () -> level.getServer().tickRateManager().setTickRate(60));
        for (Move move : MeraMoves.ALL.subList(1, MeraMoves.ALL.size())) planMove(move);
        then(1, () -> level.getServer().tickRateManager().setTickRate(20));
        planBody();
        planSea();
        planMobs();
        planSlots();
        planDeathAndLoss();
        then(5, () -> {
            MoveUse.press(player, move("enjomo"));
            LOGGER.info("CHECK INFO: {} ticks of cooldown when leaving", Cooldowns.left(player, move("enjomo")));
            finish();
        });
    }

    /** Il bersaglio compare quando il fuoco precedente è spento, così solo questa mossa può toccarlo. */
    private void planMove(Move move) {
        boolean ring = move.name().equals("enjomo");
        then(45, () -> {
            stand();
            target = spawn(ring ? 14 : 3);
            // Entei parte dall'alto e va lontano: per colpire vicino bisogna mirare a terra.
            if (move.name().equals("entei")) player.teleportTo(level, player.getX(), player.getY(), player.getZ(), 0, 30);
        });
        then(5, () -> {
            check(move.name() + " finds an untouched target", target.getHealth() == target.getMaxHealth());
            MoveUse.press(player, move);
        });
        then(move.windup() + 3, () -> MoveUse.release(player));
        then(30, () -> {
            check(move.name() + " starts its cooldown", Cooldowns.left(player, move) > 0);
            check(move.name() + " hurts the target", !target.isAlive() || target.getHealth() < target.getMaxHealth());
            target.discard();
        });
    }

    /** Il corpo di fuoco ignora i colpi comuni e sente Ambizione e agalmatolite. */
    private void planBody() {
        then(170, () -> {
            stand();
            player.invulnerableTime = 0;
            target = spawn(3);
            check("a plain punch passes through", !player.hurt(level.damageSources().mobAttack(target), 4));
            check("a punch with Haki lands", player.hurt(hakiPunch(target), 4));
        });
        then(25, () -> {
            target.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.PRISMARINE_SHARD));
            check("a seastone weapon lands", player.hurt(level.damageSources().mobAttack(target), 4));
        });
        then(25, () -> {
            health = player.getHealth();
            var arrow = new Arrow(level, target, new ItemStack(Items.ARROW), null);
            arrow.setPos(player.getX(), player.getEyeY() - 0.4, player.getZ() + 2);
            arrow.shoot(0, 0, -1, 2, 0);
            level.addFreshEntity(arrow);
        });
        then(10, () -> {
            check("an arrow passes through, even if its archer holds seastone", player.getHealth() >= health);
            target.discard();
        });
    }

    private void planSea() {
        then(5, () -> {
            fill(FLOOR.offset(-1, 1, -1), FLOOR.offset(1, 4, 1), Blocks.WATER.defaultBlockState());
            stand();
        });
        then(10, () -> {
            check("deep water turns the fruit off", DevilFruit.of(player) != null && !DevilFruit.isActive(player));
            MoveUse.press(player, move("kagero"));
        });
        then(2, () -> {
            check("a fruit move does not start in water", Cooldowns.left(player, move("kagero")) == 0);
            MoveUse.release(player);
            hold(player, Items.STICK);
            MoveUse.press(player, TrialMove.DASH);
        });
        then(2, () -> {
            check("a move without a fruit starts in water", Cooldowns.left(player, TrialMove.DASH) > 0);
            MoveUse.release(player);
            hold(player, Items.AIR);
            fill(FLOOR.offset(-1, 1, -1), FLOOR.offset(1, 4, 1), Blocks.AIR.defaultBlockState());
            stand();
        });
    }

    private void planMobs() {
        Mob[] caster = new Mob[1];
        then(20, () -> {
            stand();
            caster[0] = spawn(6);
            caster[0].setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BLAZE_ROD));
            target = EntityType.HUSK.create(level);
            target.setNoAi(true);
            target.moveTo(FLOOR.getX() + 10.5, FLOOR.getY() + 1, FLOOR.getZ() + 6.5);
            level.addFreshEntity(target);
            // Il corpo guarda altrove: la mossa deve seguire la testa.
            caster[0].setYRot(90);
            caster[0].setYBodyRot(90);
            caster[0].setYHeadRot(-90);
            health = target.getHealth();
            file("record", true);
            MoveUse.press(caster[0], move("hiken"));
        });
        then(22, () -> {
            check("a zombie can charge Hiken", !caster[0].getData(FxHolds.TYPE).active().isEmpty());
            MoveUse.release(caster[0]);
        });
        then(20, () -> {
            check("its Hiken follows the head and hurts", target.getHealth() < health || !target.isAlive());
            file("record", false);
            caster[0].discard();
            target.discard();
        });
    }

    private void planSlots() {
        then(5, () -> onClient(() -> {
            ClientMoves.putInSlot(1, Optional.of(move("entei")));
            ClientMoves.putInSlot(5, Optional.of(move("hiken")));
        }));
        then(10, () -> {
            check("moves go where the player puts them", slotNames().get(1).equals("entei") && slotNames().get(5).equals("hiken"));
            check("a move is never in two slots", slotNames().getFirst().isEmpty());
            onClient(() -> ClientMoves.putInSlot(2, Optional.of(TrialMove.DASH)));
        });
        then(10, () -> {
            check("an unknown move is refused", slotNames().get(2).equals("kagero"));
            onClient(() -> {
                ClientMoves.chooseSlot(1);
                openTab("moves");
            });
            file("record", true);
        });
        then(10, () -> {
            file("record", false);
            onClient(() -> Minecraft.getInstance().setScreen(null));
            file("choose", true);
            file("record", true);
        });
        then(10, () -> {
            file("record", false);
            file("choose", false);
        });
    }

    private void planDeathAndLoss() {
        then(5, () -> {
            MoveUse.press(player, move("entei"));
        });
        then(5, () -> MoveUse.release(player));
        then(60, () -> player.kill());
        then(30, () -> onClient(() -> {
            Minecraft.getInstance().player.respawn();
            Minecraft.getInstance().setScreen(null);
        }));
        then(40, () -> {
            check("fruit, slots and cooldowns survive death", player.isAlive() && DevilFruit.of(player) == DevilFruit.MERA
                    && slotNames().get(1).equals("entei") && Cooldowns.left(player, move("entei")) > 0);
            DevilFruit.removeFrom(player);
            stand();
        });
        then(5, () -> {
            check("losing the fruit takes its moves away", Moves.of(player).isEmpty()
                    && slotNames().stream().allMatch(String::isEmpty));
            hold(player, Items.STICK);
        });
        then(5, () -> onClient(() -> {
            // La casella scelta resta vuota: il tasto deve usare la prima piena.
            ClientMoves.putInSlot(3, Optional.of(TrialMove.DASH));
            ClientMoves.chooseSlot(0);
        }));
        then(45, () -> {
            health = Cooldowns.left(player, TrialMove.DASH);
            file("record", true);
            file("hold", true);
        });
        then(5, () -> {
            check("without a fruit the key starts the trial move", health == 0 && Cooldowns.left(player, TrialMove.DASH) > 0);
            file("hold", false);
            file("record", false);
            hold(player, Items.AIR);
            eat(DevilFruit.MERA);
        });
        then(5, () -> check("eating the fruit again brings its slots back", slotNames().get(1).equals("entei")));
    }

    @Override
    void planSecondRun() {
        then(0, () -> {
            check("fruit is saved", DevilFruit.of(player) == DevilFruit.MERA);
            check("slots are saved", slotNames().get(1).equals("entei") && slotNames().get(5).equals("hiken"));
            int left = Cooldowns.left(player, move("enjomo"));
            check("leaving does not reset the cooldown: " + left + " ticks left", left > 0);
            onClient(() -> check("the client receives them at login",
                    ClientMoves.cooldown(move("enjomo")) > 0 && ClientMoves.slots().get(1).isPresent()));
        });
        then(5, this::finish);
    }

    private DamageSource hakiPunch(LivingEntity attacker) {
        var type = ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(CrazyPieceDev.ID, "haki_punch"));
        return level.damageSources().source(type, attacker);
    }

    private static List<String> names(List<Move> moves) {
        return moves.stream().map(Move::name).toList();
    }

    private List<String> slotNames() {
        return QuickSlots.of(player).stream().map(move -> move.map(Move::name).orElse("")).toList();
    }
}
