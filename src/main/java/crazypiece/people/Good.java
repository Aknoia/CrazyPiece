package crazypiece.people;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/**
 * Una merce, come la vede un giocatore.
 *
 * @param price     quanto la fa pagare il personaggio; 0 se non la vende
 * @param sellPrice quanto la paga lui; 0 se non la compra
 * @param most      quante se ne possono prendere in una volta
 * @param locked    perché questo giocatore non può averla
 */
public record Good(ItemStack item, long price, long sellPrice, int most, Optional<Component> locked) {
    static final StreamCodec<RegistryFriendlyByteBuf, Good> STREAM_CODEC = StreamCodec.composite(
            ItemStack.STREAM_CODEC, Good::item,
            ByteBufCodecs.VAR_LONG, Good::price,
            ByteBufCodecs.VAR_LONG, Good::sellPrice,
            ByteBufCodecs.VAR_INT, Good::most,
            ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs::optional), Good::locked,
            Good::new);

    public Good withPrice(long asked) {
        return new Good(item, asked, sellPrice, most, locked);
    }
}
