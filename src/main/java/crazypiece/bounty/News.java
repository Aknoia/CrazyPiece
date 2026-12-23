package crazypiece.bounty;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import crazypiece.data.GameDay;
import crazypiece.data.WorldData;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/**
 * Una notizia: qualcuno è diventato ricercato o vale di più.
 *
 * @param first vero se è il suo primo manifesto
 */
public record News(long day, String name, String epithet, long amount, boolean first, Issuer issuer) {
    static final Codec<News> CODEC = RecordCodecBuilder.create(news -> news.group(
            Codec.LONG.fieldOf("day").forGetter(News::day),
            Codec.STRING.fieldOf("name").forGetter(News::name),
            Codec.STRING.fieldOf("epithet").forGetter(News::epithet),
            Codec.LONG.fieldOf("amount").forGetter(News::amount),
            Codec.BOOL.fieldOf("first").forGetter(News::first),
            Issuer.CODEC.optionalFieldOf("issuer", Issuer.WORLD_GOVERNMENT).forGetter(News::issuer)).apply(news, News::new));
    private static final int KEPT = 10;
    private static final WorldData<List<News>> DATA = WorldData.define("news", List::of, CODEC.listOf());

    /** Le ultime, dalla più recente. */
    static List<News> latest(MinecraftServer server) {
        return DATA.get(server);
    }

    static void publish(MinecraftServer server, Wanted wanted, boolean first) {
        var news = new News(GameDay.of(server), wanted.profile().getName(), wanted.epithet(), wanted.amount(), first, wanted.issuer());
        var all = new ArrayList<News>();
        all.add(news);
        all.addAll(latest(server));
        DATA.set(server, List.copyOf(all.subList(0, Math.min(all.size(), KEPT))));
        PacketDistributor.sendToAllPlayers(new NewsFlash(news));
    }
}
