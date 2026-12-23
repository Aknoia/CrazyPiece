package crazypiece.dev;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.client.CameraType;
import crazypiece.move.Cooldowns;
import crazypiece.CrazyPiece;
import crazypiece.client.sculpture.Costumes;
import crazypiece.client.sculpture.SculptedModel;
import crazypiece.haki.Haki;
import crazypiece.haki.HakiType;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.util.FakePlayer;
import crazypiece.fruit.DevilFruit;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.fruit.beta.BetaFx;
import crazypiece.fruit.doru.DoruFx;
import crazypiece.fruit.doru.Waxed;
import crazypiece.fruit.hie.Frozen;
import crazypiece.combat.Ongoing;
import crazypiece.fruit.hie.HieFx;
import crazypiece.fruit.ope.Operated;
import crazypiece.combat.Blows;
import crazypiece.fx.Fx;
import crazypiece.fx.FxPhase;
import crazypiece.fx.FxSlot;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import crazypiece.move.Move;
import crazypiece.move.MoveUse;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/** Prove del Neko Neko no Mi, modello leopardo, con {@code gradlew runCheckLeopard}. Quelle uguali per ogni frutto sono in {@link FruitChecks}. */
final class LeopardChecks extends FruitChecks {
    private float standing;

    LeopardChecks() {
        super(DevilFruit.LEOPARD, false);
    }

    @Override
    void beforeShot(Move move) {
        Forms.set(player, switch (move.name()) {
            case "leopard_hybrid", "leopard_beast" -> Form.NONE;
            case "leopard_maul" -> Form.LEOPARD_BEAST;
            default -> Form.LEOPARD_HYBRID;
        });
        if (target != null) target.discard();
        if (List.of("leopard_bite", "tail_grip", "leopard_maul").contains(move.name())) target = tough(move.name().equals("tail_grip") ? 4 : 2);
    }

    @Override
    void planMoves() {
        then(5, () -> {
            stand();
            fill(FLOOR.offset(-24, 1, -24), FLOOR.offset(24, 14, 44), Blocks.AIR.defaultBlockState());
            fill(FLOOR.offset(-24, 0, -24), FLOOR.offset(24, 0, 44), Blocks.STONE.defaultBlockState());
        });
        part(this::planHuman, "human", "leopard_claws", "leopard_bite", "tail_grip");
        part(this::planHybrid, "hybrid", "leopard_hybrid");
        part(this::planSculpted, "sculpted");
        part(this::planClaws, "claws", "leopard_claws");
        part(this::planPounce, "pounce", "leopard_pounce");
        part(this::planBite, "bite", "leopard_bite");
        part(this::planTail, "tail", "tail_grip");
        part(this::planSlim, "slim", "kamie_bushin", "leopard_claws");
        part(this::planBeast, "beast", "leopard_beast", "leopard_claws");
        part(this::planMaul, "maul", "leopard_maul");
        part(this::planDash, "dash", "leopard_dash");
        part(this::planWheel, "wheel", "leopard_wheel");
        planViews();
        part(this::planHand, "hand");
        part(this::planArmor, "armor");
        part(this::planStates, "states");
        part(this::planPaws, "paws");
        then(5, () -> {
            Forms.set(player, Form.NONE);
            if (target != null) target.discard();
        });
    }

    private float lost() {
        return TOUGH - target.getHealth();
    }

    private void planHuman() {
        then(25, () -> {
            stand();
            forgetCooldowns();
            target = tough(2);
            for (String name : new String[]{"leopard_claws", "leopard_bite", "tail_grip"}) {
                use(name);
            }
        });
        then(20, () -> {
            check("as a human no claws, teeth or tail", lost() == 0 && !target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN));
            target.discard();
        });
    }

    private void planHybrid() {
        sideCamera(5, 0);
        then(1, this::forgetCooldowns);
        shot("ibrida", 5, () -> use("leopard_hybrid"), 26);
        then(1, () -> {
            check("he is a hybrid", Forms.of(player) == Form.LEOPARD_HYBRID);
            check("bigger: " + player.getBbHeight(), player.getBbHeight() > 2.3);
            check("with more life: " + player.getMaxHealth(), player.getMaxHealth() >= 28);
            check("and faster: " + player.getSpeed(), player.getSpeed() > 0.12);
            check("every blow still hurts", hit(level.damageSources().generic()));
        });
    }

    /** Il corpo scolpito: solo addosso a chi è in quella forma, con l'oggetto nel pugno e il nero dell'Armatura senza buchi. */
    private void planSculpted() {
        FakePlayer[] near = {null};
        sideCamera(3.2, 0);
        then(5, () -> {
            Forms.set(player, Form.LEOPARD_HYBRID);
            hold(player, Items.IRON_SWORD);
            face(-90);
            near[0] = seenRival("Neighbour", 2);
        });
        shot("scultura_davanti", 30, () -> {}, 3);
        then(1, () -> onClient(() -> {
            var me = Minecraft.getInstance().player;
            var other = (AbstractClientPlayer) me.clientLevel.getEntity(near[0].getId());
            var bodies = Minecraft.getInstance().getEntityRenderDispatcher();
            check("the hybrid has a sculpted body", Costumes.of(me) != null);
            check("his neighbour does not", other != null && Costumes.of(other) == null);
            check("after drawing the renderer has the skin back", !(((PlayerRenderer) bodies.getRenderer(me)).getModel() instanceof SculptedModel<?>));
        }));
        for (int[] turn : new int[][]{{-55}, {0}, {120}}) {
            then(1, () -> face(turn[0]));
            shot("scultura_girata" + turn[0], 30, () -> {}, 3);
        }
        then(1, () -> {
            leaveSeen(near[0]);
            face(-70);
            command("haki risveglia armament Dev1");
            use("busoshoku_koka");
            check("the Armament is on for the picture", Haki.isActive(player, HakiType.ARMAMENT));
        });
        // Quando l'accensione si è spenta resta solo il nero.
        shot("scultura_armatura", 120, () -> {}, 3);
        then(1, () -> {
            use("busoshoku_koka");
            hold(player, Items.AIR);
        });
        shot("scultura_artigli", 60, () -> use("leopard_claws"), 18);
        then(1, this::forgetCooldowns);
    }

    /** In prima persona: il braccio scolpito, nero con l'Armatura, e durante una mossa. */
    private void planHand() {
        then(5, () -> {
            stand();
            forgetCooldowns();
            Forms.set(player, Form.LEOPARD_HYBRID);
            hold(player, Items.AIR);
            onClient(() -> Minecraft.getInstance().setCameraEntity(Minecraft.getInstance().player));
            camera(CameraType.FIRST_PERSON);
        });
        shot("mano", 30, () -> {}, 3);
        shot("mano_artigli", 5, () -> use("leopard_claws"), 20);
        then(1, () -> {
            forgetCooldowns();
            use("leopard_claws");
        });
        then(5, () -> onClient(() -> {
            var body = Costumes.of(Minecraft.getInstance().player);
            check("the move bends the sculpted arm: " + body.rightArm.xRot, Math.abs(body.rightArm.xRot) > 0.3);
            check("in first person his own head is not drawn", !body.head.visible && body.rightArm.visible);
        }));
        then(20, () -> {
            command("haki risveglia armament Dev1");
            use("busoshoku_koka");
        });
        shot("mano_armatura", 120, () -> {}, 3);
        then(1, () -> {
            use("busoshoku_koka");
            forgetCooldowns();
        });
    }

    /** L'armatura indossata si vede da umano e sparisce quando il corpo diventa un altro. */
    private void planArmor() {
        sideCamera(3.6, 0);
        then(5, () -> {
            command("haki risveglia armament Dev1");
            wear(Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS);
            face(-70);
        });
        for (Form form : new Form[]{Form.NONE, Form.LEOPARD_HYBRID, Form.LEOPARD_SLIM, Form.LEOPARD_BEAST, Form.GEAR_FOURTH, Form.KIRA_DIAMOND,
                Form.DORU_CHAMPION, Form.BARA_CAR, Form.AMARU, Form.DOKU_DEMON}) {
            then(1, () -> {
                // Il Gear 4 vive dell'Armatura.
                if (form == Form.GEAR_FOURTH) use("busoshoku_koka");
                Forms.set(player, form);
            });
            shot("indossa_" + form.name().toLowerCase(Locale.ROOT), 25, () -> {}, 3);
        }
        then(1, () -> {
            Forms.set(player, Form.NONE);
            wear(Items.AIR, Items.AIR, Items.AIR, Items.AIR);
            player.removeAllEffects();
        });
    }

    /** Che cosa gli fanno gli altri frutti: ghiaccio, cera, muco e i tagli di Ope, sul corpo scolpito. */
    private void planStates() {
        sideCamera(3.6, 0);
        then(5, () -> {
            face(-90);
            Fx.hold(player, FxSlot.STATUS, DoruFx.WAXED, FxPhase.LOOP, 1);
        });
        then(5, () -> onClient(() -> {
            var me = Minecraft.getInstance().player;
            check("whoever looks sees the wax", Waxed.isWaxed(me) && !Frozen.isFrozen(me));
        }));
        then(5, () -> Fx.hold(player, FxSlot.STATUS, HieFx.FROZEN, FxPhase.LOOP, 1));
        then(5, () -> onClient(() -> {
            var me = Minecraft.getInstance().player;
            check("and does not mistake ice for it", Frozen.isFrozen(me) && !Waxed.isWaxed(me));
        }));
        then(1, () -> Fx.release(player, FxSlot.STATUS));
        state("umano_cera", () -> Fx.hold(player, FxSlot.STATUS, DoruFx.WAXED, FxPhase.LOOP, 1));
        states("", Form.LEOPARD_HYBRID, -90, 130);
        states("intero_", Form.LEOPARD_BEAST, -55, 130);
    }

    private void states(String body, Form form, int... yaws) {
        then(5, () -> Forms.set(player, form));
        for (int yaw : yaws) {
            then(1, () -> face(yaw));
            state(body + "ghiaccio" + yaw, () -> Fx.hold(player, FxSlot.STATUS, HieFx.FROZEN, FxPhase.LOOP, 1.35f));
            state(body + "cera" + yaw, () -> Fx.hold(player, FxSlot.STATUS, DoruFx.WAXED, FxPhase.LOOP, 1.35f));
            state(body + "muco" + yaw, () -> Blows.burst(player, BetaFx.STUCK, null, 0.8f));
            state(body + "braccia" + yaw, () -> cut(Operated.Part.ARMS));
            state(body + "gambe" + yaw, () -> cut(Operated.Part.LEGS));
            state(body + "cuore" + yaw, () -> cut(Operated.Part.HEART));
        }
    }

    /** Il leopardo intero, scolpito: fermo, nero, al galoppo, in balzo, sulla preda e in prima persona. */
    private void planPaws() {
        sideCamera(3.2, 0);
        then(5, () -> {
            forgetCooldowns();
            hold(player, Items.AIR);
            Forms.set(player, Form.LEOPARD_BEAST);
        });
        for (int yaw : new int[]{-90, -50, 0, 135}) {
            then(1, () -> face(yaw));
            shot("intero_fermo" + yaw, 30, () -> {}, 3);
        }
        then(1, () -> onClient(() -> {
            var body = Costumes.of(Minecraft.getInstance().player);
            check("the whole leopard has a sculpted body", body != null && body.bone("jaw") != null);
        }));
        then(1, () -> {
            command("haki risveglia armament Dev1");
            use("busoshoku_koka");
            face(-50);
        });
        shot("intero_armatura", 120, () -> {}, 3);
        then(1, () -> onClient(() -> {
            Minecraft.getInstance().setCameraEntity(Minecraft.getInstance().player);
            Minecraft.getInstance().options.setCameraType(CameraType.FIRST_PERSON);
        }));
        shot("intero_mano_armatura", 20, () -> {}, 3);
        then(1, () -> use("busoshoku_koka"));
        shot("intero_mano", 40, () -> {}, 3);
        sideCamera(4, 4);
        then(1, () -> face(0));
        // Con la telecamera di lato i tasti non lo muovono: lo si spinge.
        shot("intero_galoppo", 5, () -> Ongoing.start(age -> {
            onClient(() -> Minecraft.getInstance().player.setDeltaMovement(0, -0.08, 0.32));
            return age > 28;
        }), 22);
        then(1, () -> onClient(() -> {
            var body = Costumes.of(Minecraft.getInstance().player);
            // La zampa in prima persona azzera la posa delle ossa principali: si guardano quelle sotto.
            check("running bends the legs", Stream.of("left_arm_low", "right_leg_low", "left_leg_low").anyMatch(leg -> body.bone(leg).xRot > 0.02));
        }));
        sideCamera(3.5, 1);
        then(10, () -> face(0));
        shot("intero_balzo", 5, () -> onClient(() -> Minecraft.getInstance().player.jumpFromGround()), 14);
        then(10, () -> target = loose(2));
        shot("intero_sbrana", 5, () -> use("leopard_maul"), 22);
        then(1, () -> {
            check("he still mauls: " + lost(), lost() >= 14);
            target.discard();
            forgetCooldowns();
        });
    }

    private void state(String name, Runnable start) {
        then(1, start);
        shot("stato_" + name, 40, () -> {}, 3);
        then(1, () -> {
            Fx.release(player, FxSlot.STATUS);
            player.removeData(operated());
        });
    }

    private void cut(Operated.Part part) {
        player.setData(operated(), 1 << part.ordinal());
    }

    @SuppressWarnings("unchecked")
    private static AttachmentType<Integer> operated() {
        return (AttachmentType<Integer>) NeoForgeRegistries.ATTACHMENT_TYPES.get(CrazyPiece.id("operated"));
    }

    private void wear(Item head, Item chest, Item legs, Item feet) {
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(head));
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(chest));
        player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(legs));
        player.setItemSlot(EquipmentSlot.FEET, new ItemStack(feet));
    }

    private void face(float yaw) {
        player.teleportTo(level, FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() + 0.5, yaw, 0);
    }

    private void planClaws() {
        sideCamera(6, 1);
        then(5, () -> {
            forgetCooldowns();
            Forms.set(player, Form.LEOPARD_HYBRID);
            target = tough(3);
        });
        shot("artigli", 5, () -> use("leopard_claws"), 24);
        then(1, () -> {
            check("three slashes: " + lost(), lost() >= 13);
            check("toward the prey he is faster", player.hasEffect(MobEffects.MOVEMENT_SPEED));
            player.setYRot(180);
        });
        then(20, () -> {
            check("away from it he is not", !player.hasEffect(MobEffects.MOVEMENT_SPEED));
            target.discard();
        });
        then(5, () -> {
            stand();
            forgetCooldowns();
            target = tough(7);
            use("leopard_claws");
        });
        then(20, () -> {
            check("claws are short", lost() == 0);
            target.discard();
        });
    }

    private void planPounce() {
        sideCamera(11, 6);
        then(5, () -> {
            forgetCooldowns();
            Forms.set(player, Form.LEOPARD_HYBRID);
            target = tough(12);
        });
        shot("balzo_carica", 5, () -> MoveUse.press(player, move("leopard_pounce")), 16);
        shot("balzo", 1, () -> MoveUse.release(player), 24);
        then(1, () -> {
            check("he lands on the prey: " + lost() + ", " + player.distanceTo(target), lost() > 5 && player.distanceTo(target) < 4);
            check("and pins it down", target.hasEffect(MobEffects.MOVEMENT_SLOWDOWN));
            target.discard();
        });
        then(5, () -> {
            stand();
            forgetCooldowns();
            fill(FLOOR.offset(-4, 1, 6), FLOOR.offset(4, 8, 6), Blocks.STONE.defaultBlockState());
            MoveUse.press(player, move("leopard_pounce"));
        });
        then(16, () -> MoveUse.release(player));
        then(30, () -> {
            check("a wall stops him: " + player.getZ(), player.getZ() < FLOOR.getZ() + 6 && level.noCollision(player));
            fill(FLOOR.offset(-4, 1, 6), FLOOR.offset(4, 8, 6), Blocks.AIR.defaultBlockState());
        });
    }

    private void planBite() {
        sideCamera(5, 2);
        then(5, () -> {
            forgetCooldowns();
            Forms.set(player, Form.LEOPARD_HYBRID);
            target = tough(3);
        });
        shot("morso", 5, () -> MoveUse.press(player, move("leopard_bite")), 20);
        then(1, () -> {
            check("the teeth hurt: " + lost(), lost() >= 6);
            target.teleportTo(target.getX() + 3, target.getY(), target.getZ() + 3);
        });
        then(14, () -> {
            check("wherever the prey goes he is there: " + player.distanceTo(target), player.distanceTo(target) < 2.5);
            MoveUse.release(player);
        });
        then(5, () -> target.discard());
    }

    private void planTail() {
        sideCamera(5, 2);
        then(5, () -> {
            forgetCooldowns();
            Forms.set(player, Form.LEOPARD_HYBRID);
            target = loose(4);
        });
        shot("coda", 5, () -> MoveUse.press(player, move("tail_grip")), 24);
        then(1, () -> {
            check("the tail pulls it close: " + player.distanceTo(target), player.distanceTo(target) < 3.6);
            target.setDeltaMovement(new Vec3(0, 0.1, 1.5));
        });
        then(14, () -> {
            check("it cannot get away: " + player.distanceTo(target), player.distanceTo(target) < 4);
            MoveUse.release(player);
        });
        then(8, () -> target.setDeltaMovement(new Vec3(0, 0.2, 2)));
        then(14, () -> {
            check("once released it can: " + player.distanceTo(target), player.distanceTo(target) > 4);
            target.discard();
        });
    }

    private void planSlim() {
        sideCamera(5, 0);
        then(1, () -> {
            Forms.set(player, Form.NONE);
            forgetCooldowns();
            use("kamie_bushin");
            check("only a hybrid can compress", Forms.of(player) == Form.NONE);
            Forms.set(player, Form.LEOPARD_HYBRID);
        });
        shot("kamie", 10, () -> use("kamie_bushin"), 18);
        then(1, () -> {
            check("compressed: smaller, " + player.getBbHeight(), Forms.of(player) == Form.LEOPARD_SLIM && player.getBbHeight() > 1.9 && player.getBbHeight() < 2.2);
            check("less life than the hybrid: " + player.getMaxHealth(), player.getMaxHealth() < 24);
            check("faster than the hybrid: " + player.getSpeed(), player.getSpeed() > 0.15);
            target = tough(3);
        });
        shot("kamie_artigli", 5, () -> use("leopard_claws"), 20);
        then(1, () -> {
            check("five quick slashes: " + lost(), lost() >= 15);
            target.discard();
        });
        shot("kaijo", 5, () -> use("kamie_bushin"), 16);
        then(1, () -> check("released, he is big again", Forms.of(player) == Form.LEOPARD_HYBRID && player.getBbHeight() > 2.3));
    }

    private void planMaul() {
        sideCamera(6, 2);
        then(5, () -> {
            forgetCooldowns();
            Forms.set(player, Form.LEOPARD_HYBRID);
            target = tough(2);
            use("leopard_maul");
        });
        then(20, () -> {
            check("only a leopard mauls", lost() == 0);
            target.discard();
            forgetCooldowns();
            Forms.set(player, Form.LEOPARD_BEAST);
            target = loose(2);
        });
        shot("sbranata", 8, () -> use("leopard_maul"), 30);
        then(1, () -> {
            standing = lost();
            check("four tears and the throw: " + standing, standing >= 14);
            check("the prey is hurled away: " + target.distanceTo(player), target.distanceTo(player) > 4);
            target.discard();
            forgetCooldowns();
            target = tough(2);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 9));
            use("leopard_maul");
        });
        then(24, () -> {
            check("on a pinned prey it hurts more: " + lost(), lost() > standing * 1.3);
            target.discard();
        });
    }

    private void planDash() {
        then(5, () -> {
            stand();
            forgetCooldowns();
            Forms.set(player, Form.NONE);
            use("leopard_dash");
        });
        then(8, () -> check("as a human he does not dash", player.getZ() < FLOOR.getZ() + 1.5));
        sideCamera(8, 5);
        then(5, () -> {
            forgetCooldowns();
            Forms.set(player, Form.LEOPARD_HYBRID);
            target = tough(8);
        });
        shot("scatto", 5, () -> use("leopard_dash"), 20);
        then(1, () -> {
            check("he dashes up to the prey: " + player.distanceTo(target), player.distanceTo(target) < 4);
            check("and slashes it: " + lost(), lost() >= 9);
            target.discard();
            stand();
            forgetCooldowns();
            Forms.set(player, Form.LEOPARD_BEAST);
            target = tough(6);
        });
        shot("scatto_leopardo", 5, () -> use("leopard_dash"), 18);
        then(1, () -> {
            check("a whole leopard can too: " + lost(), lost() >= 9);
            target.discard();
        });
    }

    private void planWheel() {
        sideCamera(10, 5);
        then(5, () -> {
            forgetCooldowns();
            Forms.set(player, Form.LEOPARD_BEAST);
            use("leopard_wheel");
        });
        then(12, () -> {
            check("only a hybrid makes the wheel", player.getZ() < FLOOR.getZ() + 1.5);
            forgetCooldowns();
            Forms.set(player, Form.LEOPARD_HYBRID);
            player.setHealth(player.getMaxHealth());
            target = tough(9);
        });
        shot("ruota", 5, () -> use("leopard_wheel"), 36);
        then(1, () -> {
            check("he lands ahead: " + (player.getZ() - FLOOR.getZ()), player.getZ() > FLOOR.getZ() + 5);
            check("the impact hurts: " + lost(), lost() >= 6);
            check("not him", player.getHealth() == player.getMaxHealth());
            target.discard();
        });
    }

    private void planBeast() {
        sideCamera(5, 0);
        then(1, this::forgetCooldowns);
        shot("leopardo", 5, () -> use("leopard_beast"), 24);
        then(1, () -> {
            check("he is a leopard", Forms.of(player) == Form.LEOPARD_BEAST);
            check("low enough for one block: " + player.getBbHeight(), player.getBbHeight() < 1);
            check("the extra life is gone: " + player.getMaxHealth(), player.getMaxHealth() < 28 && player.getHealth() <= player.getMaxHealth());
            check("the fastest: " + player.getSpeed(), player.getSpeed() > 0.18);
            target = tough(2);
            use("leopard_claws");
        });
        then(20, () -> {
            check("on four legs no claws", lost() == 0);
            target.discard();
            forgetCooldowns();
        });
        // Corre davvero: il galoppo si vede solo con il tasto premuto.
        shot("galoppo", 5, () -> onClient(() -> Minecraft.getInstance().options.keyUp.setDown(true)), 18);
        then(1, () -> onClient(() -> Minecraft.getInstance().options.keyUp.setDown(false)));
        then(5, () -> {
            var thunder = level.damageSources().source(ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("goro_lightning")));
            check("no immunity either", hit(thunder));
            player.teleportTo(level, FLOOR.getX() + 0.5, FLOOR.getY() + 9, FLOOR.getZ() + 0.5, 0, 0);
            player.setHealth(player.getMaxHealth());
        });
        then(50, () -> check("he lands on his feet", player.getHealth() == player.getMaxHealth()));
    }

    private void planViews() {
        view("leopardo_dietro", CameraType.THIRD_PERSON_BACK, Form.LEOPARD_BEAST);
        view("leopardo_davanti", CameraType.THIRD_PERSON_FRONT, Form.LEOPARD_BEAST);
        view("leopardo_prima_persona", CameraType.FIRST_PERSON, Form.LEOPARD_BEAST);
        view("ibrida_dietro", CameraType.THIRD_PERSON_BACK, Form.LEOPARD_HYBRID);
        view("ibrida_davanti", CameraType.THIRD_PERSON_FRONT, Form.LEOPARD_HYBRID);
        view("ibrida_prima_persona", CameraType.FIRST_PERSON, Form.LEOPARD_HYBRID);
        then(1, () -> check("the moves have cooled down", Cooldowns.left(player, move("leopard_claws")) == 0));
    }

    private void view(String name, CameraType from, Form form) {
        part(() -> {
            then(5, () -> {
                stand();
                Forms.set(player, form);
                onClient(() -> Minecraft.getInstance().setCameraEntity(Minecraft.getInstance().player));
                camera(from);
            });
            shot(name, 12, () -> {}, 3);
        }, name);
    }
}
