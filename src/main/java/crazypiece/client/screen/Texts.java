package crazypiece.client.screen;

import crazypiece.client.gui.Ink;
import crazypiece.faction.Faction;
import crazypiece.faction.Promotions;
import crazypiece.faction.Rank;
import crazypiece.fruit.DevilFruit;
import crazypiece.fruit.DevilFruits;
import crazypiece.haki.HakiForm;
import crazypiece.haki.HakiType;
import crazypiece.level.Experience;
import crazypiece.level.Stat;
import crazypiece.money.Belly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import java.util.Locale;

/** Le scritte e i colori delle stesse cose, uguali in ogni pagina. */
final class Texts {
    private Texts() {}

    static LocalPlayer player() {
        return Minecraft.getInstance().player;
    }

    static Component fruit() {
        DevilFruit fruit = DevilFruit.of(player());
        return fruit == null ? Component.translatable("screen.crazypiece.no_fruit") : DevilFruits.stackOf(fruit).getHoverName();
    }

    static int fruitColor() {
        DevilFruit fruit = DevilFruit.of(player());
        return fruit == null ? Ink.OFF : fruit.color();
    }

    static Component haki(HakiType type) {
        return Component.translatable("haki.crazypiece." + type.getSerializedName());
    }

    static Component haki(HakiForm form) {
        return Component.translatable("haki.crazypiece.form." + form.name().toLowerCase(Locale.ROOT));
    }

    static Component stat(Stat stat) {
        return Component.translatable("stat.crazypiece." + stat.getSerializedName());
    }

    static int color(Stat stat) {
        return switch (stat) {
            case STRENGTH -> Ink.BAD;
            case RESISTANCE -> Ink.STEEL;
            case AGILITY -> Ink.VIGOR;
            case SPIRIT -> Ink.HAKI;
            case FRUIT_POWER -> DevilFruit.of(player()) == null ? Ink.FOOD : fruitColor();
        };
    }

    /** Chi è il giocatore, sotto la sua figura. */
    static Stage.Caption self() {
        var player = player();
        DevilFruit fruit = DevilFruit.of(player);
        Component tag = fruit == null ? null
                : Component.translatable("screen.crazypiece.powers." + (DevilFruit.isActive(player) ? "on" : "off"));
        return new Stage.Caption(player.getName(),
                Component.translatable("screen.crazypiece.identity.level", Experience.of(player).level()).append(" · ").append(fruit()), tag);
    }

    /** Quanto ha chi è in quella fazione: ognuna conta una cosa diversa. */
    static Component progress(Player player, Faction faction) {
        return measured(faction, Promotions.progress(player, faction));
    }

    static Component needed(Rank rank) {
        return measured(rank.faction(), rank.needed());
    }

    private static Component measured(Faction faction, long amount) {
        return Component.translatable("faction.crazypiece." + faction.getSerializedName() + ".measure", Belly.number(amount));
    }

    /** Da tick a secondi, senza decimali inutili. */
    static Component seconds(int ticks) {
        return Component.literal((ticks % 20 == 0 ? "" + ticks / 20 : String.format(Locale.ROOT, "%.1f", ticks / 20f)) + " s");
    }
}
