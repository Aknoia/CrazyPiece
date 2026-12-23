package crazypiece.dev;

import crazypiece.client.screen.ExchangeScreen;
import crazypiece.money.Cash;
import crazypiece.money.Exchange;
import crazypiece.money.ExchangeAction;
import crazypiece.money.Wallet;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.stream.LongStream;
import java.util.stream.IntStream;

/** Prove dei guadagni e dello scambio fra giocatori, con {@code gradlew runCheckEarnings}. */
final class EarningsChecks extends Checks {
    private FakePlayer rival;

    @Override
    void planFirstRun() {
        then(1, () -> {
            prepare("wallet", "experience");
            player.getInventory().clearContent();
        });
        planEnemies();
        planChests();
        planExchange();
        then(5, this::finish);
    }

    // ---- guadagni

    private void planEnemies() {
        then(5, () -> {
            rival = rival("Rival", 4);
            Mob evoker = spawn(EntityType.EVOKER, 3);
            evoker.hurt(level.damageSources().playerAttack(rival), evoker.getMaxHealth() / 2);
            evoker.invulnerableTime = 0;
            evoker.hurt(level.damageSources().playerAttack(player), 1000);
            check("an evoker carries 3,000, shared by damage: " + Wallet.of(player) + " and " + Wallet.of(rival), Wallet.of(player) == 1500 && Wallet.of(rival) == 1500);
            spawn(EntityType.ZOMBIE, 3).hurt(level.damageSources().playerAttack(player), 1000);
            check("a zombie has no pockets", Wallet.of(player) == 1500);
            Mob farmed = EntityType.EVOKER.spawn(level, FLOOR.offset(0, 1, 3), MobSpawnType.SPAWNER);
            farmed.hurt(level.damageSources().playerAttack(player), 1000);
            check("one from a spawner pays a quarter: " + Wallet.of(player), Wallet.of(player) == 1500 + 750);
        });
    }

    private void planChests() {
        then(1, () -> {
            var worths = LongStream.range(0, 200).map(seed -> loot("chests/simple_dungeon", seed)).toArray();
            check("every chest of the world holds a pouch from 500 to 20,000: " + LongStream.of(worths).min().orElse(0) + " to " + LongStream.of(worths).max().orElse(0),
                    LongStream.of(worths).allMatch(worth -> worth >= 500 && worth <= 20_000) && LongStream.of(worths).distinct().count() > 100);
            check("other loot does not", loot("gameplay/fishing/junk", 1) == 0);
        });
    }

    private long loot(String table, long seed) {
        LootTable loot = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.withDefaultNamespace(table)));
        var params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, player.position());
        return loot.getRandomItems(params.create(LootContextParamSets.CHEST), seed).stream().mapToLong(Cash::worth).sum();
    }

    // ---- scambio

    private void planExchange() {
        then(5, () -> {
            leave(rival);
            rival = seenRival("Rival", 2);
        });
        open();
        then(5, () -> {
            onClient(() -> check("both asked: the trade opens", Minecraft.getInstance().screen instanceof ExchangeScreen));
            mine(List.of(0, 1), 500);
            theirs(List.of(0), 0);
            record("scambio");
        });
        then(20, () -> {
            file("record", false);
            agreeMine();
        });
        then(3, () -> {
            check("one yes is not enough", player.getInventory().countItem(Items.DIAMOND) == 5);
            Exchange.act(rival, ExchangeAction.agree(version()));
        });
        then(3, () -> {
            check("two are: things and money change hands", count(player, Items.DIAMOND) == 0 && count(player, Items.BREAD) == 0 && count(player, Items.EMERALD) == 7
                    && count(rival, Items.DIAMOND) == 5 && count(rival, Items.BREAD) == 10 && count(rival, Items.EMERALD) == 0 && Wallet.of(player) == 500 && Wallet.of(rival) == 1500);
            onClient(() -> check("and the screen closes", Minecraft.getInstance().screen == null));
        });

        // Dopo il primo sì, qualcosa cambia.
        cheat("a slot changed after the yes", () -> player.getInventory().setItem(0, new ItemStack(Items.DIRT, 5)));
        cheat("a thing thrown after the yes", () -> player.getInventory().setItem(0, ItemStack.EMPTY));
        cheat("part of the stack thrown", () -> player.getInventory().getItem(0).shrink(4));
        cheat("money spent after the yes", () -> Wallet.pay(player, 700));

        for (String state : new String[]{"nothing offered", "an offer", "one yes"}) {
            open();
            then(3, () -> {
                if (state.equals("nothing offered")) return;
                mine(List.of(0, 1), 500);
                theirs(List.of(0), 100);
            });
            then(3, () -> {
                if (state.equals("one yes")) agreeMine();
            });
            then(3, () -> leaveSeen(rival));
            then(3, () -> {
                check("they leave with " + state + ": nobody loses or gains", unchanged());
                onClient(() -> check("and the screen closes", Minecraft.getInstance().screen == null));
                // Il corpo di prima è uscito: un sì in ritardo non trova più lo scambio.
                Exchange.act(rival, ExchangeAction.agree(1));
                Exchange.act(player, ExchangeAction.agree(1));
                check("a late yes does nothing", unchanged());
                rival = seenRival("Rival", 2);
            });
        }

        open();
        then(3, () -> {
            for (ExchangeAction bad : List.of(ExchangeAction.offer(List.of(0, 0), 0), ExchangeAction.offer(List.of(36), 0), ExchangeAction.offer(List.of(-1), 0),
                    ExchangeAction.offer(List.of(20), 0), ExchangeAction.offer(List.of(), -1), ExchangeAction.offer(List.of(), 1001))) Exchange.act(player, bad);
            agreeMine();
        });
        then(3, () -> {
            Exchange.act(rival, ExchangeAction.agree(version()));
            check("odd offers are not taken: a trade of nothing", unchanged());
        });

        open();
        then(3, () -> rival.moveTo(rival.getX(), rival.getY(), rival.getZ() + 10));
        then(3, () -> {
            check("too far apart, it ends", unchanged() && !Exchange.isOpen(player));
            leaveSeen(rival);
        });
    }

    /** Il giocatore accetta, poi cambia ciò che offriva; l'altro dice sì alla proposta di prima. */
    private void cheat(String what, Runnable change) {
        int[] seen = new int[1];
        long[] before = new long[2];
        open();
        then(3, () -> {
            mine(List.of(0, 1), 500);
            theirs(List.of(0), 100);
        });
        then(3, this::agreeMine);
        then(3, () -> {
            seen[0] = version();
            change.run();
            before[0] = worth(player);
            before[1] = worth(rival);
            Exchange.act(rival, ExchangeAction.agree(seen[0]));
            check(what + ": the other's yes no longer counts", worth(player) == before[0] && worth(rival) == before[1] && count(rival, Items.EMERALD) == 7
                    && count(player, Items.EMERALD) == 0 && version() > seen[0]);
        });
        then(3, () -> onClient(() -> Minecraft.getInstance().screen.onClose()));
        then(3, () -> check("closing the screen ends it", !Exchange.isOpen(player)));
    }

    /** Riempie le tasche dei due e apre lo scambio: chi invita per secondo accetta. */
    private void open() {
        then(3, () -> {
            for (ServerPlayer each : List.of(player, rival)) each.getInventory().clearContent();
            player.getInventory().setItem(0, new ItemStack(Items.DIAMOND, 5));
            player.getInventory().setItem(1, new ItemStack(Items.BREAD, 10));
            rival.getInventory().setItem(0, new ItemStack(Items.EMERALD, 7));
            command("soldi Dev1 1000");
            Wallet.pay(rival, Wallet.of(rival));
            Wallet.earn(rival, 1000);
            level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(16)).forEach(ItemEntity::discard);
            Exchange.invite(rival, player);
            check("one invitation opens nothing", !Exchange.isOpen(player));
            Exchange.invite(player, rival);
        });
    }

    private boolean unchanged() {
        return Wallet.of(player) == 1000 && Wallet.of(rival) == 1000 && count(player, Items.DIAMOND) == 5 && count(player, Items.BREAD) == 10 && count(rival, Items.EMERALD) == 7
                && level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(16)).isEmpty();
    }

    /** Un numero che cambia se qualcosa entra o esce. */
    private static long worth(ServerPlayer who) {
        return Wallet.of(who) + IntStream.range(0, 36).mapToLong(slot -> (Item.getId(who.getInventory().getItem(slot).getItem()) + 1L) * 100_000 * who.getInventory().getItem(slot).getCount()).sum();
    }

    private static int count(ServerPlayer who, Item item) {
        return who.getInventory().countItem(item);
    }

    private int version() {
        return Exchange.version(player);
    }

    private void mine(List<Integer> slots, long belly) {
        onClient(() -> PacketDistributor.sendToServer(ExchangeAction.offer(slots, belly)));
    }

    private void theirs(List<Integer> slots, long belly) {
        Exchange.act(rival, ExchangeAction.offer(slots, belly));
    }

    private void agreeMine() {
        int seen = version();
        onClient(() -> PacketDistributor.sendToServer(ExchangeAction.agree(seen)));
    }

    @Override
    void planSecondRun() {
        then(5, () -> check("money is saved after a trade", Wallet.of(player) == 1000 && count(player, Items.DIAMOND) == 5));
        then(5, this::finish);
    }
}
