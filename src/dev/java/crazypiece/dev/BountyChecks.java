package crazypiece.dev;

import com.mojang.authlib.GameProfile;
import crazypiece.bounty.Bounties;
import crazypiece.bounty.ChooseEpithet;
import crazypiece.bounty.Newspaper;
import crazypiece.bounty.OwnBounty;
import crazypiece.bounty.Poster;
import crazypiece.bounty.PosterBlock;
import crazypiece.bounty.PosterBlockEntity;
import crazypiece.faction.Faction;
import crazypiece.faction.FactionRequest;
import crazypiece.faction.Factions;
import crazypiece.faction.Membership;
import crazypiece.faction.PublicFace;
import crazypiece.faction.Rank;
import crazypiece.people.Job;
import crazypiece.people.People;
import crazypiece.people.Resident;
import crazypiece.people.Speak;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.UUID;

/** Prove di taglie, notizie e manifesti, con {@code gradlew runCheckBounty}. */
final class BountyChecks extends Checks {
    private static final long MILLION = 1_000_000;
    private static final BlockPos WALL = FLOOR.offset(5, 2, 4);
    private static final GameProfile ABSENT = new GameProfile(UUID.nameUUIDFromBytes("absent".getBytes()), "Absent");

    private LivingEntity witness;
    private FakePlayer rival;
    private Resident office;
    private long before;

    @Override
    void planFirstRun() {
        then(1, () -> {
            prepare("wallet", "membership", "public_face", "own_bounty", "experience");
            player.getInventory().clearContent();
            command("taglia Dev1 0");
            command("taglia Rival 0");
            // Il mondo può venire da un giro prima, con il manifesto ancora appeso.
            command("taglia Absent 0");
            level.setBlockAndUpdate(WALL, Blocks.AIR.defaultBlockState());
            days(1);
        });
        planDeeds();
        planPlayers();
        planFactions();
        planEpithet();
        planNews();
        planPoster();
        planAbsent();
        then(5, this::finish);
    }

    // ---- imprese

    private void planDeeds() {
        then(2, () -> {
            check("a clean start", bounty() == 0 && OwnBounty.of(player).amount() == 0);
            beatMarine();
        });
        then(2, () -> check("without witnesses nothing happens", threat().isEmpty()));
        deed("behind a wall", 8, true, 2, false);
        deed("from 33 blocks", -33, false, 2, false);
        then(2, () -> {
            witness = villager(8);
            beatMarine();
        });
        later(100, () -> witness.hurt(level.damageSources().playerAttack(player), 1000));
        then(5, () -> check("a witness beaten after 5 seconds tells nothing: " + threat(), threat().isEmpty()));
        then(2, () -> {
            witness = villager(8);
            beatMarine();
        });
        later(300, () -> {
            witness.hurt(level.damageSources().playerAttack(player), 1000);
            before = Long.parseLong(threat());
            check("after 15 seconds it is too late, and the threat grows in silence: " + before, before > 0 && before < MILLION && bounty() == 0
                    && OwnBounty.of(player).amount() == 0);
            // Altri venticinque: oggi ne contano ancora diciannove.
            witness = villager(8);
            for (int i = 0; i < 25; i++) beatMarine();
        });
        later(210, () -> {
            check("the twenty-first marine of the day does not count: " + threat(), Long.parseLong(threat()) == 20 * before);
            check("over a million there is a poster", bounty() == 20 * before && OwnBounty.of(player).amount() == bounty());
            days(1);
            beatMarine();
        });
        later(210, () -> {
            check("the next day they count again", bounty() == 21 * before);
            Mob zombie = spawn(3);
            zombie.hurt(level.damageSources().playerAttack(player), 1000);
        });
        later(210, () -> {
            check("a zombie is nobody's business", bounty() == 21 * before);
            witness.discard();
        });
    }

    private void deed(String where, int distance, boolean wall, int ticks, boolean counts) {
        then(2, () -> {
            if (wall) fill(FLOOR.offset(-6, 1, 5), FLOOR.offset(6, 6, 5), Blocks.STONE.defaultBlockState());
            witness = villager(distance);
        });
        then(2, this::beatMarine);
        later(ticks, () -> {
            check(where + " nobody sees", threat().isEmpty() != counts);
            witness.discard();
            if (wall) fill(FLOOR.offset(-6, 1, 5), FLOOR.offset(6, 6, 5), Blocks.AIR.defaultBlockState());
        });
    }

    private void planPlayers() {
        then(2, () -> {
            command("taglia Dev1 0");
            rival = rival("Rival", 3);
            Factions.setRank(rival, Rank.CAPTAIN);
            witness = villager(8);
            beat(rival);
            beat(rival);
        });
        later(210, () -> {
            check("a Captain is worth 6 million, once a day: " + bounty(), bounty() == 6 * MILLION);
            Factions.setRank(rival, Rank.ROOKIE);
            Bounties.raise(rival, 50 * MILLION);
            days(1);
            beat(rival);
        });
        later(210, () -> {
            check("beating a wanted player gives a civilian nothing", bounty() == 6 * MILLION);
            command("fazione Dev1 pirates");
            beat(rival);
        });
        later(210, () -> {
            check("and a pirate a tenth: " + bounty(), bounty() == 11 * MILLION);
            check("a pirate with a poster is Wanted", rank() == Rank.WANTED);
            command("livello Dev1 25");
            command("taglia Dev1 99999999");
            check("99,999,999 is not a Supernova", rank() == Rank.WANTED);
            command("taglia Dev1 100000000");
            check("100 million at level 25 is", rank() == Rank.SUPERNOVA);
            command("livello Dev1 24");
            command("rango Dev1 rookie");
            check("without the level it is not", rank() == Rank.WANTED);
            check("everyone reads the bounty", PublicFace.of(player).bounty() == 100 * MILLION);
            Factions.setRank(rival, Rank.WORLD_NOBLE);
            days(1);
            rival.hurt(level.damageSources().playerAttack(player), 1);
            rival.invulnerableTime = 0;
            rival.hurt(level.damageSources().playerAttack(player), 1);
        });
        later(210, () -> check("hitting a Celestial Dragon: 50 million, once a day: " + bounty(), bounty() == 150 * MILLION));
    }

    private void planFactions() {
        then(2, () -> {
            command("fazione Dev1 marines");
            command("taglia Dev1 0");
            Factions.setRank(rival, Rank.CAPTAIN);
            days(1);
            beat(rival);
            beatMarine();
        });
        later(210, () -> {
            check("the Government puts no bounty on its own", threat().isEmpty());
            command("rango Dev1 lieutenant");
            onClient(() -> PacketDistributor.sendToServer(new FactionRequest(FactionRequest.Kind.LEAVE)));
        });
        then(5, () -> {
            check("a deserter Lieutenant: 5 million", bounty() == 5 * MILLION);
            command("taglia Dev1 0");
            command("fazione Dev1 revolutionaries");
            beatMarine();
        });
        later(210, () -> {
            check("a revolutionary who is seen is found out", Membership.of(player).exposed() && PublicFace.of(player).faction() == Faction.REVOLUTIONARIES);
            check("which costs 5 million more: " + bounty(), bounty() == 5 * MILLION + before);
            beatMarine();
        });
        later(210, () -> {
            check("only the first time", bounty() == 5 * MILLION + 2 * before);
            command("fazione Dev1 nessuna");
            witness.discard();
            leave(rival);
        });
    }

    private void planEpithet() {
        then(5, () -> onClient(() -> PacketDistributor.sendToServer(new ChooseEpithet("  Straw Test  "))));
        then(5, () -> check("the wanted one chooses the epithet", OwnBounty.of(player).epithet().equals("Straw Test")));
        then(1, () -> onClient(() -> PacketDistributor.sendToServer(new ChooseEpithet("Another"))));
        then(5, () -> {
            check("once", OwnBounty.of(player).epithet().equals("Straw Test"));
            Bounties.raise(player, MILLION);
        });
        then(1, () -> onClient(() -> PacketDistributor.sendToServer(new ChooseEpithet("a name far too long for any poster"))));
        then(5, () -> check("a longer one is refused", OwnBounty.of(player).epithet().equals("Straw Test") && OwnBounty.of(player).mayName()));
        then(1, () -> {
            command("taglia Dev1 epiteto Operator");
            check("an operator can change it", OwnBounty.of(player).epithet().equals("Operator"));
        });
    }

    private void planNews() {
        then(2, () -> {
            command("taglia Dev1 0");
            command("taglia Dev1 30000000");
            command("taglia Dev1 31000000");
            command("taglia Dev1 60000000");
            ItemStack paper = Newspaper.print(level.getServer(), new ItemStack(Newspaper.ITEM.get()));
            var news = Newspaper.news(paper);
            check("the newspaper tells of 30 and 60 million, not of 31: " + news.stream().map(each -> each.amount() / MILLION).toList(),
                    news.get(0).amount() == 60 * MILLION && !news.get(0).first() && news.get(1).amount() == 30 * MILLION && news.get(1).first());
            for (int i = 1; i <= 12; i++) command("taglia Dev1 " + (60 + 30L * i) * MILLION);
            check("it keeps the last ten", Newspaper.news(Newspaper.print(level.getServer(), new ItemStack(Newspaper.ITEM.get()))).size() == 10);
            check("and an old newspaper stays old", Newspaper.news(paper).get(0).amount() == 60 * MILLION);
            player.setItemInHand(InteractionHand.MAIN_HAND, paper);
        });
        then(20, () -> onClient(() -> Minecraft.getInstance().gameMode.useItem(Minecraft.getInstance().player, InteractionHand.MAIN_HAND)));
        then(5, () -> record("giornale"));
        then(3, () -> {
            file("record", false);
            onClient(() -> {
                check("it opens like a book", Minecraft.getInstance().screen instanceof BookViewScreen);
                Minecraft.getInstance().setScreen(null);
            });
        });
    }

    // ---- manifesto

    private void planPoster() {
        then(2, () -> {
            stand();
            player.getInventory().clearContent();
            command("taglia Dev1 0");
            command("taglia Dev1 30000000");
            command("taglia Dev1 epiteto Straw Test");
            office = Resident.place(level, Job.MARINE_OFFICE, player.position().add(-2, 0, 1), 180);
        });
        then(5, () -> onClient(() -> PacketDistributor.sendToServer(new Speak(office.getId(), "poster/" + player.getUUID()))));
        then(5, () -> {
            check("the office does not serve a wanted man", player.getInventory().countItem(Poster.ITEM.get()) == 0);
            var civilian = rival("Reader", 3);
            command("taglia Reader 0");
            People.choose(civilian, office, "poster/" + player.getUUID());
            office.discard();
            check("it gives his poster to a civilian for free", civilian.getInventory().countItem(Poster.ITEM.get()) == 1);
            player.getInventory().add(civilian.getInventory().items.stream().filter(stack -> stack.is(Poster.ITEM.get())).findFirst().orElseThrow().copy());
            leave(civilian);
            level.setBlockAndUpdate(WALL.relative(Direction.SOUTH), Blocks.STONE.defaultBlockState());
            hang(WALL);
            check("it hangs on a wall and says 30 million", poster(WALL) != null && poster(WALL).amount() == 30 * MILLION);
            command("taglia Dev1 70000000");
            check("the paper does not follow the bounty", poster(WALL).amount() == 30 * MILLION);
            level.destroyBlock(WALL, true);
        });
        then(5, () -> {
            var dropped = level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(12), item -> item.getItem().is(Poster.ITEM.get()));
            check("broken, it gives back the same poster", dropped.size() == 1);
            player.getInventory().clearContent();
            player.getInventory().add(dropped.getFirst().getItem().copy());
            dropped.getFirst().discard();
            hang(WALL);
            check("with the same figure and name", poster(WALL).amount() == 30 * MILLION && poster(WALL).epithet().equals("Straw Test")
                    && poster(WALL).profile().getId().equals(player.getUUID()));
        });
        for (int distance : new int[]{2, 8}) {
            for (boolean night : new boolean[]{false, true}) {
                then(5, () -> {
                    level.setDayTime(night ? 18000 : 6000);
                    // Gli occhi all'altezza del centro del foglio.
                    player.teleportTo(level, WALL.getX() + 0.5, FLOOR.getY() + 1, WALL.getZ() + 1 - distance, 0, 0);
                });
                then(25, () -> record("manifesto_" + distance + (night ? "_notte" : "_giorno")));
                then(3, () -> file("record", false));
            }
        }
        then(2, () -> {
            level.setDayTime(6000);
            stand();
            onClient(() -> check("the client knows what is printed", Minecraft.getInstance().level.getBlockEntity(WALL) instanceof PosterBlockEntity seen
                    && seen.poster() != null && seen.poster().amount() == 30 * MILLION));
        });
    }

    private void hang(BlockPos at) {
        ItemStack stack = player.getInventory().items.stream().filter(each -> each.is(Poster.ITEM.get())).findFirst().orElseThrow();
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockPos wall = at.relative(Direction.SOUTH);
        stack.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(wall).add(0, 0, -0.5), Direction.NORTH, wall, false)));
    }

    private Poster poster(BlockPos at) {
        return level.getBlockState(at).getBlock() instanceof PosterBlock && level.getBlockEntity(at) instanceof PosterBlockEntity entity ? entity.poster() : null;
    }

    private void planAbsent() {
        then(2, () -> {
            command("taglia Dev1 3000000000");
            check("a bounty can pass 2.1 billion", bounty() == 3000 * MILLION);
            var absent = new FakePlayer(level, ABSENT);
            Bounties.raise(absent, 77 * MILLION);
            check("someone who is not here is still wanted", Bounties.posted(level.getServer(), ABSENT.getId()) == 77 * MILLION);
        });
    }

    @Override
    void planSecondRun() {
        then(5, () -> {
            check("bounties outlive the restart", bounty() == 3000 * MILLION && Bounties.posted(level.getServer(), ABSENT.getId()) == 77 * MILLION);
            check("and their owner knows", OwnBounty.of(player).amount() == 3000 * MILLION && PublicFace.of(player).bounty() == 3000 * MILLION);
            check("the poster still says 30 million", poster(WALL) != null && poster(WALL).amount() == 30 * MILLION && poster(WALL).epithet().equals("Straw Test"));
            check("the news are still there", Newspaper.news(Newspaper.print(level.getServer(), new ItemStack(Newspaper.ITEM.get()))).size() == 10);
        });
        then(5, this::finish);
    }

    // ---- aiuti

    private long bounty() {
        return Bounties.posted(level.getServer(), player.getUUID());
    }

    /** Anche la minaccia che nessuno conosce ancora; niente se non c'è. */
    private String threat() {
        long threat = Bounties.threat(level.getServer(), player.getUUID());
        return threat == 0 ? "" : "" + threat;
    }

    private Rank rank() {
        return Membership.of(player).rank().orElseThrow();
    }

    private void beatMarine() {
        spawn(EntityType.ILLUSIONER, 3).hurt(level.damageSources().playerAttack(player), 10_000);
    }

    private void beat(FakePlayer who) {
        who.setHealth(who.getMaxHealth());
        who.invulnerableTime = 0;
        who.hurt(level.damageSources().playerAttack(player), 10_000);
        who.setHealth(who.getMaxHealth());
        who.deathTime = 0;
    }

    private LivingEntity villager(int distance) {
        var villager = EntityType.VILLAGER.create(level);
        villager.setNoAi(true);
        villager.setNoGravity(true);
        villager.setPos(FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() + 0.5 + distance);
        level.addFreshEntity(villager);
        return villager;
    }
}
