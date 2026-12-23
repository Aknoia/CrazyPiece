package crazypiece.money;

import crazypiece.CrazyPiece;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Il giocatore ritira contanti dalla Panoramica. @param item un taglio o la borsa  @param amount in Belly */
public record Withdraw(Item item, long amount) implements CustomPacketPayload {
    public static final Type<Withdraw> TYPE = new Type<>(CrazyPiece.id("withdraw"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Withdraw> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.registry(Registries.ITEM), Withdraw::item, ByteBufCodecs.VAR_LONG, Withdraw::amount, Withdraw::new);

    public static void handle(Withdraw request, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.isAlive()) Cash.withdraw(player, request.item, request.amount);
    }

    @Override
    public Type<Withdraw> type() {
        return TYPE;
    }
}
