package crazypiece.money;

import crazypiece.CrazyPiece;
import crazypiece.people.People;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Il giocatore compra da un personaggio o gli vende qualcosa. Il prezzo non c'è: lo decide il server. */
public record Trade(int resident, Item item, int count, boolean selling) implements CustomPacketPayload {
    public static final Type<Trade> TYPE = new Type<>(CrazyPiece.id("trade"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Trade> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, Trade::resident,
            ByteBufCodecs.registry(Registries.ITEM), Trade::item,
            ByteBufCodecs.VAR_INT, Trade::count,
            ByteBufCodecs.BOOL, Trade::selling,
            Trade::new);

    public static void handle(Trade request, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) return;
        People.near(player, request.resident).ifPresent(resident -> {
            if (request.selling) Shop.sell(player, resident, request.item, request.count);
            else Shop.buy(player, resident, request.item, request.count);
            People.show(player, resident, false);
        });
    }

    @Override
    public Type<Trade> type() {
        return TYPE;
    }
}
