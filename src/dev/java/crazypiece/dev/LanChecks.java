package crazypiece.dev;

import crazypiece.bounty.Arrest;
import crazypiece.faction.Membership;
import crazypiece.faction.PublicFace;
import crazypiece.faction.Rank;
import crazypiece.fruit.DevilFruit;
import crazypiece.money.Exchange;
import crazypiece.money.ExchangeAction;
import crazypiece.money.Wallet;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;

import java.util.List;

/**
 * Due giocatori veri: {@code gradlew runCheckLan}, poi {@code gradlew runClient2 -PdevServer=localhost:25599}. Copre ciò che un giocatore
 * finto non può: che cosa riceve l'altro client, la rete e una disconnessione vera. Che cosa vede il secondo lo scrive {@link Watcher} nel suo log.
 */
final class LanChecks extends Checks {
    private static final int PORT = 25599;
    private static final int WAIT_SECONDS = 240;

    private ServerPlayer other;
    private long mine, his;

    @Override
    void planFirstRun() {
        then(1, () -> {
            prepare("wallet", "membership", "public_face", "own_bounty", "experience");
            level.getGameRules().getRule(GameRules.RULE_KEEPINVENTORY).set(true, level.getServer());
            command("taglia Dev1 0");
            command("fazione Dev1 nessuna");
            player.getInventory().clearContent();
        });
        then(5, () -> onClient(() -> {
            var server = Minecraft.getInstance().getSingleplayerServer();
            check("the world is open", server.publishServer(GameType.SURVIVAL, true, PORT));
            server.setUsesAuthentication(false);
        }));
        await(WAIT_SECONDS);
    }

    private void await(int left) {
        then(20, () -> {
            other = level.getServer().getPlayerList().getPlayerByName("Dev2");
            if (other == null && left > 0) {
                await(left - 1);
                return;
            }
            check("a second player is here", other != null);
            if (other == null) then(1, this::finish);
            else planTogether();
        });
    }

    private void planTogether() {
        then(20, () -> {
            DevilFruit.removeFrom(other);
            DevilFruit.removeFrom(player);
            other.setGameMode(GameType.SURVIVAL);
            other.teleportTo(level, FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() + 3.5, 180, 0);
            command("taglia Dev2 0");
            command("rango Dev2 captain");
            command("soldi Dev2 7000");
            command("soldi Dev1 1000");
            // Prima nascosto, poi scoperto, poi pirata: lo legge il secondo client.
            command("rango Dev1 officer");
        });
        then(40, () -> onClient(() -> {
            var body = Minecraft.getInstance().level.players().stream().filter(each -> each.getGameProfile().getName().equals("Dev2")).findFirst().orElse(null);
            check("this client knows his rank: " + (body == null ? null : PublicFace.of(body).rank()), body != null && PublicFace.of(body).rank().orElse(null) == Rank.CAPTAIN);
            check("and shows it by his name: " + body.getDisplayName().getString(), body.getDisplayName().getString().contains(Rank.CAPTAIN.title().getString()));
            check("but not his money or his merit", Wallet.of(body) == 0 && Membership.of(body).rank().isEmpty());
        }));
        then(20, () -> record("due_giocatori"));
        then(4, () -> file("record", false));
        then(2, () -> command("rango Dev1 rookie"));
        then(40, () -> {
            mine = Wallet.of(player);
            his = Wallet.of(other);
            other.getInventory().clearContent();
            other.getInventory().add(new ItemStack(Items.DIAMOND, 5));
            open();
        });
        then(20, () -> {
            check("the trade is open for both", Exchange.isOpen(player) && Exchange.isOpen(other));
            Exchange.act(other, ExchangeAction.offer(List.of(0), 2000));
            Exchange.act(player, ExchangeAction.offer(List.of(), 500));
        });
        then(40, () -> {
            Exchange.act(player, ExchangeAction.agree(Exchange.version(player)));
            Exchange.act(other, ExchangeAction.agree(Exchange.version(other)));
            check("traded", Wallet.of(player) == mine + 1500 && Wallet.of(other) == his - 1500 && count(player) == 5 && count(other) == 0);
        });
        then(20, () -> {
            command("taglia Dev2 3000000");
            player.setItemInHand(InteractionHand.OFF_HAND, Arrest.HANDCUFFS.toStack());
            other.invulnerableTime = 0;
            other.hurt(level.damageSources().playerAttack(player), 10_000);
        });
        then(40, () -> {
            check("a real player is arrested and stands up again: " + other.getHealth(), other.isAlive() && !other.hasDisconnected() && !level.getServer().getPlayerList().getPlayers().isEmpty());
            command("taglia Dev2 0");
            other.setHealth(other.getMaxHealth());
            other.teleportTo(level, FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() + 3.5, 180, 0);
            mine = Wallet.of(player);
            his = Wallet.of(other);
        });
        then(20, this::open);
        then(20, () -> {
            Exchange.act(player, ExchangeAction.offer(slots(player), 1000));
            Exchange.act(other, ExchangeAction.offer(List.of(), 1000));
            Exchange.act(player, ExchangeAction.agree(Exchange.version(player)));
            other.connection.disconnect(Component.literal("LAN check"));
        });
        then(40, () -> {
            check("he left halfway: nothing moved", !Exchange.isOpen(player) && Wallet.of(player) == mine && count(player) == 5);
            check("he is gone", level.getServer().getPlayerList().getPlayerByName("Dev2") == null);
            command("fazione Dev1 nessuna");
        });
        then(5, this::finish);
    }

    private void open() {
        Exchange.invite(player, other);
        Exchange.invite(other, player);
    }

    private static List<Integer> slots(ServerPlayer who) {
        for (int i = 0; i < 36; i++) if (who.getInventory().getItem(i).is(Items.DIAMOND)) return List.of(i);
        return List.of();
    }

    private static int count(Player who) {
        return who.getInventory().countItem(Items.DIAMOND);
    }

    @Override
    void planSecondRun() {
        planFirstRun();
    }
}
