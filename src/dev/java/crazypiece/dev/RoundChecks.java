package crazypiece.dev;

import crazypiece.bounty.Arrest;
import crazypiece.bounty.Bounties;
import crazypiece.bounty.Claims;
import crazypiece.bounty.Issuer;
import crazypiece.faction.CrewRequest;
import crazypiece.faction.CrewView;
import crazypiece.faction.Factions;
import crazypiece.faction.Membership;
import crazypiece.faction.Rank;
import crazypiece.fruit.DevilFruit;
import crazypiece.money.Shop;
import crazypiece.money.Wallet;
import crazypiece.people.Fighter;
import crazypiece.people.Job;
import crazypiece.people.Patrols;
import crazypiece.people.People;
import crazypiece.people.Resident;
import crazypiece.people.Speak;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/** Il giro intero delle fasi 6, 7 e 8, da civile senza un Belly fino all'acquisto, con {@code gradlew runCheckRound}. */
final class RoundChecks extends Checks {
    private Resident resident;
    private FakePlayer hunter;

    @Override
    void planFirstRun() {
        then(1, () -> {
            prepare("wallet", "membership", "public_face", "own_bounty", "experience");
            level.getGameRules().getRule(GameRules.RULE_KEEPINVENTORY).set(false, level.getServer());
            command("taglia Dev1 0");
            command("fazione Dev1 nessuna");
            command("taglia Rival 0");
            DevilFruit.removeFrom(player);
            player.getInventory().clearContent();
            player.getInventory().add(new ItemStack(Items.BLACK_BANNER));
            place(Job.PIRATE_RECRUITER);
        });
        then(5, () -> onClient(() -> PacketDistributor.sendToServer(new Speak(resident.getId(), "join"))));
        then(5, () -> {
            check("he raises the flag: " + Membership.of(player).rank(), Membership.rankOf(player).orElse(null) == Rank.ROOKIE);
            onClient(() -> {
                Minecraft.getInstance().setScreen(null);
                PacketDistributor.sendToServer(new CrewRequest(CrewRequest.Kind.FOUND, player.getUUID(), "Giro intero"));
            });
        });
        then(10, () -> {
            check("and has a crew", CrewView.of(player).crew().isPresent());
            resident.discard();
            LivingEntity villager = spawn(EntityType.VILLAGER, 6);
            for (int i = 0; i < 5; i++) {
                Fighter marine = Patrols.place(level, Fighter.Kind.MARINE_SOLDIER, player.position().add(1, 0, 2));
                marine.hurt(level.damageSources().playerAttack(player), 10_000);
            }
            check("somebody saw it", villager.isAlive() && Bounties.posted(level.getServer(), player.getUUID()) == 0);
        });
        later(210, () -> {
            check("the poster is out: " + Bounties.posted(level.getServer(), player.getUUID()), Bounties.posted(level.getServer(), player.getUUID()) == 1_000_000);
            check("and he is Wanted", Membership.rankOf(player).orElse(null) == Rank.WANTED);
            check("the marines paid him: " + Wallet.of(player), Wallet.of(player) == 5000);
            hunter = rival("Rival", 3);
            Claims.collect(hunter, Issuer.WORLD_GOVERNMENT);
            Factions.setRank(hunter, Rank.NOVICE);
            hunter.setItemInHand(InteractionHand.OFF_HAND, Arrest.HANDCUFFS.toStack());
            player.invulnerableTime = 0;
            player.hurt(level.damageSources().playerAttack(hunter), 10_000);
        });
        then(5, () -> {
            check("arrested, with his things", player.isAlive() && player.getInventory().countItem(Items.BLACK_BANNER) == 1 && Wallet.of(player) == 5000);
            check("the bounty stays", Bounties.posted(level.getServer(), player.getUUID()) == 1_000_000);
            hunter.setPos(player.getX(), player.getY(), player.getZ() + 2);
            long before = Wallet.of(hunter);
            place(Job.MARINE_OFFICE);
            People.choose(hunter, resident, "collect");
            check("the office pays the hunter: " + (Wallet.of(hunter) - before), Wallet.of(hunter) - before == 1_000_000);
            check("who rises", Membership.of(hunter).merit() == 1_000_000 && Membership.of(hunter).prize() == 1_000_000);
            resident.discard();
            place(Job.MERCHANT);
            check("and buys a shield", Shop.buy(hunter, resident, Items.SHIELD, 1) && Wallet.of(hunter) - before == 980_000 && hunter.getInventory().countItem(Items.SHIELD) == 1);
            resident.discard();
            leave(hunter);
        });
        then(5, this::finish);
    }

    private void place(Job job) {
        resident = Resident.place(level, job, player.position().add(1, 0, 3), 180);
    }

    @Override
    void planSecondRun() {
        then(5, () -> {
            check("the pirate comes back as he was", Bounties.posted(level.getServer(), player.getUUID()) == 1_000_000 && Membership.rankOf(player).orElse(null) == Rank.WANTED
                    && Wallet.of(player) == 5000 && CrewView.of(player).crew().isPresent());
            command("fazione Dev1 nessuna");
            command("taglia Dev1 0");
        });
        then(5, this::finish);
    }
}
