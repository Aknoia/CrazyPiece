package crazypiece.dev;

import crazypiece.CrazyPiece;
import crazypiece.client.ChargeHud;
import crazypiece.combat.Ongoing;
import crazypiece.fruit.DevilFruit;
import crazypiece.fruit.ope.Operated;
import crazypiece.fruit.ope.Operated.Part;
import crazypiece.fruit.ope.Room;
import crazypiece.haki.Haki;
import crazypiece.haki.HakiType;
import crazypiece.move.Move;
import crazypiece.move.MoveUse;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Prove dell'Ope Ope no Mi, con {@code gradlew runCheckOpe}. Quelle uguali per ogni frutto sono in {@link FruitChecks}. */
final class OpeChecks extends FruitChecks {
    private Mob other;
    private FakePlayer rival;
    private Vec3 stood;
    private float bare;
    private double highest;

    OpeChecks() {
        super(DevilFruit.OPE, false);
    }

    /** Ogni mossa vuole la stanza, tranne quella che la apre. */
    @Override
    void beforeShot(Move move) {
        if (target != null) target.discard();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
        boolean opens = move.name().equals("room");
        if (opens == (Room.of(player) != null)) openOrClose();
        if (!opens) target = move.name().equals("takt") ? loose(5) : tough(move.name().equals("amputate") ? 4 : 2);
    }

    @Override
    void planMoves() {
        then(5, this::clean);
        part(this::planCharge, "charge", "room");
        part(this::planOutside, "outside", "shambles", "amputate", "radio_knife");
        part(this::planRoom, "room");
        part(this::planShambles, "shambles");
        part(this::planAmputate, "amputate");
        part(this::planTakt, "takt");
        part(this::planHeart, "heart", "mes");
        part(this::planBlows, "blows", "injection_shot", "counter_shock");
        part(this::planRadio, "radio", "radio_knife");
        part(this::planGamma, "gamma", "gamma_knife");
        part(this::planRogia, "rogia", "shambles", "gamma_knife", "mes", "busoshoku_koka");
        part(this::planEnd, "end");
        then(5, this::clean);
    }

    private void clean() {
        stand();
        fill(FLOOR.offset(-24, 1, -24), FLOOR.offset(24, 14, 44), Blocks.AIR.defaultBlockState());
        fill(FLOOR.offset(-24, 0, -24), FLOOR.offset(24, 0, 44), Blocks.STONE.defaultBlockState());
        if (target != null) target.discard();
        if (other != null) other.discard();
    }

    private float lost() {
        return TOUGH - target.getHealth();
    }

    private void openOrClose() {
        forgetCooldowns();
        MoveUse.press(player, move("room"));
        MoveUse.release(player);
    }

    /** Ciò che si legge sotto il mirino: a metà, piena, e niente quando si lascia. */
    private void planCharge() {
        then(25, () -> {
            stand();
            forgetCooldowns();
            MoveUse.press(player, move("room"));
        });
        then(15, () -> onClient(() -> check("half charged: " + ChargeHud.now(0),
                ChargeHud.now(0).filter(charge -> !charge.full() && charge.fraction() > 0.15 && charge.fraction() < 0.8).isPresent())));
        then(20, () -> onClient(() -> check("fully charged", ChargeHud.now(0).filter(ChargeHud.Charge::full).isPresent())));
        then(1, () -> MoveUse.release(player));
        then(5, () -> {
            onClient(() -> check("nothing once released", ChargeHud.now(0).isEmpty()));
            openOrClose();
        });
    }

    private void planOutside() {
        then(25, () -> {
            stand();
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
            target = tough(3);
            stood = player.position();
            for (String name : new String[]{"shambles", "amputate", "radio_knife"}) use(name);
        });
        then(5, () -> {
            check("without a Room nothing happens", player.position().distanceTo(stood) < 0.1 && lost() == 0
                    && !Operated.lacks(target, Part.ARMS) && !Operated.lacks(target, Part.LEGS));
            target.discard();
        });
    }

    private void planRoom() {
        sideCamera(24, 0);
        then(1, this::forgetCooldowns);
        shot("room_carica", 5, () -> MoveUse.press(player, move("room")), 34);
        shot("room", 1, () -> MoveUse.release(player), 24);
        then(1, () -> {
            check("the Room is open and full size: " + Room.of(player), Room.of(player) != null && Room.of(player).radius() > 23);
            openOrClose();
            check("again to close it", Room.of(player) == null);
            openOrClose();
            check("a tap opens a small one", Room.of(player) != null && Room.of(player).radius() < 9);
        });
        then(5, () -> {
            onClient(() -> Minecraft.getInstance().setCameraEntity(Minecraft.getInstance().player));
            camera(CameraType.FIRST_PERSON);
        });
        shot("room_da_dentro", 12, () -> {}, 3);
        then(5, () -> camera(CameraType.THIRD_PERSON_BACK));
        shot("room_da_dietro", 12, () -> {}, 3);
    }

    /** Una stanza larga, con il vigore pieno, vista di lato. */
    private void inRoom(double away, double ahead) {
        sideCamera(away, ahead);
        then(1, () -> {
            forgetCooldowns();
            player.removeData(NeoForgeRegistries.ATTACHMENT_TYPES.get(CrazyPiece.id("vigor_full_at")));
            if (Room.of(player) != null) openOrClose();
            forgetCooldowns();
            MoveUse.press(player, move("room"));
        });
        then(34, () -> {
            MoveUse.release(player);
            forgetCooldowns();
        });
    }

    private void planShambles() {
        inRoom(12, 5);
        then(5, () -> {
            target = tough(10);
            stood = player.position();
        });
        shot("shambles", 5, () -> use("shambles"), 12);
        then(1, () -> check("they trade places: " + player.getZ() + ", " + target.getZ(),
                player.getZ() > stood.z + 9 && Math.abs(target.getZ() - stood.z) < 0.6));
        then(5, () -> {
            stand();
            target.discard();
            target = tough(8);
            other = spawn(EntityType.HUSK, 8);
            other.teleportTo(FLOOR.getX() + 5.5, FLOOR.getY() + 1, FLOOR.getZ() + 8.5);
            player.setShiftKeyDown(true);
            use("shambles");
            player.setYRot((float) Math.toDegrees(Math.atan2(-5, 8)));
            player.setShiftKeyDown(true);
            use("shambles");
            player.setShiftKeyDown(false);
        });
        then(3, () -> {
            check("two targets trade places: " + target.getX() + ", " + other.getX(), target.getX() > FLOOR.getX() + 4 && other.getX() < FLOOR.getX() + 2);
            other.discard();
            target.discard();
            stand();
            // Un nemico basso in una nicchia alta un blocco: lì il giocatore non entra.
            target = spawn(EntityType.SILVERFISH, 6);
            fill(FLOOR.offset(-2, 2, 5), FLOOR.offset(2, 4, 8), Blocks.STONE.defaultBlockState());
            player.setXRot(14);
            stood = player.position();
            use("shambles");
        });
        then(3, () -> {
            check("never inside a wall", level.noCollision(player) && player.position().distanceTo(stood) < 0.5);
            clean();
        });
    }

    private void planAmputate() {
        inRoom(6, 3);
        then(5, () -> target = tough(4));
        shot("amputate_braccia", 5, () -> {
            player.setXRot(-2);
            use("amputate");
        }, 16);
        then(1, () -> {
            check("the arms are gone, without harm", Operated.lacks(target, Part.ARMS) && !Operated.lacks(target, Part.LEGS) && lost() == 0);
            check("and it cannot strike", !hit(level.damageSources().mobAttack(target)));
        });
        then(1, () -> {
            onClient(() -> Minecraft.getInstance().setCameraEntity(Minecraft.getInstance().player));
            camera(CameraType.FIRST_PERSON);
        });
        shot("amputate_gambe", 5, () -> {
            player.setXRot(25);
            use("amputate");
        }, 16);
        then(1, () -> check("without legs it cannot walk", Operated.lacks(target, Part.LEGS) && target.getAttributeValue(Attributes.MOVEMENT_SPEED) == 0));
        then(130, () -> {
            check("then it is whole again", !Operated.lacks(target, Part.ARMS) && !Operated.lacks(target, Part.LEGS)
                    && target.getAttributeValue(Attributes.MOVEMENT_SPEED) > 0 && hit(level.damageSources().mobAttack(target)));
            target.discard();
        });
    }

    private void planTakt() {
        inRoom(10, 5);
        then(5, () -> {
            target = loose(6);
            highest = 0;
            Ongoing.start(age -> {
                highest = Math.max(highest, target.getY() - FLOOR.getY() - 1);
                return age > 60;
            });
        });
        shot("takt", 5, () -> MoveUse.press(player, move("takt")), 28);
        shot("takt_lancio", 1, () -> {
            stood = target.position();
            MoveUse.release(player);
        }, 26);
        then(10, () -> {
            check("it rises: " + highest, highest > 2.5);
            check("then it is hurled: " + target.position().distanceTo(stood), target.position().distanceTo(stood) > 5);
            check("and the fall hurts: " + lost(), lost() > 5);
            target.discard();
        });
    }

    private void planHeart() {
        inRoom(5, 1);
        then(5, () -> target = tough(2));
        shot("mes", 5, () -> use("mes"), 24);
        then(1, () -> {
            check("the heart is gone, he lives", Operated.lacks(target, Part.HEART) && target.isAlive() && lost() == 0);
            target.teleportTo(FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() + 40.5);
        });
        shot("mes_stretta", 5, () -> use("mes"), 10);
        then(1, () -> {
            check("squeezed from afar: " + lost(), lost() >= 5);
            target.kill();
        });
        then(5, () -> {
            target = tough(2);
            use("mes");
            check("when he dies another heart can be taken", Operated.lacks(target, Part.HEART) && lost() == 0);
            target.discard();
        });
    }

    private void planBlows() {
        inRoom(5, 2);
        then(5, () -> target = tough(5));
        shot("injection_shot", 5, () -> use("injection_shot"), 12);
        then(1, () -> {
            check("the thrust pierces at 5: " + lost(), lost() > 7);
            target.discard();
            target = tough(2);
        });
        shot("counter_shock", 5, () -> use("counter_shock"), 14);
        then(1, () -> {
            check("the shock lands: " + lost(), lost() > 10);
            target.discard();
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            target = tough(3);
            use("injection_shot");
            check("no thrust without a sword", lost() == 0);
            target.discard();
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
        });
    }

    private void planRadio() {
        inRoom(5, 2);
        then(5, () -> target = tough(3));
        shot("radio_knife", 5, () -> use("radio_knife"), 24);
        then(150, () -> {
            check("arms and legs, and for long", Operated.lacks(target, Part.ARMS) && Operated.lacks(target, Part.LEGS));
            target.discard();
        });
    }

    private void planGamma() {
        inRoom(5, 1);
        then(5, () -> target = tough(2));
        shot("gamma_carica", 5, () -> MoveUse.press(player, move("gamma_knife")), 24);
        shot("gamma", 1, () -> MoveUse.release(player), 16);
        then(1, () -> {
            bare = lost();
            target.discard();
            forgetCooldowns();
            target = tough(2);
            target.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
            target.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS));
            MoveUse.press(player, move("gamma_knife"));
        });
        then(24, () -> MoveUse.release(player));
        then(3, () -> {
            check("armor does not matter: " + bare + ", " + lost(), bare > 15 && Math.abs(bare - lost()) < 0.5);
            target.discard();
        });
    }

    /** Un corpo di fuoco si sposta come gli altri, ma senza Haki la lama e il raggio lo attraversano. */
    private void planRogia() {
        inRoom(12, 5);
        then(5, () -> {
            rival = rival(DevilFruit.MERA, 8);
            stood = player.position();
            use("shambles");
        });
        then(3, () -> {
            check("a Rogia is moved too: " + rival.getZ(), player.getZ() > stood.z + 7 && Math.abs(rival.getZ() - stood.z) < 0.6);
            stand();
            rival.setPos(FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() + 2.5);
            rival.setHealth(20);
            MoveUse.press(player, move("gamma_knife"));
        });
        then(24, () -> MoveUse.release(player));
        then(3, () -> {
            check("without Haki the Gamma Knife passes through it: " + rival.getHealth(), rival.getHealth() == 20);
            use("mes");
            check("but the heart can be taken, as with Smoker", Operated.lacks(rival, Part.HEART) && rival.getHealth() == 20);
            level.getServer().getCommands().performPrefixedCommand(level.getServer().createCommandSourceStack(), "crazypiece haki risveglia armament Dev1");
            use("busoshoku_koka");
            forgetCooldowns();
            MoveUse.press(player, move("gamma_knife"));
        });
        then(24, () -> MoveUse.release(player));
        then(3, () -> {
            check("with Haki it lands: " + rival.getHealth(), rival.getHealth() < 10);
            leave(rival);
            if (Haki.isActive(player, HakiType.ARMAMENT)) use("busoshoku_koka");
        });
    }

    private void planEnd() {
        inRoom(5, 1);
        then(5, () -> {
            check("open before leaving", Room.of(player) != null);
            player.teleportTo(FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() + 40.5);
        });
        then(10, () -> {
            check("leaving closes it", Room.of(player) == null);
            stand();
        });
        inRoom(5, 1);
        then(5, () -> fill(FLOOR.offset(-1, 1, -1), FLOOR.offset(1, 4, 1), Blocks.WATER.defaultBlockState()));
        then(20, () -> {
            check("the sea closes it", Room.of(player) == null);
            fill(FLOOR.offset(-1, 1, -1), FLOOR.offset(1, 4, 1), Blocks.AIR.defaultBlockState());
        });
        then(60, () -> {});
        inRoom(5, 1);
        then(700, () -> check("when the vigor ends it closes", Room.of(player) == null));
    }
}
