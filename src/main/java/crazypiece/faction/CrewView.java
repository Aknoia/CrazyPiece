package crazypiece.faction;

import crazypiece.data.SavedData;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;

/** Che cosa un giocatore sa della propria ciurma: una copia per la sua schermata. Il dato vero è in {@link Crews}. @param invite la ciurma che lo vuole */
public record CrewView(Optional<Shown> crew, Optional<String> invite) {
    public record Shown(String name, boolean friendly, List<Crew.Member> members) {
        private static final StreamCodec<ByteBuf, Crew.Member> MEMBER = StreamCodec.composite(
                UUIDUtil.STREAM_CODEC, Crew.Member::who, ByteBufCodecs.STRING_UTF8, Crew.Member::name, ByteBufCodecs.STRING_UTF8, Crew.Member::role, Crew.Member::new);
        private static final StreamCodec<ByteBuf, Shown> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, Shown::name, ByteBufCodecs.BOOL, Shown::friendly, MEMBER.apply(ByteBufCodecs.list()), Shown::members, Shown::new);

        public boolean has(UUID who) {
            return members.stream().anyMatch(member -> member.who().equals(who));
        }
    }

    private static final CrewView NONE = new CrewView(Optional.empty(), Optional.empty());
    private static final StreamCodec<ByteBuf, CrewView> STREAM_CODEC = StreamCodec.composite(
            Shown.STREAM_CODEC.apply(ByteBufCodecs::optional), CrewView::crew, ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs::optional), CrewView::invite, CrewView::new);
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<CrewView>> TYPE = SavedData.registerCopy("crew_view", () -> NONE, STREAM_CODEC);

    static void load() {}

    public static CrewView of(Player player) {
        return player.getExistingData(TYPE).orElse(NONE);
    }

    static void refresh(ServerPlayer player) {
        Crew crew = Crews.of(player.server, player.getUUID());
        var view = new CrewView(Optional.ofNullable(crew).map(it -> new Shown(it.name(), it.friendly(), it.members())),
                Optional.ofNullable(Crews.inviting(player)).map(Crew::name));
        if (!view.equals(of(player))) player.setData(TYPE, view);
    }
}
