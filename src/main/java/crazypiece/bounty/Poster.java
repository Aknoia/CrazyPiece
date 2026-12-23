package crazypiece.bounty;

import com.mojang.authlib.GameProfile;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import crazypiece.CrazyPiece;
import crazypiece.money.Belly;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

/** Ciò che è stampato su un manifesto, il giorno in cui è uscito: la taglia può salire, la carta no. */
public record Poster(GameProfile profile, String epithet, long amount, Issuer issuer) {
    static final Codec<Poster> CODEC = RecordCodecBuilder.create(poster -> poster.group(
            ExtraCodecs.GAME_PROFILE.fieldOf("profile").forGetter(Poster::profile),
            Codec.STRING.fieldOf("epithet").forGetter(Poster::epithet),
            Codec.LONG.fieldOf("amount").forGetter(Poster::amount),
            Issuer.CODEC.fieldOf("issuer").forGetter(Poster::issuer)).apply(poster, Poster::new));

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(CrazyPiece.ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CrazyPiece.ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, CrazyPiece.ID);
    private static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, CrazyPiece.ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Poster>> COMPONENT = COMPONENTS.registerComponentType("poster",
            type -> type.persistent(CODEC).networkSynchronized(ByteBufCodecs.fromCodec(CODEC)));
    public static final DeferredBlock<PosterBlock> BLOCK = BLOCKS.registerBlock("poster", PosterBlock::new, PosterBlock.paper());
    public static final DeferredItem<BlockItem> ITEM = ITEMS.register("poster", () -> new BlockItem(BLOCK.get(), new Item.Properties()) {
        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
            Poster poster = stack.get(COMPONENT);
            if (poster == null) return;
            lines.add(Component.literal(poster.profile.getName()).withStyle(ChatFormatting.WHITE));
            if (!poster.epithet.isEmpty()) lines.add(Component.translatable("item.crazypiece.poster.epithet", poster.epithet).withStyle(ChatFormatting.GRAY));
            lines.add(poster.issuer.price(poster.amount).withStyle(ChatFormatting.GOLD));
        }
    });
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PosterBlockEntity>> ENTITY =
            ENTITIES.register("poster", () -> BlockEntityType.Builder.of(PosterBlockEntity::new, BLOCK.get()).build(null));

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        ENTITIES.register(modBus);
        COMPONENTS.register(modBus);
    }

    public static ItemStack of(Wanted wanted) {
        var stack = new ItemStack(ITEM.get());
        stack.set(COMPONENT, new Poster(wanted.profile(), wanted.epithet(), wanted.amount(), wanted.issuer()));
        return stack;
    }
}
