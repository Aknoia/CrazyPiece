package crazypiece.money;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import crazypiece.CrazyPiece;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Una borsa di Belly nei forzieri del mondo. Le cifre stanno in {@code loot_modifiers/treasure.json}. */
final class TreasureModifier extends LootModifier {
    private static final String CHESTS = "chests/";
    private static final MapCodec<TreasureModifier> CODEC = RecordCodecBuilder.mapCodec(modifier -> codecStart(modifier).and(modifier.group(
            ExtraCodecs.POSITIVE_INT.fieldOf("least").forGetter(it -> it.least),
            ExtraCodecs.POSITIVE_INT.fieldOf("most").forGetter(it -> it.most))).apply(modifier, TreasureModifier::new));

    private final int least;
    private final int most;

    private TreasureModifier(LootItemCondition[] conditions, int least, int most) {
        super(conditions);
        this.least = least;
        this.most = Math.max(least, most);
    }

    static void register(IEventBus modBus) {
        DeferredRegister<MapCodec<? extends IGlobalLootModifier>> types = DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, CrazyPiece.ID);
        types.register("treasure", () -> CODEC);
        types.register(modBus);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (context.getQueriedLootTableId().getPath().startsWith(CHESTS)) loot.add(Cash.pouch(context.getRandom().nextInt(least, most + 1)));
        return loot;
    }

    @Override
    public MapCodec<TreasureModifier> codec() {
        return CODEC;
    }
}
