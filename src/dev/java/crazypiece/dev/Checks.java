package crazypiece.dev;

import io.netty.channel.embedded.EmbeddedChannel;
import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import crazypiece.CrazyPiece;
import crazypiece.client.screen.PlayerScreen;
import crazypiece.fruit.DevilFruit;
import crazypiece.level.Stat;
import crazypiece.fruit.DevilFruits;
import crazypiece.move.Cooldowns;
import crazypiece.move.Move;
import crazypiece.move.MoveUse;
import crazypiece.move.Moves;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.function.BooleanSupplier;

/**
 * Prove dentro un mondo singolo. Usano il giocatore e il tasto veri, scrivono ogni esito nel log e chiudono il gioco. Al
 * secondo avvio controllano che cosa è rimasto dopo l'uscita.
 */
abstract class Checks {
    static final Logger LOGGER = LogUtils.getLogger();
    static final BlockPos FLOOR = new BlockPos(0, 200, 0);
    private static final Path FILES = Path.of(System.getProperty("crazypiece.frames", "."));

    /** Con {@code -Pparte=kick,rogia} si provano solo le parti che hanno quelle parole nel nome. Vuota: tutte. */
    private static final List<String> ONLY = Arrays.stream(System.getProperty("crazypiece.part", "").split(","))
            .map(String::trim).filter(word -> !word.isEmpty()).toList();

    /** Con più nomi separati da virgole un solo gioco li prova in fila: ognuno nella sua copia del mondo, con uscita e rientro prima del secondo giro. */
    private static final List<String> NAMES = List.of(System.getProperty("crazypiece.check", "").split(","));
    private static volatile Checks current;
    private static int place;
    private static int failedBefore;

    private record Step(int delay, Runnable action) {}

    private final Deque<Step> steps = new ArrayDeque<>();
    private boolean second;
    private final Set<String> chosen = new TreeSet<>();
    private final Set<String> skipped = new TreeSet<>();
    private boolean insidePart;
    private int wait = 100;
    private int failed;
    ServerPlayer player;
    ServerLevel level;

    static void registerIfRequested(IEventBus gameBus) {
        current = named(NAMES.getFirst());
        if (current == null) return;
        if (inRow()) copyWorlds();
        current.plan(!inRow() && Files.exists(FILES.resolve("second")));
        gameBus.addListener((ServerTickEvent.Post event) -> current.tick(event.getServer()));
        gameBus.addListener((ClientTickEvent.Post event) -> tellPosition());
    }

    private static Checks named(String name) {
        return switch (name) {
            case "moves" -> new MoveChecks();
            case "levels" -> new LevelChecks();
            case "haki" -> new HakiChecks();
            case "goro" -> new GoroChecks();
            case "load" -> new LoadChecks();
            case "gui" -> new GuiChecks();
            case "hie" -> new HieChecks();
            case "gomu" -> new GomuChecks();
            case "leopard" -> new LeopardChecks();
            case "ope" -> new OpeChecks();
            case "sube" -> new SubeChecks();
            case "kira" -> new KiraChecks();
            case "bomu" -> new BomuChecks();
            case "supa" -> new SupaChecks();
            case "toge" -> new TogeChecks();
            case "bane" -> new BaneChecks();
            case "kiro" -> new KiroChecks();
            case "bara" -> new BaraChecks();
            case "money" -> new MoneyChecks();
            case "shop" -> new ShopChecks();
            case "factions" -> new FactionChecks();
            case "bounty" -> new BountyChecks();
            case "claims" -> new ClaimChecks();
            case "round" -> new RoundChecks();
            case "lan" -> new LanChecks();
            case "crews" -> new CrewChecks();
            case "fighters" -> new FighterChecks();
            case "seats" -> new SeatChecks();
            case "earnings" -> new EarningsChecks();
            case "gasu" -> new GasuChecks();
            case "moku" -> new MokuChecks();
            case "yuki" -> new YukiChecks();
            case "doru" -> new DoruChecks();
            case "doku" -> new DokuChecks();
            case "suna" -> new SunaChecks();
            case "beta" -> new BetaChecks();
            case "numa" -> new NumaChecks();
            default -> null;
        };
    }

    private void plan(boolean second) {
        this.second = second;
        if (!ONLY.isEmpty()) planChosen();
        else if (second) planSecondRun();
        else planFirstRun();
    }

    private static boolean inRow() {
        return NAMES.size() > 1;
    }

    private static String world(String name) {
        return "Prova_" + name;
    }

    /** Ogni nome parte dallo stesso mondo, senza ciò che gli altri hanno lasciato in giro. */
    private static void copyWorlds() {
        Path saves = FMLPaths.GAMEDIR.get().resolve("saves");
        try {
            for (String name : NAMES) {
                if (named(name) == null) throw new IllegalArgumentException("No check is called " + name);
                FileUtils.deleteDirectory(saves.resolve(world(name)).toFile());
                FileUtils.copyDirectory(saves.resolve("Prova").toFile(), saves.resolve(world(name)).toFile());
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Esce dal mondo, che così si salva, e rientra per il secondo giro o entra in quello del prossimo nome. */
    private void finishInRow() {
        LOGGER.info("CHECK ROW {} {}: {} failed", NAMES.get(place), second ? "second" : "first", failed);
        failedBefore += failed;
        boolean again = ONLY.isEmpty() && !second;
        if (!again && place + 1 == NAMES.size()) {
            LOGGER.info("CHECK DONE: {} failed", failedBefore);
            onClient(() -> Minecraft.getInstance().stop());
            return;
        }
        onClient(() -> {
            var minecraft = Minecraft.getInstance();
            minecraft.level.disconnect();
            minecraft.disconnect(new TitleScreen());
            if (!again) place++;
            Checks next = named(NAMES.get(place));
            next.plan(again);
            current = next;
            minecraft.createWorldOpenFlows().openWorld(world(NAMES.get(place)), () -> {
                LOGGER.error("CHECK FAIL: the world of {} does not open", NAMES.get(place));
                minecraft.stop();
            });
        });
    }

    /** Con la telecamera su un altro corpo Minecraft smette di dire al server dove va il giocatore. */
    private static void tellPosition() {
        var minecraft = Minecraft.getInstance();
        var body = minecraft.player;
        if (body == null || minecraft.getCameraEntity() == body || !body.isAlive()) return;
        body.connection.send(new ServerboundMovePlayerPacket.Pos(body.getX(), body.getY(), body.getZ(), body.onGround()));
    }

    private void planChosen() {
        planFirstRun();
        LOGGER.info("CHECK PARTS: {} run, {} skipped", chosen, skipped);
        if (!chosen.isEmpty()) return;
        // Senza questo un nome sbagliato sembrerebbe una prova riuscita.
        steps.clear();
        then(0, () -> {
            check("there is a part called " + ONLY, false);
            finish();
        });
    }

    /**
     * Una parte che si può provare da sola. Deve prepararsi ciò che le serve, senza contare su quella di prima.
     *
     * @param names il suo nome e le mosse che prova
     */
    final void part(Runnable plan, String... names) {
        if (insidePart) {
            plan.run();
            return;
        }
        if (!ONLY.isEmpty() && Arrays.stream(names).noneMatch(name -> ONLY.stream().anyMatch(name::contains))) {
            skipped.addAll(List.of(names));
            return;
        }
        chosen.addAll(List.of(names));
        insidePart = true;
        plan.run();
        insidePart = false;
    }

    abstract void planFirstRun();

    abstract void planSecondRun();

    private void tick(MinecraftServer server) {
        if (server.getPlayerList().getPlayers().isEmpty() || steps.isEmpty()) return;
        player = server.getPlayerList().getPlayers().getFirst();
        level = player.serverLevel();
        if (wait-- > 0) return;
        try {
            steps.poll().action.run();
        } catch (RuntimeException e) {
            failed++;
            LOGGER.error("CHECK FAIL: exception", e);
        }
        if (!steps.isEmpty()) wait = steps.peek().delay;
    }

    final void then(int delay, Runnable action) {
        steps.add(new Step(delay, action));
    }

    /** Aspetta che succeda, al massimo per tanti tick: per ciò che dipende dal caso, come la mira o quando un mob si guarda intorno. */
    final void until(int most, BooleanSupplier done) {
        then(1, () -> retry(most, done));
    }

    private void retry(int left, BooleanSupplier done) {
        if (left > 0 && !done.getAsBoolean()) steps.addFirst(new Step(1, () -> retry(left - 1, done)));
    }

    /** Come {@link #then}, per le attese lunghe: i tick sono gli stessi ma corrono, perché intanto non c'è nulla da guardare. */
    final void later(int delay, Runnable action) {
        then(0, () -> level.getServer().tickRateManager().setTickRate(200));
        then(delay, () -> {
            level.getServer().tickRateManager().setTickRate(20);
            action.run();
        });
    }

    final void check(String what, boolean ok) {
        if (!ok) failed++;
        LOGGER.info("CHECK {}: {}", ok ? "PASS" : "FAIL", what);
    }

    /** Chiude il gioco. Dopo il primo giro intero lascia il segno che fa partire il secondo. */
    final void finish() {
        if (inRow()) {
            finishInRow();
            return;
        }
        file("second", ONLY.isEmpty() && !second);
        LOGGER.info("CHECK DONE: {} failed", failed);
        onClient(() -> Minecraft.getInstance().stop());
    }

    /** Chiude il gioco di colpo, senza salvare nulla: come un computer che si spegne. Il secondo giro parte da ciò che è sul disco. */
    final void crash() {
        file("second", true);
        LOGGER.info("CHECK DONE: {} failed", failed);
        LogManager.shutdown();
        Runtime.getRuntime().halt(0);
    }

    /** @param saved i dati della mod da azzerare: il mondo può venire da una prova precedente */
    final void prepare(String... saved) {
        prepare(DevilFruit.MERA, saved);
    }

    final void prepare(DevilFruit fruit, String... saved) {
        var rules = level.getGameRules();
        rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, level.getServer());
        rules.getRule(GameRules.RULE_DAYLIGHT).set(false, level.getServer());
        level.getServer().setDifficulty(Difficulty.NORMAL, true);
        // Mob e oggetti rimasti da un giro interrotto falserebbero le prove.
        List<Entity> left = new ArrayList<>();
        level.getAllEntities().forEach(left::add);
        left.stream().filter(entity -> !(entity instanceof Player)).forEach(Entity::discard);
        level.setDayTime(6000);
        level.setWeatherParameters(100000, 0, false, false);
        player.setGameMode(GameType.SURVIVAL);
        for (String name : saved) {
            player.removeData(NeoForgeRegistries.ATTACHMENT_TYPES.get(CrazyPiece.id(name)));
        }
        // Le statistiche sono già state applicate entrando: senza questo resterebbero i bonus dei punti appena tolti.
        Stat.apply(player);
        DevilFruit.removeFrom(player);
        eat(fruit);
        fill(FLOOR.offset(-24, 0, -24), FLOOR.offset(24, 0, 24), Blocks.STONE.defaultBlockState());
        player.setRespawnPosition(level.dimension(), FLOOR.above(), 0, true, false);
        stand();
    }

    final void eat(DevilFruit fruit) {
        DevilFruits.stackOf(fruit).finishUsingItem(level, player);
    }

    /** Al centro, a guardare verso Z positiva, in piena salute. */
    final void stand() {
        player.teleportTo(level, FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() + 0.5, 0, 0);
        player.setHealth(player.getMaxHealth());
        player.getFoodData().eat(20, 1);
    }

    final Mob spawn(int distance) {
        return spawn(EntityType.HUSK, distance);
    }

    final Mob spawn(EntityType<? extends Mob> type, int distance) {
        Mob mob = type.create(level);
        mob.setNoAi(true);
        mob.moveTo(FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() + 0.5 + distance, 180, 0);
        level.addFreshEntity(mob);
        return mob;
    }

    /** Un altro giocatore, fermo, che ha mangiato un frutto. Va tolto con {@link #leave}. */
    final FakePlayer rival(DevilFruit fruit, int distance) {
        FakePlayer rival = rival("Rival", distance);
        DevilFruits.stackOf(fruit).finishUsingItem(level, rival);
        return rival;
    }

    /** Un altro giocatore, fermo e senza frutto. */
    final FakePlayer rival(String name, int distance) {
        return enter(name, distance, false);
    }

    /** Come {@link #rival(String, int)}, ma il client ne vede il corpo. Va tolto con {@link #leaveSeen}. */
    final FakePlayer seenRival(String name, int distance) {
        return enter(name, distance, true);
    }

    private FakePlayer enter(String name, int distance, boolean seen) {
        var rival = new FakePlayer(level, new GameProfile(UUID.nameUUIDFromBytes(name.toLowerCase(Locale.ROOT).getBytes()), name)) {
            // Un giocatore finto non muore: senza questo nessuno saprebbe che è stato sconfitto.
            @Override
            public void die(DamageSource source) {
                CommonHooks.onLivingDeath(this, source);
            }

            @Override
            public boolean isInvulnerableTo(DamageSource source) {
                return false;
            }

            // Quello di NeoForge rifiuta i colpi degli altri giocatori: ogni prova passerebbe a vuoto.
            @Override
            public boolean canHarmPlayer(Player other) {
                return true;
            }

            // Un giocatore vero si sposta tramite la connessione, che qui è finta e non fa nulla.
            @Override
            public boolean teleportTo(ServerLevel level, double x, double y, double z, Set<RelativeMovement> relative, float yaw, float pitch) {
                moveTo(x, y, z, yaw, pitch);
                return true;
            }
        };
        rival.setPos(FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() + 0.5 + distance);
        // Un giocatore finto non è nell'elenco dei presenti: senza questo il client non ne crea il corpo.
        if (seen) player.connection.send(ClientboundPlayerInfoUpdatePacket.createPlayerInitializing(List.of(rival)));
        level.addNewPlayer(rival);
        // Chi è appena entrato è invulnerabile per tre secondi, e un giocatore finto non li fa mai passare.
        ObfuscationReflectionHelper.setPrivateValue(ServerPlayer.class, rival, 0, "spawnInvulnerableTime");
        check("the rival can be hurt at all", rival.hurt(level.damageSources().generic(), 1));
        return rival;
    }

    final void leave(FakePlayer rival) {
        level.removePlayerImmediately(rival, Entity.RemovalReason.DISCARDED);
    }

    /** Passano dei giorni di gioco, senza aspettarli. */
    final void days(int count) {
        var data = level.getServer().getWorldData().overworldData();
        data.setGameTime(data.getGameTime() + 24000L * count);
    }

    /** Lo mette nell'elenco dei presenti, dove un giocatore finto non c'è: serve a ciò che cerca un giocatore per nome o UUID. */
    final void present(FakePlayer rival, boolean here) {
        PlayerList list = level.getServer().getPlayerList();
        List<ServerPlayer> players = ObfuscationReflectionHelper.getPrivateValue(PlayerList.class, list, "players");
        Map<UUID, ServerPlayer> byId = ObfuscationReflectionHelper.getPrivateValue(PlayerList.class, list, "playersByUUID");
        players.remove(rival);
        byId.remove(rival.getUUID());
        if (!here) return;
        // Senza un canale di rete Minecraft cade appena parla a tutti i presenti.
        Connection connection = rival.connection.getConnection();
        if (connection.channel() == null) ObfuscationReflectionHelper.setPrivateValue(Connection.class, connection, new EmbeddedChannel(), "channel");
        players.add(rival);
        byId.put(rival.getUUID(), rival);
    }

    final void leaveSeen(FakePlayer rival) {
        leave(rival);
        player.connection.send(new ClientboundPlayerInfoRemovePacket(List.of(rival.getUUID())));
    }

    final void command(String line) {
        var server = level.getServer();
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withLevel(level), "crazypiece " + line);
    }

    final void fill(BlockPos from, BlockPos to, BlockState state) {
        BlockPos.betweenClosed(from, to).forEach(pos -> level.setBlockAndUpdate(pos, state));
    }

    static void hold(LivingEntity who, Item item) {
        who.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
    }

    static Move move(String name) {
        return Arrays.stream(DevilFruit.values()).flatMap(fruit -> fruit.moves().stream()).filter(move -> move.name().equals(name)).findFirst().orElseThrow();
    }

    /** Apre la schermata del giocatore su una pagina, premendo la sua sezione e poi il suo pulsante. */
    static void openTab(String page) {
        var screen = new PlayerScreen(new KeyMapping("crazypiece_dev.unused", -1, "crazypiece_dev"));
        Minecraft.getInstance().setScreen(screen);
        for (String section : new String[]{"section.character", "section.powers", "section.faction", "section.guide"}) {
            screenButton("screen.crazypiece." + section).orElseThrow().onPress();
            var button = screenButton("screen.crazypiece.page." + page);
            if (button.isEmpty()) continue;
            button.get().onPress();
            return;
        }
        throw new IllegalArgumentException("No page " + page);
    }

    private static Optional<AbstractButton> screenButton(String key) {
        return Minecraft.getInstance().screen.children().stream().filter(AbstractButton.class::isInstance).map(AbstractButton.class::cast)
                .filter(button -> button.getMessage().equals(Component.translatable(key))).findFirst();
    }

    /** Lancia una cosa e salva un'immagine per tick; il log dice da quale tick cominciano. */
    final void shot(String name, int delay, Runnable action, int ticks) {
        then(delay, () -> {
            // Più lento, così si salva davvero un'immagine per tick.
            level.getServer().tickRateManager().setTickRate(8);
            record(name);
            action.run();
        });
        then(ticks, () -> {
            file("record", false);
            level.getServer().tickRateManager().setTickRate(40);
        });
    }

    static void camera(CameraType type) {
        onClient(() -> Minecraft.getInstance().options.setCameraType(type));
    }

    /** Preme e lascia, senza aspettare la ricarica della volta prima. */
    final void use(String name) {
        Move move = Moves.find(player, name).orElseThrow();
        if (Cooldowns.left(player, move) > 0) {
            player.removeData(NeoForgeRegistries.ATTACHMENT_TYPES.get(CrazyPiece.id("cooldowns")));
        }
        MoveUse.press(player, move);
        MoveUse.release(player);
    }

    static void onClient(Runnable action) {
        Minecraft.getInstance().execute(action);
    }

    static void file(String name, boolean present) {
        if (present) create(FILES.resolve(name), "");
        else {
            try {
                Files.deleteIfExists(FILES.resolve(name));
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    }

    /** Da qui in poi le immagini portano il nome della scena, fino a {@code file("record", false)}. */
    static void record(String scene) {
        create(FILES.resolve("record"), inRow() ? NAMES.get(place) + "_" + scene : scene);
    }

    private static void create(Path file, String text) {
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, text);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
