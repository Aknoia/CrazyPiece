package crazypiece.dev;

import com.google.gson.JsonParser;
import crazypiece.CrazyPiece;
import crazypiece.bounty.Newspaper;
import crazypiece.client.screen.ResidentScreen;
import crazypiece.fruit.DevilFruit;
import crazypiece.fruit.DevilFruits;
import crazypiece.money.Shop;
import crazypiece.money.Trade;
import crazypiece.money.Wallet;
import crazypiece.people.Good;
import crazypiece.people.Job;
import crazypiece.people.People;
import crazypiece.people.Resident;
import crazypiece.people.VillagePeople;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/** Prove di personaggi e negozio, con {@code gradlew runCheckShop}. */
final class ShopChecks extends Checks {
    private static final BlockPos BELL = FLOOR.offset(0, 1, 14);

    private Resident merchant;
    private Resident office;
    private Item fruit;

    @Override
    void planFirstRun() {
        then(1, () -> {
            prepare("wallet");
            player.getInventory().clearContent();
        });
        planTalk();
        planTrade();
        planFruit();
        planList();
        planVillage();
        then(5, this::finish);
    }

    private void planTalk() {
        then(5, () -> {
            merchant = Resident.place(level, Job.MERCHANT, spot(3), 180);
            office = Resident.place(level, Job.MARINE_OFFICE, spot(-3), 0);
            command("soldi Dev1 1000");
        });
        then(10, () -> {
            merchant.hurt(level.damageSources().playerAttack(player), 1000);
            merchant.hurt(level.damageSources().onFire(), 1000);
            merchant.push(2, 0.5, 2);
            merchant.setPos(merchant.position().add(3, 0, 0));
            check("a resident cannot be hurt", merchant.isAlive() && merchant.getHealth() == merchant.getMaxHealth());
        });
        then(45, () -> {
            check("and goes back to their place", merchant.position().distanceTo(spot(3)) < 0.6);
            onClient(() -> Minecraft.getInstance().gameMode.interact(Minecraft.getInstance().player,
                    Minecraft.getInstance().level.getEntity(merchant.getId()), InteractionHand.MAIN_HAND));
        });
        then(10, () -> onClient(() -> {
            check("a right click opens their screen", Minecraft.getInstance().screen instanceof ResidentScreen);
            Minecraft.getInstance().setScreen(null);
        }));
    }

    private void planTrade() {
        trade(() -> merchant, Newspaper.ITEM, 1, false);
        then(6, () -> {
            check("buying takes the price and gives the thing", Wallet.of(player) == 900 && count(Newspaper.ITEM.get()) == 1);
            command("soldi Dev1 99");
        });
        trade(() -> merchant, Newspaper.ITEM, 1, false);
        then(6, () -> {
            check("without the money, nothing", Wallet.of(player) == 99 && count(Newspaper.ITEM.get()) == 1);
            command("soldi Dev1 1000000");
        });
        trade(() -> merchant, Items.BREAD, -5, false);
        trade(() -> merchant, Items.BREAD, 65, false);
        trade(() -> merchant, Items.BREAD, Integer.MAX_VALUE, false);
        trade(() -> merchant, Items.BEDROCK, 1, false);
        trade(() -> merchant, Items.DIAMOND, 1, false);
        trade(() -> office, Items.BREAD, 1, false);
        then(6, () -> check("odd amounts, things not on sale, or somebody with another job: nothing", untouched()));
        then(1, () -> player.teleportTo(level, spot(3).x, spot(3).y, spot(3).z - 7, 0, 0));
        trade(() -> merchant, Items.BREAD, 1, false);
        then(6, () -> {
            check("from 7 blocks, nothing", untouched());
            stand();
            Good bread = People.goods(player, merchant).stream().filter(good -> good.item().is(Items.BREAD)).findFirst().orElseThrow();
            check("the goods come from the file", bread.price() == 150 && bread.sellPrice() == 0);
        });
        trade(() -> merchant, Items.BREAD, 64, false);
        then(6, () -> {
            check("64 loaves cost 64 times as much", Wallet.of(player) == 1_000_000 - 64 * 150 && count(Items.BREAD) == 64);
            for (int i = 0; i < player.getInventory().items.size(); i++) {
                if (player.getInventory().items.get(i).isEmpty()) player.getInventory().items.set(i, new ItemStack(Items.STICK, 64));
            }
            command("soldi Dev1 1000000");
        });
        trade(() -> merchant, Items.IRON_SWORD, 1, false);
        then(6, () -> {
            check("with a full inventory the thing falls at your feet", Wallet.of(player) == 980_000 && level.getEntitiesOfClass(
                    ItemEntity.class, player.getBoundingBox().inflate(3)).stream().anyMatch(item -> item.getItem().is(Items.IRON_SWORD)));
            player.getInventory().clearContent();
            player.getInventory().add(new ItemStack(Items.DIAMOND, 5));
            command("soldi Dev1 0");
        });
        trade(() -> merchant, Items.DIAMOND, 6, true);
        then(6, () -> check("nobody sells more than they have", Wallet.of(player) == 0 && count(Items.DIAMOND) == 5));
        trade(() -> merchant, Items.DIAMOND, 4, true);
        then(6, () -> check("selling pays and takes", Wallet.of(player) == 10_000 && count(Items.DIAMOND) == 1));
    }

    private void planFruit() {
        then(5, () -> {
            player.getInventory().clearContent();
            var goods = fruits();
            check("one fruit is on sale, for 100 million", goods.size() == 1 && goods.getFirst().price() == 100_000_000 && goods.getFirst().locked().isEmpty());
            fruit = goods.getFirst().item().getItem();
            check("and it stays the same", fruits().getFirst().item().is(fruit));
            command("soldi Dev1 250000000");
        });
        trade(() -> merchant, () -> fruit, 2, false);
        trade(() -> merchant, () -> fruit, 1, false);
        trade(() -> merchant, () -> fruit, 1, false);
        then(6, () -> {
            check("it can be bought once: " + Wallet.of(player), Wallet.of(player) == 150_000_000 && count(fruit) == 1);
            check("then it says it is sold", fruits().size() == 1 && fruits().getFirst().locked().isPresent());
            var data = level.getServer().getWorldData().overworldData();
            Set<Item> seen = new HashSet<>();
            boolean repeats = false;
            Item before = fruit;
            for (int i = 0; i < 30; i++) {
                data.setGameTime(data.getGameTime() + 24000);
                Item today = fruits().getFirst().item().getItem();
                repeats |= today == before || fruits().getFirst().locked().isPresent();
                seen.add(today);
                before = today;
            }
            check("every day brings another one: " + seen.size() + " in 30 days", !repeats && seen.size() > 5);
        });
    }

    private void planList() {
        then(1, () -> {
            var bad = JsonParser.parseString("""
                    {"job": "merchant", "goods": [{"item": "minecraft:stone", "price": 10, "sell_price": 11}, {"item": "minecraft:dirt", "price": -1},
                    {"item": "minecraft:sand", "sell_price": 5}, {"item": "minecraft:nothing_like_this", "price": 5}, {"item": "minecraft:clay"}]}""");
            var other = JsonParser.parseString("""
                    {"job": "marine_office", "goods": [{"item": "minecraft:sand", "price": 4}]}""");
            String read = Shop.describe(Map.of(CrazyPiece.id("bad"), bad, CrazyPiece.id("other"), other));
            check("a list that buys for more than anyone sells is discarded: " + read, read.equals("{MARINE_OFFICE=[minecraft:sand]}"));
        });
    }

    private void planVillage() {
        then(1, () -> {
            command("personaggio merchant");
            merchant.discard();
            office.discard();
            level.getEntitiesOfClass(Resident.class, player.getBoundingBox().inflate(60)).forEach(Resident::discard);
            level.setBlockAndUpdate(BELL, Blocks.BELL.defaultBlockState());
        });
        then(5, () -> {
            check("a bell alone is not a village", VillagePeople.populate(level, player) == 0);
            Villager villager = EntityType.VILLAGER.create(level);
            villager.setNoAi(true);
            villager.setPos(spot(16));
            level.addFreshEntity(villager);
        });
        then(5, () -> {
            VillagePeople.populate(level, player);
            var there = residents();
            check("a village gets everyone once: " + there, there.size() == Job.values().length && new HashSet<>(there).size() == there.size());
            check("nobody else comes later", VillagePeople.populate(level, player) == 0 && residents().size() == there.size());
        });
    }

    @Override
    void planSecondRun() {
        then(5, () -> {
            check("the village still has its people", residents().size() == Job.values().length);
            check("and after a restart nobody comes twice", VillagePeople.populate(level, player) == 0);
            level.getEntitiesOfClass(Resident.class, player.getBoundingBox().inflate(80)).stream()
                    .filter(resident -> resident.job() == Job.REVOLUTIONARY_CONTACT).findFirst().ifPresent(contact -> onClient(() ->
                            check("the client takes the contact for a merchant", Minecraft.getInstance().level.getEntity(contact.getId()) instanceof Resident seen
                                    && seen.shownJob() == Job.MERCHANT && seen.job() == Job.MERCHANT)));
        });
        then(10, this::finish);
    }

    // ---- aiuti

    private List<Job> residents() {
        return level.getEntitiesOfClass(Resident.class, player.getBoundingBox().inflate(80)).stream().map(Resident::job).toList();
    }

    private List<Good> fruits() {
        var items = Arrays.stream(DevilFruit.values()).map(each -> DevilFruits.stackOf(each).getItem()).toList();
        return People.goods(player, merchant).stream().filter(good -> items.contains(good.item().getItem())).toList();
    }

    private static Vec3 spot(int distance) {
        return new Vec3(FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() + 0.5 + distance);
    }

    private boolean untouched() {
        return Wallet.of(player) == 1_000_000 && count(Items.BREAD) == 0 && count(Items.BEDROCK) == 0 && count(Items.DIAMOND) == 0;
    }

    private int count(Item item) {
        return player.getInventory().countItem(item);
    }

    /** Il pacchetto vero, dal client. */
    private void trade(Supplier<Resident> with, Supplier<? extends Item> item, int amount, boolean selling) {
        then(2, () -> onClient(() -> PacketDistributor.sendToServer(new Trade(with.get().getId(), item.get(), amount, selling))));
    }

    private void trade(Supplier<Resident> with, Item item, int amount, boolean selling) {
        trade(with, () -> item, amount, selling);
    }
}
