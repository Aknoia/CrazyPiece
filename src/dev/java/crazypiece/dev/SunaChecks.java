package crazypiece.dev;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.client.CameraType;
import crazypiece.combat.Clinging;
import crazypiece.fruit.DevilFruit;
import net.neoforged.neoforge.common.util.FakePlayer;
import crazypiece.combat.Grip;
import crazypiece.combat.Haze;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import crazypiece.fruit.hie.MeltingIce;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import crazypiece.move.Move;
import crazypiece.move.MoveUse;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.entity.projectile.ThrownPotion;
import crazypiece.combat.Zone;

import java.util.List;

/** Prove del Suna Suna no Mi, con {@code gradlew runCheckSuna}. Quelle uguali per ogni frutto sono in {@link FruitChecks}. */
final class SunaChecks extends BodyChecks {
    private FakePlayer rival;

    SunaChecks() {
        super(DevilFruit.SUNA, true);
    }

    @Override
    void beforeShot(Move move) {
        dryAgain();
        target = tough(move.name().equals("dry_hand") ? 2 : 5);
        if (move.name().equals("desert_girasole")) sand();
    }

    @Override
    void planMoves() {
        clearGround();
        part(this::planMeetings, "meetings");
        against(DevilFruit.SUBE, 2, "dry_hand", 10, 1, other -> rival = other, "the dry hand does not hold who slides", lost -> !Grip.isHeld(rival));
        part(this::planWater, "water");
        part(this::planBlades, "blades", "desert_spada", "desert_la_spada");
        part(this::planSickle, "sickle", "barchan");
        part(this::planHand, "hand", "dry_hand");
        part(this::planStorm, "storm", "sables");
        part(this::planGround, "ground", "ground_death", "desert_girasole");
        part(this::planPalm, "palm", "sables_pesado");
        view("tempesta_da_dentro", CameraType.FIRST_PERSON, 30, () -> {
            dryAgain();
            target = tough(4);
            player.addEffect(new MobEffectInstance(Haze.SAND, 60, 0, false, false));
        });
        then(5, this::dryAgain);
    }

    /** Bagnato da una prova di prima, non seccherebbe niente. */
    private void dryAgain() {
        fresh();
        for (Zone zone : zones()) zone.close();
        fill(FLOOR.offset(-8, 0, 2), FLOOR.offset(8, 0, 16), Blocks.STONE.defaultBlockState());
    }

    private List<Zone> zones() {
        return Zone.touching(Zone.class, level, player.getBoundingBox().inflate(40));
    }

    private void sand() {
        // Sotto il prato di prova c'è il vuoto, e la sabbia cadrebbe.
        fill(FLOOR.offset(-8, -1, 2), FLOOR.offset(8, -1, 16), Blocks.STONE.defaultBlockState());
        fill(FLOOR.offset(-8, 0, 2), FLOOR.offset(8, 0, 16), Blocks.SAND.defaultBlockState());
    }

    private void planWater() {
        then(5, () -> {
            dryAgain();
            target = spawn(3);
            check("dry, a blow passes", !hit(level.damageSources().mobAttack(target)));
            target.setHealth(target.getMaxHealth() / 3);
            check("a bloody fist lands", hit(level.damageSources().mobAttack(target)));
            target.setHealth(target.getMaxHealth());
            var bottle = new ThrownPotion(level, target);
            bottle.setItem(PotionContents.createItemStack(Items.SPLASH_POTION, Potions.WATER));
            bottle.moveTo(player.getX(), player.getY() + 3, player.getZ());
            bottle.setDeltaMovement(0, -0.5, 0);
            level.addFreshEntity(bottle);
        });
        then(12, () -> check("a splash of water makes him flesh", hit(level.damageSources().mobAttack(target))));
        then(1, () -> {
            MoveUse.press(player, move("dry_hand"));
            target.moveTo(player.getX(), player.getY(), player.getZ() + 2);
        });
        then(8, () -> {
            check("and wet he cannot dry anyone", !MoveUse.isUsing(player, move("dry_hand")) && !Grip.isHeld(target));
            MoveUse.release(player);
        });
        then(200, () -> {
            check("then he dries", !hit(level.damageSources().mobAttack(target)));
            dryAgain();
        });
    }

    private void planBlades() {
        sideCamera(10, 6);
        then(5, () -> {
            dryAgain();
            target = tough(12);
        });
        shot("lama", 5, () -> use("desert_spada"), 14);
        then(1, () -> {
            check("the blade cuts from afar: " + lost(), lost() > 7);
            dryAgain();
            target = tough(12);
            target.moveTo(target.getX(), target.getY() + 3, target.getZ());
            target.setNoGravity(true);
            use("desert_spada");
        });
        then(12, () -> {
            check("it runs along the ground: " + lost(), lost() == 0);
            dryAgain();
            target = tough(7);
        });
        shot("quattro_lame", 5, () -> use("desert_la_spada"), 14);
        then(1, () -> {
            check("four blades, one wound: " + lost(), lost() > 10 && lost() < 16);
            dryAgain();
        });
    }

    private void planSickle() {
        sideCamera(6, 2);
        then(5, () -> {
            dryAgain();
            target = tough(4);
        });
        shot("falce", 5, () -> use("barchan"), 14);
        then(1, () -> {
            check("the sickle dries: " + Clinging.DRYNESS.of(target), Clinging.DRYNESS.of(target) > 30 && target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN));
            NeoForge.EVENT_BUS.post(new LivingEntityUseItemEvent.Finish(target, new ItemStack(Items.POTION), 0, ItemStack.EMPTY));
            check("drinking undoes it", Clinging.DRYNESS.of(target) == 0);
            dryAgain();
        });
    }

    private void planHand() {
        sideCamera(5, 1);
        then(5, () -> {
            dryAgain();
            target = tough(2);
        });
        shot("mano", 5, () -> MoveUse.press(player, move("dry_hand")), 44);
        then(1, () -> {
            check("he drinks: " + Clinging.DRYNESS.of(target) + ", " + lost(), Clinging.DRYNESS.of(target) > 60 && lost() > 4);
            check("and does not let go", Grip.isHeld(target));
            MoveUse.release(player);
        });
        then(3, () -> {
            check("until the key is released", !Grip.isHeld(target));
            dryAgain();
        });
    }

    private void planStorm() {
        sideCamera(16, 10);
        then(5, () -> {
            dryAgain();
            target = loose(9);
        });
        shot("tempesta_carica", 5, () -> MoveUse.press(player, move("sables")), 34);
        shot("tempesta", 1, () -> MoveUse.release(player), 40);
        then(1, () -> {
            check("it lifts: " + (target.getY() - FLOOR.getY()), target.getY() > FLOOR.getY() + 2);
            check("and carries: " + target.getZ(), target.getZ() > FLOOR.getZ() + 12);
            check("and hurts: " + lost(), lost() > 4);
        });
        then(80, () -> {
            check("then it dies out", zones().isEmpty());
            dryAgain();
        });
    }

    private void planGround() {
        sideCamera(16, 6);
        then(5, () -> {
            dryAgain();
            target = tough(7);
            MoveUse.press(player, move("desert_girasole"));
        });
        then(24, () -> MoveUse.release(player));
        then(3, () -> check("no quicksand on stone", zones().isEmpty()));
        shot("terra_secca_carica", 1, () -> MoveUse.press(player, move("ground_death")), 44);
        shot("terra_secca", 1, () -> MoveUse.release(player), 30);
        then(1, () -> {
            check("the ground dies, no block changes", zones().size() == 1 && level.getBlockState(FLOOR.offset(0, 0, 5)).is(Blocks.STONE));
            target.discard();
            target = loose(9);
            forgetCooldowns();
            MoveUse.press(player, move("desert_girasole"));
        });
        shot("sabbie_mobili", 24, () -> MoveUse.release(player), 60);
        then(1, () -> {
            check("on dead ground quicksand opens and hurts: " + lost(), zones().size() == 2 && lost() > 3);
            target.moveTo(target.getX() + 3, target.getY(), target.getZ());
            remember((float) target.getX());
        });
        then(25, () -> {
            check("it pulls to the center: " + target.getX(), target.getX() < remembered() - 0.8);
            dryAgain();
        });
    }

    private void planPalm() {
        sideCamera(9, 4);
        then(5, () -> {
            dryAgain();
            target = loose(4);
        });
        shot("palmo_carica", 5, () -> MoveUse.press(player, move("sables_pesado")), 34);
        shot("palmo", 1, () -> MoveUse.release(player), 20);
        then(1, () -> {
            check("the storm in the palm bursts: " + lost(), lost() > 15);
            check("and throws away: " + target.distanceTo(player), target.distanceTo(player) > 8);
            dryAgain();
        });
    }

    /** Gli incontri con gli altri frutti, con le loro mosse vere. */
    private void planMeetings() {
        then(5, () -> {
            dryAgain();
            sand();
            target = tough(6);
            MoveUse.press(player, move("desert_girasole"));
        });
        then(24, () -> MoveUse.release(player));
        then(3, () -> {
            check("the funnel is open", !zones().isEmpty());
            level.setBlockAndUpdate(FLOOR.offset(0, 1, 6), MeltingIce.BLOCK.get().defaultBlockState());
        });
        then(3, () -> {
            check("ice stops the quicksand", Zone.touching(Zone.class, level, player.getBoundingBox().inflate(40)).isEmpty());
            level.setBlockAndUpdate(FLOOR.offset(0, 1, 6), Blocks.AIR.defaultBlockState());
            dryAgain();
        });
    }
}
