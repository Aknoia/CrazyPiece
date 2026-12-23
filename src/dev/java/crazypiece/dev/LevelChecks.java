package crazypiece.dev;

import com.mojang.authlib.GameProfile;
import com.mojang.serialization.Codec;
import crazypiece.CrazyPiece;
import crazypiece.combat.Defeat;
import crazypiece.combat.Defeats;
import crazypiece.data.WorldData;
import crazypiece.level.Experience;
import crazypiece.level.Reserve;
import crazypiece.level.SpendPoints;
import crazypiece.level.Stat;
import crazypiece.level.StatPoints;
import crazypiece.move.MoveUse;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.UUID;
import java.util.function.Consumer;

/** Prove di livello, statistiche e riserve, con {@code gradlew runCheckLevels}. */
final class LevelChecks extends Checks {
    private static final WorldData<Long> WORLD = WorldData.define("check", () -> 0L, Codec.LONG);

    private Mob target;
    private Defeat last;
    private double before;
    private double weak;

    LevelChecks() {
        Defeats.addListener(defeat -> last = defeat);
    }

    @Override
    void planFirstRun() {
        then(1, () -> prepare("cooldowns", "vigor_full_at", "spirit_full_at"));
        then(20, () -> {
            command("livello Dev1 1");
            command("azzera_tp Dev1");
            check("a new player is level 1 with vanilla health", level() == 1 && player.getMaxHealth() == 20);
            level.getServer().tickRateManager().setTickRate(60);
        });
        planKills();
        planPlayers();
        planPoints();
        planPower();
        planReserve();
        planDeath();
        planScreens();
        then(5, () -> {
            command("livello Dev1 30");
            command("xp Dev1 " + (total() + 7));
            command("azzera_tp Dev1");
            spend(Stat.RESISTANCE, 29);
        });
        then(5, () -> {
            player.setHealth(player.getMaxHealth());
            Reserve.SPIRIT.spend(player, 100);
            WORLD.set(level.getServer(), 5_000_000_000L);
            check("29 TP in resistance give more than 20 health", player.getHealth() > 31);
            finish();
        });
    }

    private void planKills() {
        kill("a husk gives the XP of its file", 6, EntityType.HUSK, mob -> hit(mob, player, 100));
        kill("a cow gives nothing", 0, EntityType.COW, mob -> hit(mob, player, 100));
        kill("a hostile mob that is not in the file is worth its health", 4, EntityType.SLIME, mob -> {
            ((Slime) mob).setSize(4, true);
            hit(mob, player, 100);
        });
        kill("two players share by damage, and overkill does not count", 3, EntityType.HUSK, mob -> {
            hit(mob, FakePlayerFactory.getMinecraft(level), rawFor(mob, 10));
            hit(mob, player, 1000);
        });
        kill("a mob killed by someone else gives nothing", 0, EntityType.HUSK, mob ->
                hit(mob, FakePlayerFactory.getMinecraft(level), 1000));
        kill("a mob from a spawner gives a quarter", 2, EntityType.HUSK, mob -> {
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.SPAWNER, null);
            hit(mob, player, 1000);
        });
        kill("the dragon is worth 1500 XP", 1500, EntityType.ENDER_DRAGON, mob -> hit(mob, player, 5000));
        then(5, () -> {
            command("xp Dev1 0");
            stand();
            target = spawn(3);
            hit(target, player, 5);
        });
        then(150, () -> {
            target.hurt(level.damageSources().onFire(), 1000);
            check("a mob that burns to death after a hit counts", total() == 6);
            target = spawn(3);
            hit(target, player, 5);
        });
        then(210, () -> {
            target.hurt(level.damageSources().onFire(), 1000);
            check("an old wound does not", total() == 6);
            target = spawn(3);
            target.setHealth(1);
            MoveUse.press(player, move("otebisha"));
        });
        then(30, () -> {
            MoveUse.release(player);
            check("a mob killed with a move gives XP", !target.isAlive() && total() == 12);
            command("xp Dev1 19");
            hit(spawn(3), player, 1000);
            check("20 XP make level 2 and the rest is kept", level() == 2 && Experience.of(player).gained() == 5
                    && Experience.of(player).needed() == 40);
            command("xp Dev1 2000000000");
            check("XP stop at the highest level", level() == 50 && Experience.of(player).gained() == 0
                    && Experience.of(player).needed() == 0);
        });
    }

    private void kill(String what, int expected, EntityType<? extends Mob> type, Consumer<Mob> attack) {
        then(2, () -> {
            command("xp Dev1 0");
            Mob mob = spawn(type, 6);
            attack.accept(mob);
            check(what + ": " + total(), total() == expected);
            mob.discard();
            level.getEntitiesOfClass(Slime.class, player.getBoundingBox().inflate(30)).forEach(Slime::discard);
        });
    }

    /** Anche un giocatore sconfitto ha un conto dei danni, ma non dà XP. */
    private void planPlayers() {
        then(2, () -> {
            command("xp Dev1 0");
            last = null;
            var loser = rival("Loser", 6);
            var helper = rival("Helper", 8);
            wound(loser, helper, 4);
            wound(loser, player, 1000);
            float left = loser.getMaxHealth() - 1;
            check("a defeated player tells who did how much: " + (last == null ? null : last.shares()), last != null && last.loser() == loser
                    && Math.abs(last.shares().get(helper) - 4 / left) < 0.01 && Math.abs(last.shares().get(player) - (1 - 4 / left)) < 0.01);
            check("and gives no XP", total() == 0);
            last = null;
            loser.setHealth(20);
            wound(loser, loser, 1000);
            check("nobody defeats themselves", last == null);
            leave(loser);
            leave(helper);
        });
    }

    private static void wound(Player hurt, Player attacker, float amount) {
        hurt.invulnerableTime = 0;
        hurt.hurt(hurt.level().damageSources().source(DamageTypes.GENERIC_KILL, attacker), amount);
    }

    /** I TP passano dal pacchetto vero, quello che manda il pulsante. */
    private void planPoints() {
        then(1, () -> {
            command("livello Dev1 1");
            command("livello Dev1 11");
            check("ten levels give 30 TP and raise no stat", StatPoints.free(player) == 30 && StatPoints.of(player).spent().isEmpty()
                    && player.getMaxHealth() == 20 && ratio(Attributes.MOVEMENT_SPEED) == 1);
            spend(Stat.RESISTANCE, 1);
        });
        then(5, () -> {
            check("one TP raises one stat by one point", StatPoints.of(player).in(Stat.RESISTANCE) == 1 && StatPoints.free(player) == 29
                    && Math.abs(player.getMaxHealth() - 20.4) < 0.01 && ratio(Attributes.MOVEMENT_SPEED) == 1);
            spend(Stat.RESISTANCE, -5);
            spend(Stat.AGILITY, 1000);
        });
        then(5, () -> {
            check("nobody spends more TP than they have", StatPoints.of(player).in(Stat.RESISTANCE) == 1
                    && StatPoints.of(player).in(Stat.AGILITY) == 29 && StatPoints.free(player) == 0);
            command("livello Dev1 50");
            spend(Stat.AGILITY, 1000);
        });
        then(5, () -> {
            check("a stat stops at its maximum", StatPoints.of(player).in(Stat.AGILITY) == 50 && StatPoints.free(player) == 147 - 51);
            spend(Stat.SPIRIT, 10);
        });
        then(5, () -> {
            check("spirit raises both reserves: " + Reserve.VIGOR.left(player) + ", " + Reserve.SPIRIT.left(player),
                    Reserve.VIGOR.left(player) == 140 && Reserve.SPIRIT.left(player) == 140);
            // Un salvataggio di quando il Vigore era una statistica a parte.
            var saved = player.saveWithoutId(new CompoundTag());
            saved.getCompound("neoforge:attachments").getCompound("crazypiece:stat_points").putInt("vigor", 30);
            var old = new FakePlayer(level, new GameProfile(UUID.nameUUIDFromBytes("old".getBytes()), "Old"));
            old.load(saved);
            check("TP once in vigor come back free, the others stay", StatPoints.of(old).in(Stat.AGILITY) == 50
                    && StatPoints.of(old).in(Stat.SPIRIT) == 10 && StatPoints.free(old) == 147 - 61);
            command("livello Dev1 2");
            check("losing levels gives every TP back", StatPoints.free(player) == 3 && player.getMaxHealth() == 20
                    && ratio(Attributes.MOVEMENT_SPEED) == 1);
        });
    }

    private static void spend(Stat stat, int count) {
        onClient(() -> PacketDistributor.sendToServer(new SpendPoints(stat, count)));
    }

    /** Lo stesso colpo e la stessa mossa con 0 e 50 TP. */
    private void planPower() {
        for (int points : new int[]{0, 50}) {
            then(40, () -> {
                command("livello Dev1 50");
                command("azzera_tp Dev1");
                spend(Stat.STRENGTH, points);
                stand();
                hold(player, Items.IRON_SWORD);
                target = tough(2);
            });
            then(30, () -> {
                player.attack(target);
                double done = 1000 - target.getHealth();
                if (points == 0) weak = done;
                else check("a sword hits about twice as hard with 50 TP: " + weak + " -> " + done, done > weak * 1.8 && done < weak * 2.4);
                target.discard();
                hold(player, Items.AIR);
            });
        }
        for (int points : new int[]{0, 50}) {
            then(20, () -> {
                spend(Stat.FRUIT_POWER, points);
                player.removeData(NeoForgeRegistries.ATTACHMENT_TYPES.get(CrazyPiece.id("cooldowns")));
                stand();
                target = tough(3);
            });
            then(5, () -> MoveUse.press(player, move("otebisha")));
            then(20, () -> {
                MoveUse.release(player);
                double done = 1000 - target.getHealth();
                if (points == 0) weak = done;
                else check("a fruit move too: " + weak + " -> " + done, done > weak * 1.5 && done < weak * 2.4);
                target.discard();
            });
        }
        then(1, () -> {
            command("azzera_tp Dev1");
            spend(Stat.RESISTANCE, 50);
            spend(Stat.AGILITY, 50);
        });
        then(5, () -> {
            check("50 TP give health, armor, speed and jump", Math.abs(player.getMaxHealth() - 40) < 0.01
                    && player.getArmorValue() == 5 && ratio(Attributes.MOVEMENT_SPEED) > 1.19 && ratio(Attributes.JUMP_STRENGTH) > 1.19);
            onClient(() -> check("the client knows level, TP and health", Experience.of(Minecraft.getInstance().player).level() == 50
                    && StatPoints.free(Minecraft.getInstance().player) == 47 && Minecraft.getInstance().player.getMaxHealth() > 39));
        });
    }

    private void planReserve() {
        then(1, () -> {
            level.getServer().tickRateManager().setTickRate(20);
            command("livello Dev1 1");
            hold(player, Items.STICK);
            MoveUse.press(player, TrialMove.DASH);
        });
        then(5, () -> {
            MoveUse.release(player);
            double left = Reserve.VIGOR.left(player);
            check("the trial move spends vigor: " + left, left > 60 && left < 80);
            check("a reserve refuses what it cannot pay", !Reserve.VIGOR.spend(player, 90) && Reserve.VIGOR.left(player) >= left);
            Reserve.SPIRIT.spend(player, 50);
        });
        then(3, () -> {
            onClient(() -> check("the client sees both reserves", Reserve.VIGOR.fraction(Minecraft.getInstance().player) < 1
                    && Reserve.SPIRIT.fraction(Minecraft.getInstance().player) < 0.6));
            command("xp Dev1 235");
            file("record", true);
        });
        then(8, () -> {
            file("record", false);
            level.getServer().tickRateManager().setTickRate(60);
        });
        then(150, () -> check("vigor comes back on its own", Reserve.VIGOR.fraction(player) == 1));
        then(1, () -> {
            stand();
            hold(player, Items.AIR);
            level.getServer().tickRateManager().setTickRate(20);
        });
    }

    private void planDeath() {
        then(5, () -> {
            command("livello Dev1 40");
            before = total();
            spend(Stat.RESISTANCE, 40);
        });
        then(5, () -> player.kill());
        then(30, () -> onClient(() -> {
            Minecraft.getInstance().player.respawn();
            Minecraft.getInstance().setScreen(null);
        }));
        then(30, () -> {
            check("level and stats survive death, with full health", total() == before && level() == 40
                    && player.getMaxHealth() > 35 && player.getHealth() == player.getMaxHealth());
            player.setHealth(33);
            // La stessa strada di chi torna dall'End dopo i titoli di coda.
            player.connection.player = level.getServer().getPlayerList().respawn(player, true, Entity.RemovalReason.CHANGED_DIMENSION);
        });
        then(20, () -> check("coming back from the End keeps health above 20: " + player.getHealth(), player.getHealth() >= 33));
    }

    private void planScreens() {
        then(5, () -> {
            stand();
            command("livello Dev1 12");
            command("azzera_tp Dev1");
            spend(Stat.STRENGTH, 7);
            spend(Stat.RESISTANCE, 10);
            command("xp Dev1 " + (total() + 95));
        });
        then(5, () -> {
            onClient(() -> {
                openTab("stats");
                GuiChecks.panels().stream().flatMap(panel -> GuiChecks.buttons(panel).stream())
                        .filter(button -> button.getMessage().equals(Component.translatable("screen.crazypiece.stats.add",
                                Component.translatable("stat.crazypiece.strength")))).findFirst().orElseThrow().onPress();
            });
            file("record", true);
        });
        then(8, () -> {
            check("the + button spends one TP", StatPoints.of(player).in(Stat.STRENGTH) == 8 && StatPoints.free(player) == 15);
            file("record", false);
            onClient(() -> Minecraft.getInstance().setScreen(null));
        });
    }

    @Override
    void planSecondRun() {
        then(0, () -> {
            check("a fact about the world is saved", WORLD.get(level.getServer()) == 5_000_000_000L);
            check("spent TP are saved", StatPoints.of(player).in(Stat.RESISTANCE) == 29 && StatPoints.free(player) == 58);
            check("level and XP are saved", level() == 30 && Experience.of(player).gained() == 7);
            check("health above 20 is saved: " + player.getHealth(), player.getHealth() > 31 && player.getHealth() <= player.getMaxHealth());
            check("the reserve is saved", Reserve.SPIRIT.fraction(player) < 1);
            check("modifiers are not added twice", Math.abs(player.getMaxHealth() - 31.6) < 0.01);
            onClient(() -> check("the client knows the level at login", Experience.of(Minecraft.getInstance().player).level() == 30));
        });
        then(5, this::finish);
    }

    private int level() {
        return Experience.of(player).level();
    }

    private int total() {
        return Experience.of(player).total();
    }

    private double ratio(Holder<Attribute> attribute) {
        return player.getAttributeValue(attribute) / player.getAttributeBaseValue(attribute);
    }

    private static void hit(Mob mob, Player attacker, float amount) {
        mob.invulnerableTime = 0;
        mob.hurt(mob.level().damageSources().playerAttack(attacker), amount);
    }

    /** Il colpo che, tolta l'armatura naturale, fa circa questo danno. */
    private static float rawFor(Mob mob, float wanted) {
        float raw = wanted;
        while (CombatRules.getDamageAfterAbsorb(mob, raw, mob.damageSources().generic(), mob.getArmorValue(),
                (float) mob.getAttributeValue(Attributes.ARMOR_TOUGHNESS)) < wanted) raw += 0.01f;
        return raw;
    }

    private Mob tough(int distance) {
        Mob mob = spawn(distance);
        mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);
        mob.setHealth(1000);
        return mob;
    }
}