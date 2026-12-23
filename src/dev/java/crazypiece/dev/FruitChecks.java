package crazypiece.dev;

import crazypiece.CrazyPiece;
import crazypiece.client.ChargeHud;
import crazypiece.fruit.DevilFruit;
import crazypiece.move.Cooldowns;
import crazypiece.move.Move;
import crazypiece.move.MoveUse;
import crazypiece.move.Moves;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.stream.Stream;

/**
 * Le prove uguali per ogni frutto: mosse note, corpo da Rogia, foto di lato di ogni mossa, pagine, mare, morte e
 * salvataggio. Il frutto aggiunge le sue in {@link #planMoves()}.
 */
abstract class FruitChecks extends Checks {
    static final float TOUGH = 1000;
    private static final String[] SAVED = {"quick_slots", "cooldowns", "form", "haki", "experience", "stat_points"};

    private final DevilFruit fruit;
    private final boolean rogia;
    private final String[] saved;
    Mob target;
    private Entity side;

    /** @param saved i dati propri del frutto da azzerare prima di cominciare */
    FruitChecks(DevilFruit fruit, boolean rogia, String... saved) {
        this.fruit = fruit;
        this.rogia = rogia;
        this.saved = Stream.of(SAVED, saved).flatMap(Stream::of).toArray(String[]::new);
    }

    /** Le prove che valgono solo per questo frutto. */
    abstract void planMoves();

    @Override
    final void planFirstRun() {
        // Un giro interrotto può aver lasciato il giocatore morto.
        then(1, () -> {
            if (!player.isAlive()) respawn();
        });
        then(40, () -> prepare(fruit, saved));
        then(80, () -> {
            level.getServer().tickRateManager().setTickRate(40);
            check("the moves of the fruit are known", Moves.of(player).equals(fruit.moves()));
            onClient(() -> check("the client knows the same moves", Moves.of(Minecraft.getInstance().player).equals(fruit.moves())));
        });
        if (rogia) part(this::planRogia, "rogia");
        planMoves();
        for (Move move : fruit.moves()) sideShot(move);
        part(this::planPages, "pages");
        part(this::planSea, "sea");
        part(this::planDeath, "death");
        planBeforeLeaving();
        then(5, this::finish);
    }

    /** Ciò che serve perché quella mossa parta, per la foto di lato. */
    void beforeShot(Move move) {}

    /** Che cosa lasciare nel mondo o al giocatore per il controllo dopo il rientro: qui nessun'altra prova lo cambia più. */
    void planBeforeLeaving() {}

    /** Che cosa controllare dopo essere usciti e rientrati, se serve. */
    void planAfterRestart() {}

    @Override
    void planSecondRun() {
        then(0, () -> {
            check("fruit is saved", DevilFruit.of(player) == fruit);
            onClient(() -> check("the client knows it at login", DevilFruit.of(Minecraft.getInstance().player) == fruit));
        });
        planAfterRestart();
        then(10, this::finish);
    }

    /** Una prova che manca ancora: resta rossa finché non la si scrive, così uno scheletro non sembra finito. */
    final void missing(String what) {
        part(() -> then(0, () -> check("still to be written: " + what, false)), what);
    }

    private void planRogia() {
        then(25, () -> {
            stand();
            target = tough(3);
            check("a plain punch passes through", !hit(level.damageSources().mobAttack(target)));
            check("an explosion passes through", !hit(level.damageSources().explosion(target, target)));
            check("a punch with Haki lands", hit(hakiPunch(target)));
            hold(target, Items.PRISMARINE_SHARD);
            check("a seastone weapon lands", hit(level.damageSources().mobAttack(target)));
            target.discard();
        });
    }

    private void planPages() {
        then(5, () -> onClient(() -> openTab("fruit")));
        shot("pagina_frutto", 5, () -> {}, 3);
        then(1, () -> onClient(() -> openTab("moves")));
        shot("pagina_mosse", 5, () -> {}, 3);
        then(1, () -> onClient(() -> Minecraft.getInstance().setScreen(null)));
    }

    private void planSea() {
        Move first = fruit.moves().getFirst();
        then(5, () -> {
            stand();
            forgetCooldowns();
            fill(FLOOR.offset(-1, 1, -1), FLOOR.offset(1, 4, 1), Blocks.WATER.defaultBlockState());
        });
        then(20, () -> {
            check("the sea puts the power out", !DevilFruit.isActive(player));
            MoveUse.press(player, first);
            MoveUse.release(player);
            check("and no move starts in it", Cooldowns.left(player, first) == 0);
            fill(FLOOR.offset(-1, 1, -1), FLOOR.offset(1, 4, 1), Blocks.AIR.defaultBlockState());
        });
        then(60, () -> check("on land the power is back", DevilFruit.isActive(player)));
    }

    private void planDeath() {
        then(5, () -> {
            player.kill();
            check("the test player is dead", !player.isAlive());
        });
        then(30, this::respawn);
        then(80, () -> check("the fruit survives death", player.isAlive() && DevilFruit.of(player) == fruit));
    }

    /** La mossa vista di lato, carica e rilascio in due scene: da dietro chi la lancia copre l'effetto. */
    private void sideShot(Move move) {
        part(() -> {
            sideCamera(7, 4);
            then(1, () -> {
                forgetCooldowns();
                beforeShot(move);
            });
            int hold = move instanceof Move.Quick ? 1 : move.windup() + 8;
            if (hold > 1) shot("lato_" + move.name() + "_carica", 25, () -> MoveUse.press(player, move), hold);
            if (hold > 1) then(0, () -> onClient(() -> check("the HUD shows " + move.name() + ": " + ChargeHud.now(0),
                    ChargeHud.now(0).filter(charge -> charge.move() == move && charge.full() == move instanceof Move.Charged).isPresent())));
            shot("lato_" + move.name(), hold > 1 ? 1 : 25, () -> {
                if (hold == 1) MoveUse.press(player, move);
                MoveUse.release(player);
            }, 24);
            then(1, () -> {
                onClient(() -> Minecraft.getInstance().setCameraEntity(Minecraft.getInstance().player));
                side.discard();
            });
        }, move.name());
    }

    /** Guarda da un lato, a {@code away} blocchi e all'altezza di {@code ahead} blocchi davanti al giocatore. */
    final void sideCamera(double away, double ahead) {
        then(5, () -> {
            stand();
            var eye = EntityType.ARMOR_STAND.create(level);
            eye.setInvisible(true);
            eye.setNoGravity(true);
            eye.moveTo(FLOOR.getX() + 0.5 + away, FLOOR.getY() + 1.5, FLOOR.getZ() + 0.5 + ahead, 90, 0);
            eye.setYHeadRot(90);
            level.addFreshEntity(eye);
            side = eye;
        });
        then(8, () -> onClient(() -> {
            var minecraft = Minecraft.getInstance();
            minecraft.options.setCameraType(CameraType.FIRST_PERSON);
            minecraft.setCameraEntity(minecraft.level.getEntity(side.getId()));
        }));
    }

    final void forgetCooldowns() {
        player.removeData(NeoForgeRegistries.ATTACHMENT_TYPES.get(CrazyPiece.id("cooldowns")));
    }

    final void respawn() {
        onClient(() -> {
            Minecraft.getInstance().player.respawn();
            Minecraft.getInstance().setScreen(null);
        });
    }

    final boolean hit(DamageSource source) {
        player.invulnerableTime = 0;
        return player.hurt(source, 4);
    }

    /** Un nemico che regge ogni colpo e non si sposta. */
    final Mob tough(int distance) {
        return tough(EntityType.HUSK, distance);
    }

    final Mob tough(EntityType<? extends Mob> type, int distance) {
        Mob mob = spawn(type, distance);
        mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(TOUGH);
        mob.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
        mob.setHealth(TOUGH);
        return mob;
    }

    /** Come {@link #tough}, ma il mondo lo può spostare: chi ha l'intelligenza spenta resta anche fermo in aria. */
    final Mob loose(int distance) {
        Mob mob = tough(distance);
        mob.setNoAi(false);
        mob.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);
        // Resta vicino al giocatore: un suo pugno sembrerebbe un danno della mossa.
        mob.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(0);
        return mob;
    }

    final DamageSource hakiPunch(LivingEntity attacker) {
        return level.damageSources().source(ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPieceDev.id("haki_punch")), attacker);
    }
}
