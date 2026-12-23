package crazypiece.faction;

import crazypiece.bounty.Bounties;
import crazypiece.bounty.CrossGuild;
import crazypiece.data.SavedData;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * Ciò che gli altri sanno di un giocatore, mob compresi. Un rivoluzionario nascosto ha il volto di un civile, anche in rete. Non si
 * salva: si ricalcola da chi possiede i dati veri.
 */
public record PublicFace(Optional<Rank> rank, long bounty) {
    private static final PublicFace NOBODY = new PublicFace(Optional.empty(), 0);
    private static final StreamCodec<ByteBuf, PublicFace> STREAM_CODEC = StreamCodec.composite(
            Rank.STREAM_CODEC.apply(ByteBufCodecs::optional), PublicFace::rank,
            ByteBufCodecs.VAR_LONG, PublicFace::bounty,
            PublicFace::new);
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<PublicFace>> TYPE =
            SavedData.registerVisible("public_face", () -> NOBODY, STREAM_CODEC);

    static void load() {}

    public static PublicFace of(LivingEntity who) {
        return who.getExistingData(TYPE).orElse(NOBODY);
    }

    public @Nullable Faction faction() {
        return rank.map(Rank::faction).orElse(null);
    }

    /** Da chiamare quando cambia uno dei dati da cui dipende. */
    public static void refresh(ServerPlayer player) {
        Membership member = Membership.of(player);
        boolean hidden = member.isIn(Faction.REVOLUTIONARIES) && !member.exposed();
        var face = new PublicFace(hidden ? Optional.empty() : Membership.rankOf(player), Bounties.posted(player.server, player.getUUID()));
        if (face.equals(of(player))) return;
        player.setData(TYPE, face);
        CrossGuild.rate(player);
        player.refreshDisplayName();
    }
}
