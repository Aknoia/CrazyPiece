package crazypiece.dev;

import crazypiece.client.haki.Presences;
import crazypiece.combat.Unconscious;
import crazypiece.CrazyPiece;
import crazypiece.fruit.DevilFruit;
import crazypiece.fx.FxHolds;
import crazypiece.fx.FxSlot;
import crazypiece.haki.Haki;
import crazypiece.haki.HakiForm;
import crazypiece.haki.HakiType;
import crazypiece.level.Reserve;
import crazypiece.move.Move;
import crazypiece.move.Moves;
import crazypiece.move.MoveUse;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.registries.NeoForgeRegistries;


/** Prove dell'Ambizione, con {@code gradlew runCheckHaki}. Un mob risvegliato fa la parte dell'avversario. */
final class HakiChecks extends Checks {
    private Mob target;
    private Mob other;
    private FakePlayer rogia;
    private double before;

    @Override
    void planFirstRun() {
        then(1, () -> prepare("haki", "cooldowns", "spirit_full_at"));
        then(20, () -> {
            level.getServer().tickRateManager().setTickRate(40);
            DevilFruit.removeFrom(player);
            command("livello Dev1 1");
            command("azzera_tp Dev1");
        });
        planAwakening();
        planArmament();
        planRogia();
        planExhaustion();
        planTechniques();
        planObservation();
        planConqueror();
        planUnconsciousPlayer();
        planScreens();
        planDeath();
        then(5, () -> {
            Reserve.SPIRIT.drain(player, 1000, 0);
            finish();
        });
    }

    // ---- risveglio ----

    private void planAwakening() {
        fight("a narrow win below level 10 awakens nothing", 9, 4, EntityType.HUSK, null);
        fight("an easy win awakens nothing", 10, 20, EntityType.HUSK, null);
        fight("a cow is not a fight", 10, 4, EntityType.COW, null);
        fight("a narrow win at level 10 awakens Observation", 10, 4, EntityType.HUSK, HakiType.OBSERVATION);
        fight("Armament needs level 15", 14, 4, EntityType.HUSK, null);
        fight("the next narrow win awakens Armament", 15, 4, EntityType.HUSK, HakiType.ARMAMENT);
        fight("a narrow win is not enough for the King", 35, 4, EntityType.HUSK, null);
        // Gli XP arrivano prima del risveglio: un Wither ucciso al 34 porterebbe già oltre il 35.
        fight("a great feat at a low level is not enough either", 20, 20, EntityType.WITHER, null);
        fight("a Wither at level 35 awakens the King", 35, 20, EntityType.WITHER, HakiType.CONQUEROR);
        then(3, () -> {
            check("advanced forms follow the level", HakiForm.EMISSION.isKnown(player) && HakiForm.FUTURE_SIGHT.isKnown(player)
                    && !HakiForm.CONQUEROR_COAT.isKnown(player) && Moves.of(player).size() == 5);
            command("livello Dev1 50");
            check("level 50 knows all six moves", Moves.of(player).size() == 6);
            onClient(() -> check("the client knows the same moves", Moves.of(Minecraft.getInstance().player).size() == 6));
        });
    }

    private void fight(String what, int at, float health, EntityType<? extends Mob> enemy, HakiType expected) {
        then(3, () -> {
            command("livello Dev1 " + at);
            stand();
            player.setHealth(health);
            int known = known();
            Mob mob = spawn(enemy, 5);
            mob.hurt(level.damageSources().playerAttack(player), 100000);
            check(what, known() == known + (expected == null ? 0 : 1) && (expected == null || Haki.knows(player, expected)));
            mob.discard();
            stand();
        });
    }

    private int known() {
        int known = 0;
        for (HakiType type : HakiType.values()) if (Haki.knows(player, type)) known++;
        return known;
    }

    // ---- Armatura ----

    private void planArmament() {
        then(60, () -> {
            stand();
            restore();
            command("livello Dev1 40");
            target = tough(2);
            before = blow(target, player, 10);
            use("busoshoku_koka");
        });
        then(15, () -> {
            double coated = blow(target, player, 10);
            check("coated blows hurt more: " + before + " -> " + coated, coated > before * 1.25 && coated < before * 1.35);
            check("others can see the coating", player.getData(FxHolds.TYPE).active().isEmpty() && Haki.isActive(player, HakiType.ARMAMENT));
            onClient(() -> check("the client knows who is coated", Haki.isActive(Minecraft.getInstance().player, HakiType.ARMAMENT)));
            double taken = received(target, 10);
            check("the coating halves a plain blow: " + taken, Math.abs(taken - 5) < 0.1);
            awaken(target, HakiType.ARMAMENT);
            MoveUse.press(target, move(target, "busoshoku_koka"));
            taken = received(target, 10);
            check("against a stronger will it only softens it: " + taken, Math.abs(taken - 10 * 1.3 * 0.8) < 0.1);
            other = spawn(3);
            awaken(other, HakiType.ARMAMENT);
            MoveUse.press(other, move(other, "busoshoku_koka"));
            taken = received(other, 10);
            check("a weaker will adds nothing: " + taken, Math.abs(taken - 5) < 0.1);
            other.discard();
            before = Reserve.SPIRIT.left(player);
            received(target, 10);
            check("every blow costs Haki", Reserve.SPIRIT.left(player) < before);
        });
        shot("armatura", 5, () -> {
            target.discard();
            hold(player, Items.IRON_SWORD);
            camera(CameraType.THIRD_PERSON_FRONT);
        }, 4);
        shot("armatura_prima_persona", 5, () -> camera(CameraType.FIRST_PERSON), 3);
        then(1, () -> {
            hold(player, Items.AIR);
            before = Reserve.SPIRIT.left(player);
        });
        then(60, () -> {
            check("keeping it on drains and does not recharge", Reserve.SPIRIT.left(player) < before - 1);
            use("busoshoku_koka");
            before = Reserve.SPIRIT.left(player);
        });
        then(40, () -> {
            check("it recharges once off", !Haki.isActive(player, HakiType.ARMAMENT) && Reserve.SPIRIT.left(player) > before + 1);
            restore();
        });
        shot("armatura_accensione", 10, () -> {
            camera(CameraType.THIRD_PERSON_FRONT);
            use("busoshoku_koka");
        }, 14);
        shot("armatura_colpo", 5, () -> {
            camera(CameraType.THIRD_PERSON_BACK);
            target = tough(2);
            player.swing(InteractionHand.MAIN_HAND, true);
            blow(target, player, 6);
        }, 8);
        then(1, () -> {
            target.discard();
            camera(CameraType.FIRST_PERSON);
            use("busoshoku_koka");
        });
    }

    /** Il "fatto quando" della fase: contro un Rogia l'Armatura serve, e quando finisce si è scoperti. */
    private void planRogia() {
        then(20, () -> {
            stand();
            restore();
            rogia = rival(DevilFruit.MERA, 3);
            check("a bare fist passes through a Rogia", DevilFruit.of(rogia) == DevilFruit.MERA && blow(rogia, player, 6) == 0);
            use("busoshoku_koka");
            check("a coated fist touches it", blow(rogia, player, 4) > 0);
        });
        then(5, () -> {
            for (int i = 0; i < 200 && Haki.isActive(player, HakiType.ARMAMENT); i++) {
                rogia.setHealth(20);
                blow(rogia, player, 1);
            }
            check("fighting on uses up the Haki", Haki.exhaustedTicks(player) > 0 && !Haki.isActive(player, HakiType.ARMAMENT));
            check("and the Rogia is out of reach again", blow(rogia, player, 6) == 0);
        });
    }

    private void planExhaustion() {
        shot("esaurito", 1, () -> camera(CameraType.THIRD_PERSON_FRONT), 12);
        then(1, () -> {
            camera(CameraType.FIRST_PERSON);
            leave(rogia);
            use("busoshoku_koka");
            check("nothing turns on while exhausted", !Haki.isActive(player, HakiType.ARMAMENT));
            check("exhaustion lasts about thirty seconds", Haki.exhaustedTicks(player) > 550 && Haki.exhaustedTicks(player) <= 600);
            level.getServer().tickRateManager().setTickRate(200);
        });
        then(610, () -> {
            level.getServer().tickRateManager().setTickRate(40);
            use("busoshoku_koka");
            check("then it works again", Haki.exhaustedTicks(player) == 0 && Haki.isActive(player, HakiType.ARMAMENT));
        });
        then(15, () -> {
            use("busoshoku_koka");
            restore();
        });
    }

    private void planTechniques() {
        shot("emissione", 10, () -> {
            stand();
            restore();
            target = spawn(9);
            other = spawn(20);
            MoveUse.press(player, move(player, "ryuo"));
        }, 17);
        shot("emissione_colpo", 0, () -> {
            check("charging shows on the arm", player.getData(FxHolds.TYPE).active().containsKey(FxSlot.MOVE));
            MoveUse.release(player);
        }, 12);
        then(1, () -> {
            check("the emission hits without touching: " + target.getHealth(), target.getHealth() < target.getMaxHealth());
            check("but not beyond its reach", other.getHealth() == other.getMaxHealth());
            target.discard();
            other.discard();
        });
        then(10, () -> {
            restore();
            target = tough(2);
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                target.setItemSlot(slot, new ItemStack(slot == EquipmentSlot.HEAD ? Items.NETHERITE_HELMET : slot == EquipmentSlot.CHEST
                        ? Items.NETHERITE_CHESTPLATE : slot == EquipmentSlot.LEGS ? Items.NETHERITE_LEGGINGS : Items.NETHERITE_BOOTS));
            }
            use("naibu_hakai");
            check("internal destruction does not start without Armament", !Haki.isInternal(player));
            use("busoshoku_koka");
        });
        shot("distruzione_accensione", 15, () -> {
            before = blow(target, player, 10);
            target.setHealth(1000);
            use("naibu_hakai");
            check("over Armament it does", Haki.isInternal(player));
            camera(CameraType.THIRD_PERSON_FRONT);
            target.moveTo(target.getX(), target.getY(), target.getZ() + 6);
        }, 16);
        shot("distruzione_interna", 2, () -> {
            onClient(() -> check("the client sees the red over the black", Haki.isInternal(Minecraft.getInstance().player)));
            camera(CameraType.THIRD_PERSON_BACK);
            target.moveTo(FLOOR.getX() + 1.5, FLOOR.getY() + 1, FLOOR.getZ() + 2.5);
            double first = blow(target, player, 10);
            check("internal destruction makes coated blows stronger: " + before + " -> " + first, first > before * 1.2);
            before = first + blow(target, player, 10);
        }, 16);
        then(1, () -> {
            double inside = 1000 - target.getHealth() - before;
            check("one blow a second breaks from the inside, whatever the armor: " + inside, Math.abs(inside - 7) < 0.5);
            target.discard();
        });
        shot("distruzione_prima_persona", 5, () -> camera(CameraType.FIRST_PERSON), 3);
        shot("distruzione_spada", 1, () -> hold(player, Items.IRON_SWORD), 20);
        then(1, () -> {
            hold(player, Items.AIR);
            use("busoshoku_koka");
            check("it goes out with Armament", !Haki.isInternal(player));
            use("busoshoku_koka");
            check("and does not come back by itself", !Haki.isInternal(player));
            use("naibu_hakai");
            use("naibu_hakai");
            check("it can go out alone", !Haki.isInternal(player) && Haki.isActive(player, HakiType.ARMAMENT));
        });
        // La stessa onda, prima con la sola Armatura e poi con la distruzione interna.
        double[] waves = new double[2];
        for (int i = 0; i < 2; i++) {
            int round = i;
            then(10, () -> {
                stand();
                restore();
                if (round == 1) use("naibu_hakai");
                target = tough(5);
                before = target.getHealth();
                MoveUse.press(player, move(player, "ryuo"));
            });
            then(18, () -> MoveUse.release(player));
            then(12, () -> {
                waves[round] = before - target.getHealth();
                target.discard();
            });
        }
        then(1, () -> {
            double ratio = waves[1] / waves[0];
            check("the wave gets the bonus once: " + waves[0] + " -> " + waves[1], ratio > 1.15 && ratio < 1.35);
            use("busoshoku_koka");
        });
    }
    // ---- Percezione ----

    private void planObservation() {
        shot("percezione", 10, () -> {
            stand();
            restore();
            fill(FLOOR.offset(-4, 1, 5), FLOOR.offset(4, 4, 5), Blocks.STONE_BRICKS.defaultBlockState());
            target = spawn(8);
            other = spawn(EntityType.COW, 11);
            target.setAggressive(true);
            use("kenbunshoku");
        }, 16);
        then(5, () -> {
            onClient(() -> {
                var client = Minecraft.getInstance();
                check("presences are felt through a wall", Presences.isSensed(client.level.getEntity(target.getId()))
                        && client.shouldEntityAppearGlowing(client.level.getEntity(other.getId())));
                check("intent has another color", Presences.color(client.level.getEntity(target.getId()))
                        != Presences.color(client.level.getEntity(other.getId())));
            });
        });
        then(5, () -> {
            other.discard();
            fill(FLOOR.offset(-4, 1, 5), FLOOR.offset(4, 4, 5), Blocks.AIR.defaultBlockState());
            target.moveTo(FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() + 2.5);
            other = spawn(3);
            before = Reserve.SPIRIT.left(player);
            check("a blow is avoided", received(target, 5) == 0);
            check("and it costs Haki", Reserve.SPIRIT.left(player) < before - 7);
            check("a second one in the same moment is not", received(other, 5) > 0);
        });
        shot("schivata", 25, () -> {
            camera(CameraType.THIRD_PERSON_FRONT);
            stand();
            received(target, 5);
        }, 10);
        then(15, () -> {
            camera(CameraType.FIRST_PERSON);
            stand();
            MoveUse.press(player, move(player, "ryuo"));
            check("busy with a move, it lands", received(target, 5) > 0);
            MoveUse.release(player);
            other.discard();
        });
        then(25, () -> {
            stand();
            restore();
            check("calm before the arrow", !Haki.isShaken(player));
            before = Reserve.SPIRIT.left(player);
            var arrow = new Arrow(level, target, new ItemStack(Items.ARROW), null);
            target.moveTo(FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() + 20.5);
            arrow.setPos(player.getX(), player.getEyeY() + 0.3, player.getZ() + 18);
            arrow.shoot(0, 0.23, -1, 1.4f, 0);
            level.addFreshEntity(arrow);
        });
        shot("visione", 1, () -> {}, 22);
        then(1, () -> {
            check("an arrow is avoided", player.getHealth() == player.getMaxHealth() && Reserve.SPIRIT.left(player) < before - 7);
            stand();
            command("haki recupera Dev1");
            // Le esplosioni non si evitano: servono a perdere la calma.
            player.invulnerableTime = 0;
            player.hurt(level.damageSources().explosion(target, target), 8);
            check("many wounds at once shake the calm", Haki.isShaken(player));
            check("and then nothing is avoided", received(target, 2) > 0);
        });
        shot("calma_persa", 2, () -> {}, 3);
        then(110, () -> {
            stand();
            check("calm comes back", !Haki.isShaken(player) && received(target, 5) == 0);
            use("kenbunshoku");
            target.discard();
        });
    }

    // ---- Re ----

    private void planConqueror() {
        Mob[] golem = new Mob[1];
        shot("re_carica", 15, () -> {
            stand();
            restore();
            camera(CameraType.THIRD_PERSON_BACK);
            target = spawn(6);
            target.setNoAi(false);
            other = EntityType.CREEPER.create(level);
            other.moveTo(FLOOR.getX() + 5.5, FLOOR.getY() + 1, FLOOR.getZ() + 7.5);
            level.addFreshEntity(other);
            golem[0] = spawn(EntityType.IRON_GOLEM, 9);
            MoveUse.press(player, move(player, "haoshoku"));
        }, 28);
        shot("re_scoppio", 0, () -> MoveUse.release(player), 26);
        then(1, () -> {
            check("the weak faint and stay alive", Unconscious.is(target) && Unconscious.is(other)
                    && target.getHealth() == target.getMaxHealth());
            check("a golem worth more than half does not", !Unconscious.is(golem[0]));
            check("nobody is hurt", golem[0].getHealth() == golem[0].getMaxHealth());
            before = target.getX() + target.getZ();
            camera(CameraType.FIRST_PERSON);
        });
        then(30, () -> {
            check("who fainted does not move", Math.abs(target.getX() + target.getZ() - before) < 0.05);
            blow(target, player, 2);
            check("a blow wakes them", !Unconscious.is(target) && !target.getData(FxHolds.TYPE).active().containsKey(FxSlot.STATUS));
            check("a fainted creeper does not blow up", other.isAlive());
            target.discard();
            other.discard();
            golem[0].discard();
        });
        clash("a stronger king breaks the burst", 1000, false);
        clash("a weaker king gives way", 80, true);
        shot("re_rivestimento", 40, () -> {
            command("livello Dev1 50");
            stand();
            restore();
            before = player.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE);
            use("haoshoku_coat");
            use("busoshoku_koka");
            camera(CameraType.THIRD_PERSON_FRONT);
        }, 16);
        then(1, () -> check("the coating reaches without touching", player.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE) == before + 2
                && player.getData(FxHolds.TYPE).active().containsKey(FxSlot.AURA)));
        shot("re_rivestimento_scontro", 1, () -> {
            camera(CameraType.THIRD_PERSON_BACK);
            target = tough(3);
            awaken(target, HakiType.CONQUEROR);
            MoveUse.press(target, move(target, "haoshoku_coat"));
            double done = blow(target, player, 10);
            check("two coated kings clash: " + done, done > 15);
        }, 14);
        then(1, () -> {
            use("haoshoku_coat");
            use("busoshoku_koka");
            target.discard();
            camera(CameraType.FIRST_PERSON);
        });
        then(1, () -> check("turning it off gives the reach back",
                player.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE) == before));
    }

    /** L'avversario sta già caricando la sua esplosione quando parte quella del giocatore. */
    private void clash(String what, double rivalHealth, boolean playerWins) {
        then(40, () -> {
            stand();
            restore();
            camera(CameraType.THIRD_PERSON_BACK);
            target = spawn(7);
            target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(rivalHealth);
            awaken(target, HakiType.CONQUEROR);
            MoveUse.press(target, move(target, "haoshoku"));
            other = spawn(4);
            other.moveTo(other.getX() + 3, other.getY(), other.getZ());
            MoveUse.press(player, move(player, "haoshoku"));
        });
        shot(playerWins ? "scontro_vinto" : "scontro_perso", 26, () -> MoveUse.release(player), 18);
        then(1, () -> {
            check(what, Unconscious.is(other) == playerWins && MoveUse.isUsing(target, move(target, "haoshoku")) != playerWins);
            target.discard();
            other.discard();
            camera(CameraType.FIRST_PERSON);
        });
    }

    private void planUnconsciousPlayer() {
        then(30, () -> {
            stand();
            command("livello Dev1 10");
            target = tough(5);
            awaken(target, HakiType.CONQUEROR);
            MoveUse.press(target, move(target, "haoshoku"));
        });
        shot("svenuto", 26, () -> {
            MoveUse.release(target);
            check("a weak player faints too", Unconscious.is(player));
            camera(CameraType.THIRD_PERSON_FRONT);
        }, 14);
        shot("svenuto_prima_persona", 1, () -> camera(CameraType.FIRST_PERSON), 3);
        then(1, () -> {
            use("kenbunshoku");
            check("and cannot use moves", !Haki.isActive(player, HakiType.OBSERVATION));
        });
        then(90, () -> {
            check("five seconds later they are up", !Unconscious.is(player) && player.getData(FxHolds.TYPE).active().isEmpty());
            target.discard();
        });
    }

    private void planScreens() {
        shot("pagina", 5, () -> {
            command("livello Dev1 30");
            onClient(() -> openTab("haki"));
        }, 4);
        shot("mosse", 1, () -> onClient(() -> openTab("moves")), 4);
        then(1, () -> onClient(() -> Minecraft.getInstance().setScreen(null)));
    }

    private void planDeath() {
        then(5, () -> {
            command("livello Dev1 50");
            restore();
            use("busoshoku_koka");
            player.kill();
        });
        then(30, () -> onClient(() -> {
            Minecraft.getInstance().player.respawn();
            Minecraft.getInstance().setScreen(null);
        }));
        then(30, () -> check("awakenings survive death, the coating does not", known() == 3 && Haki.active(player).isEmpty()));
    }

    @Override
    void planSecondRun() {
        then(0, () -> {
            check("awakenings are saved", known() == 3);
            check("what was spent is saved", Reserve.SPIRIT.fraction(player) < 0.9);
            onClient(() -> check("the client knows them at login", Haki.knows(Minecraft.getInstance().player, HakiType.CONQUEROR)));
        });
        then(5, this::finish);
    }

    // ---- aiuti ----

    private static Move move(LivingEntity who, String name) {
        return Moves.find(who, name).orElseThrow();
    }

    private void restore() {
        command("haki recupera Dev1");
        for (String name : new String[]{"cooldowns", "spirit_full_at"}) {
            player.removeData(NeoForgeRegistries.ATTACHMENT_TYPES.get(CrazyPiece.id(name)));
        }
    }

    private void awaken(LivingEntity who, HakiType type) {
        command("haki risveglia " + type.getSerializedName() + " " + who.getUUID());
    }

    /** Quanta vita toglie un pugno del giocatore. */
    private static double blow(LivingEntity victim, LivingEntity attacker, float amount) {
        float health = victim.getHealth();
        victim.invulnerableTime = 0;
        victim.hurt(victim.level().damageSources().playerAttack((Player) attacker), amount);
        return health - victim.getHealth();
    }

    /** Quanta vita toglie al giocatore il pugno di un mob, senza ucciderlo. */
    private double received(Mob attacker, float amount) {
        player.setHealth(player.getMaxHealth());
        player.invulnerableTime = 0;
        player.hurt(level.damageSources().mobAttack(attacker), amount);
        double lost = player.getMaxHealth() - player.getHealth();
        player.setHealth(player.getMaxHealth());
        return lost;
    }

    private Mob tough(int distance) {
        Mob mob = spawn(distance);
        mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);
        mob.setHealth(1000);
        return mob;
    }
}
