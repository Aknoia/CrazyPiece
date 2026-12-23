package crazypiece.dev;

import net.neoforged.neoforge.attachment.AttachmentType;
import crazypiece.fruit.bara.BaraPiece;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.client.CameraType;
import crazypiece.CrazyPiece;
import crazypiece.fruit.DevilFruit;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.util.FakePlayer;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffects;
import crazypiece.move.Move;
import crazypiece.move.MoveUse;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import crazypiece.combat.Ongoing;
import crazypiece.fruit.ope.Operated;
import net.minecraft.world.phys.Vec3;

/** Prove del Bara Bara no Mi, con {@code gradlew runCheckBara}. Quelle uguali per ogni frutto sono in {@link FruitChecks}. */
final class BaraChecks extends BodyChecks {
    private FakePlayer rival;
    private Entity thrown;

    BaraChecks() {
        super(DevilFruit.BARA);
    }

    @Override
    void beforeShot(Move move) {
        fresh();
        hold(player, Items.IRON_SWORD);
        switch (move.name()) {
            case "bara_car", "kinkyu_dasshutsu" -> {}
            case "kirihanashi" -> {
                target = tough(9);
                // La mano deve essere in volo quando parte la foto, 25 tick dopo.
                Ongoing.start(age -> {
                    if (age < 22) return false;
                    use("bara_ho");
                    return true;
                });
            }
            case "kirimomi_circus", "bara_festival" -> target = tough(3);
            default -> target = tough(8);
        }
    }

    private BaraPiece hand() {
        return BaraPiece.of(player, BaraPiece.Kind.HAND);
    }

    private int swords() {
        return player.getInventory().countItem(Items.IRON_SWORD)
                + level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(30)).stream().mapToInt(item -> item.getItem().getCount()).sum();
    }

    @Override
    void planMoves() {
        clearGround();
        against(DevilFruit.GOMU, 5, "bara_ho", 1, 14, rival -> hold(player, Items.IRON_SWORD), "a blade cuts rubber", lost -> lost > 2);
        against(DevilFruit.GOMU, 5, "bara_ho", 1, 14, rival -> {}, "the bare hand does not", lost -> lost == 0);
        against(DevilFruit.SUBE, 5, "hau_bara_ho", 1, 14, rival -> {}, "the hand cannot hold who slides", lost -> lost == 0 && hand() == null);
        part(this::planBody, "body");
        part(this::planHand, "hand", "bara_ho");
        part(this::planReturn, "return", "bara_ho");
        part(this::planParry, "parry", "kirihanashi", "bara_ho");
        part(this::planGrip, "grip", "hau_bara_ho");
        part(this::planHead, "head", "kinkyu_dasshutsu");
        part(this::planSaw, "saw", "bara_senbei");
        part(this::planSwarm, "swarm", "bara_festival");
        part(this::planCircus, "circus", "kirimomi_circus");
        part(this::planCar, "car", "bara_car", "bara_ho");
        view("mano_via_prima_persona", CameraType.FIRST_PERSON, 6, () -> {
            fresh();
            hold(player, Items.IRON_SWORD);
            use("hau_bara_ho");
        });
        view("festival_prima_persona", CameraType.FIRST_PERSON, 16, () -> {
            fresh();
            MoveUse.press(player, move("bara_festival"));
        });
        then(1, () -> MoveUse.release(player));
        then(60, () -> {});
        view("festival_con_calma", CameraType.FIRST_PERSON, 16, () -> {
            fresh();
            MoveUse.press(player, move("bara_festival"));
        });
        then(1, () -> MoveUse.release(player));
        then(5, this::fresh);
        part(this::planArmless, "armless", "bara_ho");
    }

    private void planBody() {
        then(25, () -> {
            fresh();
            target = tough(2);
            check("a sword passes through", !hit(blow(target, Items.IRON_SWORD)));
            check("a punch hurts", hit(blow(target, Items.AIR)));
            check("an arrow hurts", hit(arrow(target)));
            check("fire burns", hit(fire()));
            check("Armament hurts", hit(hakiPunch(target)));
        });
    }

    private void planHand() {
        sideCamera(8, 5);
        then(5, () -> {
            fresh();
            hold(player, Items.IRON_SWORD);
            target = tough(10);
        });
        shot("mano", 5, () -> use("bara_ho"), 5);
        then(0, () -> {
            check("the hand is a body of its own", hand() != null);
            check("the sword stays his: " + swords(), swords() == 1);
            onClient(() -> check("the client sees it", BaraPiece.of(Minecraft.getInstance().player, BaraPiece.Kind.HAND) != null));
            player.drop(true);
            check("thrown away in flight there is still one: " + swords(), swords() == 1);
        });
        then(16, () -> {
            check("it cuts: " + lost(), lost() >= 4);
            check("and comes back", hand() == null);
            level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(30)).forEach(Entity::discard);
            fresh();
            target = tough(6);
            use("bara_ho");
        });
        then(14, () -> check("bare, it is only a fist: " + lost(), lost() >= 3 && lost() < 6));
    }

    private void planReturn() {
        then(5, () -> {
            fresh();
            target = spawn(8);
            target.setHealth(1);
            use("bara_ho");
        });
        then(18, () -> {
            check("it comes back from a dead enemy", hand() == null);
            fresh();
            wall(Blocks.STONE, 5, 1);
            use("bara_ho");
        });
        then(16, () -> {
            check("and from a wall", hand() == null);
            noWall();
            forgetCooldowns();
            use("bara_ho");
        });
        then(3, () -> {
            float before = player.getHealth();
            target = tough(-3);
            hand().hurt(blow(target, Items.AIR), 6);
            check("struck far away it still hurts him: " + (before - player.getHealth()), near(before - player.getHealth(), 3));
        });
        then(12, () -> {
            forgetCooldowns();
            use("bara_ho");
            check("and that hand is numb", hand() == null);
        });
        then(60, () -> {
            fresh();
            use("bara_ho");
        });
        then(3, () -> {
            player.changeDimension(new DimensionTransition(level.getServer().getLevel(Level.NETHER), new Vec3(0.5, 130, 0.5), Vec3.ZERO, 0, 0, DimensionTransition.DO_NOTHING));
        });
        then(30, () -> {
            check("gone to another world, he has it with him", hand() == null);
            player.changeDimension(new DimensionTransition(level.getServer().overworld(), Vec3.atBottomCenterOf(FLOOR.above()), Vec3.ZERO, 0, 0, DimensionTransition.DO_NOTHING));
        });
        then(60, () -> {
            fresh();
            check("the power still works there and back", DevilFruit.isActive(player));
        });
    }

    private void planParry() {
        sideCamera(8, 5);
        then(5, () -> {
            fresh();
            hold(player, Items.IRON_SWORD);
            use("kirihanashi");
            check("no second cut with the hand in place", hand() == null);
            rival = rival(DevilFruit.KIRO, 8);
            rival.moveTo(player.getX(), player.getY(), player.getZ() + 8, 180, 0);
            rival.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.SHIELD));
            rival.startUsingItem(InteractionHand.OFF_HAND);
            ObfuscationReflectionHelper.setPrivateValue(LivingEntity.class, rival, 71990, "useItemRemaining");
            check("the rival guards", rival.isBlocking());
            remember(rival.getHealth());
            forgetCooldowns();
            use("bara_ho");
        });
        then(9, () -> check("the shield stops the hand", rival.getHealth() == remembered() && hand() != null));
        shot("kirihanashi", 1, () -> use("kirihanashi"), 8);
        then(1, () -> {
            check("the second cut passes it: " + (remembered() - rival.getHealth()), rival.getHealth() < remembered());
            leave(rival);
        });
        then(14, () -> check("every piece is back", hand() == null && BaraPiece.of(player, BaraPiece.Kind.FOREARM) == null));
    }

    private void planGrip() {
        sideCamera(8, 4);
        then(5, () -> {
            fresh();
            target = tough(8);
        });
        shot("caviglia", 5, () -> use("hau_bara_ho"), 20);
        then(1, () -> {
            check("an ankle is held", target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && hand() != null);
            hand().hurt(blow(target, Items.AIR), 2);
        });
        then(14, () -> check("a blow on the hand frees it", !target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && hand() == null));
    }

    private void planHead() {
        sideCamera(4, 0);
        then(60, this::fresh);
        shot("testa", 5, () -> use("kinkyu_dasshutsu"), 14);
        then(5, () -> {
            fresh();
            use("kinkyu_dasshutsu");
            thrown = shoot(EntityType.ARROW, new Vec3(0, 2.75, 3), new Vec3(0, 0, -1.6));
            thrown.setNoGravity(true);
        });
        then(5, () -> {
            check("an arrow at the head finds nothing", player.getHealth() == player.getMaxHealth());
            thrown.discard();
        });
        then(20, () -> {
            fresh();
            use("kinkyu_dasshutsu");
            thrown = shoot(EntityType.ARROW, new Vec3(0, 1.9, 3), new Vec3(0, 0, -1.6));
        });
        then(5, () -> {
            check("one at the chest does", player.getHealth() < player.getMaxHealth());
            thrown.discard();
        });
    }

    private void planSaw() {
        sideCamera(8, 5);
        then(5, () -> {
            fresh();
            target = tough(7);
        });
        shot("senbei", 5, () -> use("bara_senbei"), 14);
        then(0, () -> {
            check("the legs are away", BaraPiece.of(player, BaraPiece.Kind.LEGS) != null);
            walk(true);
        });
        then(8, () -> check("without legs no walking: " + (player.getZ() - FLOOR.getZ() - 0.5), Math.abs(player.getZ() - FLOOR.getZ() - 0.5) < 0.1));
        then(24, () -> {
            check("the saw cuts going and coming: " + lost(), lost() >= 12);
            check("with them, he walks again: " + (player.getZ() - FLOOR.getZ()), BaraPiece.of(player, BaraPiece.Kind.LEGS) == null && player.getZ() > FLOOR.getZ() + 0.8);
            walk(false);
        });
    }

    private void planSwarm() {
        sideCamera(9, 0);
        then(5, () -> {
            fresh();
            target = tough(3);
        });
        shot("festival", 5, () -> MoveUse.press(player, move("bara_festival")), 34);
        then(1, () -> {
            check("the swarm cuts: " + lost(), lost() >= 9);
            check("one blow finds little: " + taken(blow(target, Items.AIR), 8), near(taken(blow(target, Items.AIR), 8), 2));
            MoveUse.release(player);
        });
    }

    private void planCircus() {
        sideCamera(10, 2);
        then(5, () -> {
            fresh();
            target = loose(3);
        });
        shot("circo", 5, () -> use("kirimomi_circus"), 40);
        then(4, () -> check("lifted and dropped: " + lost(), lost() >= 14));
    }

    private void planCar() {
        sideCamera(6, 2);
        then(5, this::fresh);
        shot("macchinina", 5, () -> use("bara_car"), 16);
        then(1, () -> walk(true));
        then(16, () -> {
            walk(false);
            check("fast: " + player.getSpeed(), Forms.of(player) == Form.BARA_CAR && player.getSpeed() > 0.2);
            check("low: " + player.getBbHeight(), player.getBbHeight() < 1.1);
            use("bara_ho");
            check("no blows from a car", hand() == null);
        });
        view("macchinina_dietro", CameraType.THIRD_PERSON_BACK, 8, () -> {});
        then(1, () -> {
            forgetCooldowns();
            use("bara_car");
            check("again, and he is whole", Forms.of(player) == Form.NONE);
        });
    }

    /** Con le braccia tagliate da Ope la mano non è sua da mandare. */
    private void planArmless() {
        then(5, () -> {
            fresh();
            @SuppressWarnings("unchecked")
            var operated = (AttachmentType<Integer>) NeoForgeRegistries.ATTACHMENT_TYPES.get(CrazyPiece.id("operated"));
            player.setData(operated, 1 << Operated.Part.ARMS.ordinal());
            use("bara_ho");
            check("no arms, no flying hand", hand() == null);
            player.removeData(operated);
        });
    }
}
