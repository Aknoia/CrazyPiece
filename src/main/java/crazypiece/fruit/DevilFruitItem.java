package crazypiece.fruit;

import crazypiece.CrazyPiece;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** Un frutto del diavolo: chi lo mangia ne prende il potere. Come nel manga, un secondo frutto uccide. */
final class DevilFruitItem extends Item {
    private static final FoodProperties FOOD =
            new FoodProperties.Builder().nutrition(4).saturationModifier(0.3f).alwaysEdible().build();

    private static final ResourceKey<DamageType> SECOND_FRUIT =
            ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("second_fruit"));

    private final DevilFruit fruit;

    DevilFruitItem(DevilFruit fruit) {
        super(new Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant().food(FOOD));
        this.fruit = fruit;
    }

    DevilFruit fruit() {
        return fruit;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity eater) {
        ItemStack left = super.finishUsingItem(stack, level, eater);
        if (!level.isClientSide && eater instanceof Player player) {
            if (DevilFruit.of(player) != null) {
                player.hurt(level.damageSources().source(SECOND_FRUIT), Float.MAX_VALUE);
            } else {
                fruit.giveTo(player);
                player.displayClientMessage(
                        Component.translatable("message.crazypiece.power",
                                Component.keybind("key.crazypiece.use_move"),
                                Component.keybind("key.crazypiece.choose_move")), true);
            }
        }
        return left;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.crazypiece.devil_fruit").withStyle(ChatFormatting.GRAY));
    }
}
