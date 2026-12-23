package crazypiece.bounty;

import crazypiece.data.SavedData;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Che cosa un giocatore sa della propria taglia: una copia per la sua schermata. Il dato vero è in {@link WantedList}. */
public record OwnBounty(long amount, long owed, String epithet, boolean mayName) {
    private static final OwnBounty NONE = new OwnBounty(0, 0, "", false);
    private static final StreamCodec<ByteBuf, OwnBounty> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, OwnBounty::amount,
            ByteBufCodecs.VAR_LONG, OwnBounty::owed,
            ByteBufCodecs.STRING_UTF8, OwnBounty::epithet,
            ByteBufCodecs.BOOL, OwnBounty::mayName,
            OwnBounty::new);
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<OwnBounty>> TYPE =
            SavedData.registerCopy("own_bounty", () -> NONE, STREAM_CODEC);

    static void load() {}

    public static OwnBounty of(Player player) {
        return player.getExistingData(TYPE).orElse(NONE);
    }

    static void refresh(ServerPlayer player) {
        Wanted wanted = WantedList.of(player.server).find(player.getUUID(), Issuer.WORLD_GOVERNMENT);
        // Finché non c'è il manifesto non lo sa nemmeno lui.
        var own = wanted == null || !wanted.isPosted() ? NONE : new OwnBounty(wanted.amount(), wanted.owed(), wanted.epithet(), wanted.mayName());
        if (!own.equals(of(player))) player.setData(TYPE, own);
    }
}
