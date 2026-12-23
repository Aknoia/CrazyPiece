package crazypiece.people;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import crazypiece.faction.Faction;
import crazypiece.faction.PublicFace;
import crazypiece.people.Fighter.Kind;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

/** Ogni dieci minuti circa manda una pattuglia vicino a un giocatore, su terreno aperto e mai addosso a lui. */
public final class Patrols implements CustomSpawner {
    private static final int EVERY_TICKS = 12000;
    public static final int NEAREST = 24;
    private static final int FARTHEST = 40;
    private static final int TRIES = 40;
    /** Quanti combattenti può avere intorno un giocatore. */
    public static final int MOST = 8;
    private static final int AROUND = 96;

    public static final long OFFICER_FROM = 10_000_000, HUNTERS_FROM = 50_000_000, DOUBLE_FROM = 100_000_000;

    private static final Map<Faction, Kind> SOLDIERS = Map.of(Faction.MARINES, Kind.MARINE_SOLDIER, Faction.PIRATES, Kind.PIRATE,
            Faction.BOUNTY_HUNTERS, Kind.BOUNTY_HUNTER);

    private int left = EVERY_TICKS;

    @Override
    public int tick(ServerLevel level, boolean enemies, boolean friends) {
        if (--left > 0) return 0;
        RandomSource random = level.getRandom();
        left = EVERY_TICKS + random.nextIntBetweenInclusive(-EVERY_TICKS / 5, EVERY_TICKS / 5);
        var players = level.players().stream().filter(player -> !player.isSpectator()).toList();
        if (players.isEmpty()) return 0;
        ServerPlayer near = players.get(random.nextInt(players.size()));
        return send(level, near, choose(PublicFace.of(near), random));
    }

    /** Chi va a cercarlo. Un civile incontra marines o pirati, che non ce l'hanno con lui. */
    public static Faction choose(PublicFace face, RandomSource random) {
        if (face.bounty() >= HUNTERS_FROM && random.nextBoolean()) return Faction.BOUNTY_HUNTERS;
        if (face.bounty() > 0) return Faction.MARINES;
        if (face.faction() == Faction.MARINES || face.faction() == Faction.BOUNTY_HUNTERS) return Faction.PIRATES;
        return random.nextBoolean() ? Faction.MARINES : Faction.PIRATES;
    }

    /** Di quanti e di chi è fatta. */
    public static List<Kind> composition(Faction faction, long bounty, RandomSource random) {
        int size = random.nextIntBetweenInclusive(3, 5);
        if (bounty >= DOUBLE_FROM) size = Math.min(size * 2, MOST);
        var kinds = new ArrayList<Kind>();
        for (int i = 0; i < size; i++) kinds.add(SOLDIERS.get(faction));
        if (faction == Faction.MARINES && bounty >= OFFICER_FROM) kinds.set(0, Kind.MARINE_OFFICER);
        return kinds;
    }

    /** @return quanti ne sono arrivati */
    public static int send(ServerLevel level, ServerPlayer near, Faction faction) {
        return send(level, near, composition(faction, PublicFace.of(near).bounty(), level.getRandom()), fighter -> fighter.march(near.blockPosition()));
    }

    /** Come {@link #send}, ma vengono per lui, chiunque sia. */
    public static int hunt(ServerLevel level, ServerPlayer wanted, List<Kind> kinds) {
        return send(level, wanted, kinds, fighter -> fighter.hunt(wanted));
    }

    private static int send(ServerLevel level, ServerPlayer near, List<Kind> kinds, Consumer<Fighter> order) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) return 0;
        int room = MOST - around(level, near).size();
        if (room <= 0) return 0;
        var center = findSpot(level, near);
        if (center.isEmpty()) return 0;
        int sent = 0;
        for (Kind kind : kinds.subList(0, Math.min(room, kinds.size()))) {
            BlockPos spot = sent == 0 ? center.get() : beside(level, center.get()).orElse(center.get());
            Fighter fighter = place(level, kind, Vec3.atBottomCenterOf(spot));
            order.accept(fighter);
            sent++;
        }
        return sent;
    }

    public static Fighter place(ServerLevel level, Kind kind, Vec3 where) {
        Fighter fighter = People.FIGHTERS.get(kind).get().create(level);
        fighter.moveTo(where.x, where.y, where.z, level.getRandom().nextFloat() * 360, 0);
        fighter.finalizeSpawn(level, level.getCurrentDifficultyAt(fighter.blockPosition()), MobSpawnType.PATROL, null);
        level.addFreshEntity(fighter);
        return fighter;
    }

    public static List<Fighter> around(ServerLevel level, ServerPlayer player) {
        return level.getEntitiesOfClass(Fighter.class, player.getBoundingBox().inflate(AROUND), Fighter::isAlive);
    }

    private static Optional<BlockPos> findSpot(ServerLevel level, ServerPlayer near) {
        RandomSource random = level.getRandom();
        for (int i = 0; i < TRIES; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            // Un po' oltre il minimo: gli altri si mettono fino a due blocchi più in qua.
            double far = NEAREST + 4 + random.nextDouble() * (FARTHEST - NEAREST - 4);
            BlockPos column = near.blockPosition().offset((int) (Math.cos(angle) * far), 0, (int) (Math.sin(angle) * far));
            var spot = stand(level, column, near.getBlockY());
            if (spot.isPresent()) return spot;
        }
        return Optional.empty();
    }

    private static Optional<BlockPos> beside(ServerLevel level, BlockPos center) {
        RandomSource random = level.getRandom();
        for (int i = 0; i < 6; i++) {
            var spot = stand(level, center.offset(random.nextIntBetweenInclusive(-2, 2), 0, random.nextIntBetweenInclusive(-2, 2)), center.getY());
            if (spot.isPresent()) return spot;
        }
        return Optional.empty();
    }

    /** Un punto all'aperto, asciutto, su un blocco pieno e lontano da ogni giocatore. */
    private static Optional<BlockPos> stand(ServerLevel level, BlockPos column, int height) {
        if (!level.isPositionEntityTicking(column)) return Optional.empty();
        BlockPos feet = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column);
        if (Math.abs(feet.getY() - height) > 16) return Optional.empty();
        AABB body = People.FIGHTERS.get(Kind.PIRATE).get().getDimensions().makeBoundingBox(Vec3.atBottomCenterOf(feet));
        boolean good = level.getBlockState(feet.below()).isSolidRender(level, feet.below()) && level.noCollision(body) && !level.containsAnyLiquid(body)
                && level.players().stream().noneMatch(player -> !player.isSpectator() && player.distanceToSqr(Vec3.atBottomCenterOf(feet)) < NEAREST * NEAREST);
        return good ? Optional.of(feet) : Optional.empty();
    }

    /** {@code pattuglia <fazione>}: la fa arrivare subito. */
    public static LiteralArgumentBuilder<CommandSourceStack> command() {
        return Commands.literal("pattuglia").then(Commands.argument("fazione", StringArgumentType.word())
                .suggests((context, builder) -> SharedSuggestionProvider.suggest(SOLDIERS.keySet().stream().map(Faction::getSerializedName), builder))
                .executes(context -> {
                    String name = StringArgumentType.getString(context, "fazione");
                    var faction = SOLDIERS.keySet().stream().filter(each -> each.getSerializedName().equals(name)).findFirst();
                    int sent = faction.isEmpty() ? 0 : send(context.getSource().getLevel(), context.getSource().getPlayerOrException(), faction.get());
                    if (sent == 0) context.getSource().sendFailure(Component.translatable("message.crazypiece.no_patrol"));
                    else context.getSource().sendSuccess(() -> Component.translatable("message.crazypiece.patrol", sent), true);
                    return sent;
                }));
    }
}
