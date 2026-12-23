package crazypiece.dev;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.client.CameraType;
import crazypiece.fruit.DevilFruit;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.neoforge.common.util.FakePlayer;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.effect.MobEffects;
import crazypiece.move.Move;
import crazypiece.move.MoveUse;
import crazypiece.combat.Ongoing;
import net.minecraft.world.phys.Vec3;

/** Prove del Supa Supa no Mi, con {@code gradlew runCheckSupa}. Quelle uguali per ogni frutto sono in {@link FruitChecks}. */
final class SupaChecks extends BodyChecks {
    private Entity thrown;
    private FakePlayer rival;

    SupaChecks() {
        super(DevilFruit.SUPA);
    }

    @Override
    void beforeShot(Move move) {
        fresh();
        switch (move.name()) {
            case "spar_claw", "spiral_hollow" -> target = tough(2);
            case "spar_break" -> {
                target = tough(2);
                openWith();
            }
            case "spider" -> {}
            default -> target = tough(8);
        }
    }

    /** Uno Spiral Hollow che morde, senza aspettare tutta la mossa. */
    private void openWith() {
        MoveUse.press(player, move("spiral_hollow"));
        Ongoing.start(age -> {
            if (age < 14) return false;
            MoveUse.release(player);
            return true;
        });
    }

    @Override
    void planMoves() {
        clearGround();
        against(DevilFruit.KIRA, 3, "sparkling_daisy", 14, 10, rival -> Forms.set(rival, Form.KIRA_DIAMOND), "steel barely scratches diamond",
                lost -> lost > 0 && lost < 2);
        part(this::planBody, "body");
        part(this::planSpider, "spider");
        part(this::planDaisy, "daisy", "sparkling_daisy");
        part(this::planClaw, "claw", "spar_claw", "spar_break");
        part(this::planHollow, "hollow", "spiral_hollow", "spar_break");
        part(this::planCross, "cross", "atomic_spar");
        part(this::planSpurt, "spurt", "atomic_spurt");
        part(this::planRubber, "rubber", "spar_claw");
        for (String name : new String[]{"spiral_hollow", "sparkling_daisy"}) {
            view(name + "_prima_persona", CameraType.FIRST_PERSON, 16, () -> {
                fresh();
                MoveUse.press(player, move(name));
            });
            then(1, () -> MoveUse.release(player));
        }
        then(10, this::fresh);
    }

    private void planBody() {
        then(25, () -> {
            fresh();
            target = tough(2);
            check("an iron sword rings off: " + taken(blow(target, Items.IRON_SWORD), 6), taken(blow(target, Items.IRON_SWORD), 6) == 0);
            check("a cut strong enough opens steel: " + taken(blow(target, Items.NETHERITE_SWORD), 15), near(taken(blow(target, Items.NETHERITE_SWORD), 15), 15));
            check("an arrow does nothing", taken(arrow(target), 9) == 0);
            check("a punch does half: " + taken(blow(target, Items.AIR), 6), near(taken(blow(target, Items.AIR), 6), 3));
            check("Armament does all: " + taken(hakiPunch(target), 6), near(taken(hakiPunch(target), 6), 6));
            check("fire burns", hit(fire()));
        });
    }

    private void planSpider() {
        sideCamera(5, 1);
        then(5, () -> {
            fresh();
            target = tough(2);
        });
        shot("spider", 5, () -> MoveUse.press(player, move("spider")), 14);
        then(1, () -> {
            check("in Spider even a strong cut fails", taken(blow(target, Items.NETHERITE_SWORD), 15) == 0);
            check("and who strikes is left open", target.hasEffect(MobEffects.WEAKNESS));
            check("Armament still passes", taken(hakiPunch(target), 6) > 5);
            MoveUse.release(player);
        });
    }

    private void planDaisy() {
        sideCamera(8, 5);
        then(5, () -> {
            fresh();
            target = tough(8);
        });
        shot("margherita_carica", 5, () -> MoveUse.press(player, move("sparkling_daisy")), 14);
        shot("margherita", 1, () -> MoveUse.release(player), 16);
        then(1, () -> check("the fan cuts: " + lost(), lost() >= 10));
    }

    private void planClaw() {
        sideCamera(5, 2);
        then(5, () -> {
            fresh();
            target = tough(2);
        });
        shot("artiglio", 5, () -> use("spar_claw"), 7);
        then(1, () -> check("the claw cuts and holds: " + lost(), lost() >= 6 && target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)));
        then(10, () -> {
            fresh();
            target = tough(2);
            use("spar_break");
        });
        then(14, () -> check("Spar Break does not start alone", lost() == 0));
    }

    private void planHollow() {
        sideCamera(5, 2);
        then(5, () -> {
            fresh();
            target = tough(2);
            target.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
        });
        shot("trapano", 5, () -> MoveUse.press(player, move("spiral_hollow")), 24);
        then(1, () -> {
            check("the saws bite: " + lost(), lost() >= 4);
            check("and eat the armor: " + target.getItemBySlot(EquipmentSlot.CHEST).getDamageValue(), target.getItemBySlot(EquipmentSlot.CHEST).getDamageValue() >= 15);
            MoveUse.release(player);
            remember(lost());
        });
        shot("spar_break", 5, () -> use("spar_break"), 16);
        then(1, () -> check("now Spar Break does: " + (lost() - remembered()), lost() - remembered() >= 10));
    }

    private void planCross() {
        sideCamera(9, 6);
        then(5, () -> {
            fresh();
            target = tough(12);
        });
        shot("atomic_spar", 5, () -> {
            thrown = shoot(EntityType.SNOWBALL, new Vec3(0, 2.4, 8), new Vec3(0, 0, -0.05));
            thrown.setNoGravity(true);
            use("atomic_spar");
        }, 14);
        then(1, () -> check("the X cuts the snowball and then the enemy: " + lost(), thrown.isRemoved() && lost() >= 12));
    }

    private void planSpurt() {
        sideCamera(9, 6);
        then(5, () -> {
            fresh();
            fill(FLOOR.offset(-4, 0, 40), FLOOR.offset(4, 0, 60), Blocks.STONE.defaultBlockState());
            fill(FLOOR.offset(-4, 1, 40), FLOOR.offset(4, 6, 60), Blocks.AIR.defaultBlockState());
            target = tough(8);
        });
        shot("pattini_carica", 5, () -> MoveUse.press(player, move("atomic_spurt")), 18);
        shot("pattini", 1, () -> MoveUse.release(player), 34);
        then(1, () -> {
            check("he skates through: " + lost() + " at " + (player.getZ() - FLOOR.getZ()), lost() >= 12 && player.getZ() > FLOOR.getZ() + 36);
            fresh();
            wall(Blocks.STONE, 6, 1);
            MoveUse.press(player, move("atomic_spurt"));
        });
        then(20, () -> MoveUse.release(player));
        then(20, () -> {
            check("a wall stops him", player.getZ() < FLOOR.getZ() + 6 && level.noCollision(player));
            noWall();
            fresh();
            fill(FLOOR.offset(-5, 0, 8), FLOOR.offset(5, 0, 30), Blocks.AIR.defaultBlockState());
            fill(FLOOR.offset(-5, -6, 8), FLOOR.offset(5, -6, 30), Blocks.STONE.defaultBlockState());
            MoveUse.press(player, move("atomic_spurt"));
        });
        then(20, () -> MoveUse.release(player));
        then(44, () -> {
            check("past an edge he falls: " + (player.getY() - FLOOR.getY()) + " at " + (player.getZ() - FLOOR.getZ()),
                    player.getY() < FLOOR.getY() && player.getZ() < FLOOR.getZ() + 16);
            fill(FLOOR.offset(-5, -6, 8), FLOOR.offset(5, -6, 30), Blocks.AIR.defaultBlockState());
            fill(FLOOR.offset(-5, 0, 8), FLOOR.offset(5, 0, 30), Blocks.STONE.defaultBlockState());
            fresh();
        });
    }

    private void planRubber() {
        then(5, () -> {
            fresh();
            rival = rival(DevilFruit.GOMU, 2);
            float before = rival.getHealth();
            use("spar_claw");
            remember(before);
        });
        then(6, () -> {
            check("rubber is cut: " + (remembered() - rival.getHealth()), rival.getHealth() < remembered() - 4);
            leave(rival);
        });
    }
}
