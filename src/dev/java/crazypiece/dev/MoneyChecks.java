package crazypiece.dev;

import crazypiece.CrazyPiece;
import crazypiece.money.Belly;
import crazypiece.money.Wallet;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import crazypiece.money.Cash;
import crazypiece.money.Withdraw;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.neoforged.neoforge.network.PacketDistributor;
import java.util.Random;
import java.util.stream.IntStream;
import java.util.List;

/** Prove dei Belly, con {@code gradlew runCheckMoney}. */
final class MoneyChecks extends Checks {
    private static final long TEN_BILLION = 10_000_000_000L;

    private FakePlayer rival;

    @Override
    void planFirstRun() {
        then(1, () -> {
            prepare("wallet");
            player.getInventory().clearContent();
            keepInventory(false);
        });
        then(5, () -> {
            check("a new player has nothing", Wallet.of(player) == 0 && !Wallet.pay(player, 1) && Wallet.of(player) == 0);
            Wallet.earn(player, 3_000_000_000L);
            Wallet.earn(player, 3_000_000_000L);
            check("money goes past 5 billion", Wallet.of(player) == 6_000_000_000L);
        });
        then(5, () -> {
            onClient(() -> check("the client knows its own money", Wallet.of(Minecraft.getInstance().player) == 6_000_000_000L));
            check("a price higher than the balance is refused and takes nothing", !Wallet.pay(player, 6_000_000_001L) && Wallet.of(player) == 6_000_000_000L);
            check("negative amounts are errors, not discounts", refuses(() -> Wallet.pay(player, -5)) && refuses(() -> Wallet.earn(player, -5))
                    && refuses(() -> Wallet.collect(player, 1, -5)) && Wallet.of(player) == 6_000_000_000L && !Wallet.hasCollected(player));
            check("all of it can be spent", Wallet.pay(player, 6_000_000_000L) && Wallet.of(player) == 0);
            Wallet.earn(player, Long.MAX_VALUE);
            Wallet.earn(player, Long.MAX_VALUE);
            check("money stops at the largest number", Wallet.of(player) == Long.MAX_VALUE);
            command("soldi Dev1 250");
            command("soldi Dev1 -1");
            check("the command sets it and refuses less than zero", Wallet.of(player) == 250);
            check("a bounty is paid once", Wallet.collect(player, 12, 50) && !Wallet.collect(player, 12, 50) && Wallet.of(player) == 300
                    && Wallet.hasCollected(player, 12) && !Wallet.hasCollected(player, 13));
        });
        planText();
        planOther();
        planCash();
        then(5, () -> {
            command("soldi Dev1 " + TEN_BILLION);
            player.kill();
            check("a tenth falls to the ground in a pouch", Wallet.of(player) == TEN_BILLION / 10 * 9 && onGround() == TEN_BILLION / 10);
        });
        then(30, () -> onClient(() -> {
            Minecraft.getInstance().player.respawn();
            Minecraft.getInstance().setScreen(null);
        }));
        then(30, () -> {
            check("nothing is lost with it", money() == TEN_BILLION);
            level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(16)).forEach(item -> {
                player.getInventory().add(item.getItem().copy());
                item.discard();
            });
            depositAll();
            check("money survives death", Wallet.of(player) == TEN_BILLION && Wallet.hasCollected(player, 12));
        });
        then(5, () -> {
            onClient(() -> check("and the client still knows it", Wallet.of(Minecraft.getInstance().player) == TEN_BILLION));
            keepInventory(true);
            player.kill();
            check("whoever keeps the inventory keeps the money", Wallet.of(player) == TEN_BILLION && onGround() == 0);
        });
        then(30, () -> onClient(() -> {
            Minecraft.getInstance().player.respawn();
            Minecraft.getInstance().setScreen(null);
        }));
        then(30, () -> {
            check("after that too", Wallet.of(player) == TEN_BILLION);
            keepInventory(false);
        });
        then(5, this::finish);
    }

    // ---- contanti

    private void planCash() {
        then(5, () -> {
            command("soldi Dev1 1000000");
            var random = new Random(11);
            var pieces = Cash.pieces();
            boolean kept = true;
            for (int i = 0; i < 1000; i++) {
                // Inventario ora pieno di terra, ora libero: i pezzi che non ci stanno devono cadere, non sparire.
                if (i % 100 == 0) {
                    for (int slot = 0; slot < 36; slot++) {
                        ItemStack there = player.getInventory().getItem(slot);
                        if (i % 200 == 0 && there.isEmpty()) player.getInventory().setItem(slot, new ItemStack(Items.DIRT, 64));
                        else if (i % 200 != 0 && there.is(Items.DIRT)) player.getInventory().setItem(slot, ItemStack.EMPTY);
                    }
                }
                if (random.nextBoolean()) {
                    boolean pouch = random.nextInt(4) == 0;
                    ItemStack piece = pieces.get(random.nextInt(pieces.size()));
                    long amount = pouch ? random.nextLong(100_000) : Cash.worth(piece) * random.nextInt(70);
                    Cash.withdraw(player, pouch ? Cash.POUCH.get() : piece.getItem(), amount);
                } else {
                    player.getInventory().selected = random.nextInt(9);
                    player.setShiftKeyDown(random.nextBoolean());
                    if (Cash.worth(player.getMainHandItem()) > 0) player.gameMode.useItem(player, level, player.getMainHandItem(), InteractionHand.MAIN_HAND);
                }
                kept &= money() == 1_000_000;
            }
            player.setShiftKeyDown(false);
            check("1000 random deposits and withdrawals keep every Belly: " + Wallet.of(player) + " in the balance, " + onGround() + " on the ground",
                    kept && onGround() > 0 && Wallet.of(player) < 1_000_000);
            player.getInventory().clearContent();
            level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(16)).forEach(ItemEntity::discard);
            command("soldi Dev1 1000");
            onClient(() -> {
                Item five = Cash.pieces().get(1).getItem();
                for (Withdraw bad : List.of(new Withdraw(Items.DIAMOND, 100), new Withdraw(five, 7), new Withdraw(five, -5), new Withdraw(five, 65 * 5),
                        new Withdraw(five, Long.MAX_VALUE), new Withdraw(five, 0), new Withdraw(Cash.POUCH.get(), -1), new Withdraw(Cash.POUCH.get(), 0),
                        new Withdraw(Cash.POUCH.get(), 1001), new Withdraw(Cash.POUCH.get(), Long.MIN_VALUE))) PacketDistributor.sendToServer(bad);
            });
        });
        then(5, () -> {
            check("odd requests do nothing", Wallet.of(player) == 1000 && player.getInventory().isEmpty() && onGround() == 0);
            onClient(() -> PacketDistributor.sendToServer(new Withdraw(Cash.POUCH.get(), 700)));
        });
        then(5, () -> {
            check("a pouch holds any amount", Wallet.of(player) == 300 && Cash.worth(player.getInventory().getItem(0)) == 700);
            command("soldi Dev1 " + Long.MAX_VALUE);
            player.getInventory().selected = 0;
            player.gameMode.useItem(player, level, player.getMainHandItem(), InteractionHand.MAIN_HAND);
            check("a full balance refuses it instead of wasting it", Cash.worth(player.getMainHandItem()) == 700);
            player.getInventory().clearContent();
        });
    }

    private void depositAll() {
        player.getInventory().selected = 0;
        for (int slot = 0; slot < 36; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (Cash.worth(stack) == 0) continue;
            player.getInventory().setItem(slot, ItemStack.EMPTY);
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            player.gameMode.useItem(player, level, stack, InteractionHand.MAIN_HAND);
        }
    }

    private void keepInventory(boolean keep) {
        level.getGameRules().getRule(GameRules.RULE_KEEPINVENTORY).set(keep, level.getServer());
    }

    /** Tutto il suo denaro: saldo, tasche e ciò che gli è caduto. */
    private long money() {
        return Wallet.of(player) + IntStream.range(0, player.getInventory().getContainerSize()).mapToLong(slot -> Cash.worth(player.getInventory().getItem(slot))).sum() + onGround();
    }

    private long onGround() {
        return level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(16)).stream().mapToLong(item -> Cash.worth(item.getItem())).sum();
    }

    private void planText() {
        then(1, () -> onClient(() -> {
            var language = Minecraft.getInstance().getLanguageManager();
            for (String[] each : new String[][]{{"it_it", "."}, {"en_us", ","}}) {
                language.setSelected(each[0]);
                language.onResourceManagerReload(Minecraft.getInstance().getResourceManager());
                String wanted = "0 Belly|999 Belly|1#000 Belly|10#000#000#000 Belly".replace("#", each[1]);
                String shown = String.join("|", List.of(0L, 999L, 1000L, TEN_BILLION).stream().map(amount -> Belly.text(amount).getString()).toList());
                check(each[0] + " writes " + shown, shown.equals(wanted));
            }
        }));
    }

    /** Si guarda il dato arrivato all'altro client, non lo schermo. Un secondo dato, visibile a tutti, dice che il corpo riceve davvero. */
    private void planOther() {
        then(5, () -> {
            rival = seenRival("Rival", 4);
            Wallet.earn(rival, 777);
        });
        then(10, () -> {
            Wallet.earn(rival, 1);
            rival.setData(visible(), 5);
        });
        then(10, () -> {
            check("the other player has money on the server", Wallet.of(rival) == 778);
            var id = rival.getUUID();
            onClient(() -> {
                Player seen = Minecraft.getInstance().level.getPlayerByUUID(id);
                check("the client sees the other player", seen != null && seen.getData(visible()) == 5);
                check("but is never told their money", seen != null && !seen.hasData(NeoForgeRegistries.ATTACHMENT_TYPES.get(CrazyPiece.id("wallet"))));
            });
        });
        then(5, () -> leaveSeen(rival));
    }

    @SuppressWarnings("unchecked")
    private static AttachmentType<Integer> visible() {
        return (AttachmentType<Integer>) NeoForgeRegistries.ATTACHMENT_TYPES.get(CrazyPiece.id("operated"));
    }

    private static boolean refuses(Runnable action) {
        try {
            action.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    @Override
    void planSecondRun() {
        then(0, () -> {
            check("money is saved", Wallet.of(player) == TEN_BILLION);
            check("paid bounties are saved", Wallet.hasCollected(player, 12) && !Wallet.collect(player, 12, 50) && Wallet.of(player) == TEN_BILLION);
            onClient(() -> check("the client knows it at login", Wallet.of(Minecraft.getInstance().player) == TEN_BILLION));
        });
        then(5, this::finish);
    }
}
