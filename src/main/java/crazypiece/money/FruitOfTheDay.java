package crazypiece.money;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import crazypiece.data.GameDay;
import crazypiece.data.WorldConfig;
import crazypiece.data.WorldData;
import crazypiece.fruit.DevilFruit;
import crazypiece.fruit.DevilFruits;
import crazypiece.people.Good;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/** Il frutto in vendita oggi: uno solo in tutto il mondo, diverso da quello di ieri. */
final class FruitOfTheDay {
    /** @param day il giorno di gioco; -1 prima del primo frutto */
    private record Offer(long day, DevilFruit fruit, boolean sold) {
        private static final Codec<Offer> CODEC = RecordCodecBuilder.create(offer -> offer.group(
                Codec.LONG.fieldOf("day").forGetter(Offer::day),
                StringRepresentable.fromEnum(DevilFruit::values).fieldOf("fruit").forGetter(Offer::fruit),
                Codec.BOOL.fieldOf("sold").forGetter(Offer::sold)).apply(offer, Offer::new));
    }

    private static final WorldData<Offer> DATA = WorldData.define("fruit_of_the_day", () -> new Offer(-1, DevilFruit.MERA, true), Offer.CODEC);
    private static ModConfigSpec.BooleanValue enabled;
    private static ModConfigSpec.LongValue price;

    private FruitOfTheDay() {}

    static void register() {
        WorldConfig.section("shop", builder -> {
            enabled = builder.comment("A merchant sells one random devil fruit a day.").define("fruitOfTheDay", true);
            // Shanks nel capitolo 19: un frutto si vende ad almeno 100 milioni.
            price = builder.comment("Its price, in Belly.").defineInRange("fruitPrice", 100_000_000L, 1, 1_000_000_000_000L);
        });
    }

    private static Offer today(MinecraftServer server) {
        Offer offer = DATA.get(server);
        long day = GameDay.of(server);
        if (offer.day == day) return offer;
        RandomSource random = server.overworld().getRandom();
        var others = Arrays.stream(DevilFruit.values()).filter(fruit -> offer.day < 0 || fruit != offer.fruit).toList();
        var next = new Offer(day, others.get(random.nextInt(others.size())), false);
        DATA.set(server, next);
        return next;
    }

    static List<Good> goods(MinecraftServer server) {
        if (!WorldConfig.read(enabled)) return List.of();
        Offer offer = today(server);
        return List.of(new Good(DevilFruits.stackOf(offer.fruit), WorldConfig.read(price), 0, 1,
                offer.sold ? Optional.of(Component.translatable("shop.crazypiece.fruit_sold")) : Optional.empty()));
    }

    static void bought(MinecraftServer server, Item item) {
        Offer offer = today(server);
        if (DevilFruits.stackOf(offer.fruit).is(item)) DATA.set(server, new Offer(offer.day, offer.fruit, true));
    }
}
