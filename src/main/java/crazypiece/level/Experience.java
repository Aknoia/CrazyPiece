package crazypiece.level;

import com.mojang.serialization.Codec;
import crazypiece.data.SavedData;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Gli XP della mod, separati da quelli di Minecraft. Si salva solo il totale: il livello si calcola da qui, quindi i due
 * non possono contraddirsi.
 */
public record Experience(int total) {
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Experience>> TYPE =
            SavedData.register("experience", () -> new Experience(0), Codec.INT.xmap(Experience::new, Experience::total),
                    ByteBufCodecs.VAR_INT.map(Experience::new, Experience::total));

    public Experience {
        total = Math.max(total, 0);
    }

    private static final List<Consumer<ServerPlayer>> LISTENERS = new ArrayList<>();

    static void load() {}

    /** Avvisa quando un giocatore cambia livello. */
    public static void onNewLevel(Consumer<ServerPlayer> listener) {
        LISTENERS.add(listener);
    }

    public static Experience of(Player player) {
        return player.getExistingData(TYPE).orElseGet(() -> new Experience(0));
    }

    /** Chi ha appena raggiunto questo livello. */
    static Experience atLevel(int level) {
        return new Experience(LevelConfig.xpStep() * level * (level - 1) / 2);
    }

    public int level() {
        int level = 1;
        while (level < LevelConfig.maxLevel() && atLevel(level + 1).total <= total) level++;
        return level;
    }

    /** XP raccolti da quando è cominciato il livello. */
    public int gained() {
        return total - atLevel(level()).total;
    }

    /** XP che chiede il livello in corso, dall'inizio alla fine; 0 al livello massimo. */
    public int needed() {
        int level = level();
        return level == LevelConfig.maxLevel() ? 0 : LevelConfig.xpStep() * level;
    }

    static void add(ServerPlayer player, int points) {
        set(player, new Experience((int) Math.min((long) of(player).total + points, Integer.MAX_VALUE)));
    }

    /** L'unico punto che cambia gli XP: qui suona il livello raggiunto e, se scende, si controllano i TP. L'avviso lo mostra il client. */
    static void set(ServerPlayer player, Experience wanted) {
        int before = of(player).level();
        var experience = new Experience(Math.min(wanted.total, atLevel(LevelConfig.maxLevel()).total));
        player.setData(TYPE, experience);
        int level = experience.level();
        if (level == before) return;
        LISTENERS.forEach(listener -> listener.accept(player));
        if (level < before) {
            Stat.apply(player);
            return;
        }
        player.playNotifySound(SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.7f, 1);
    }
}
