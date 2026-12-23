package crazypiece.fruit;

import crazypiece.CrazyPiece;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Gli oggetti dei frutti. */
public final class DevilFruits {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CrazyPiece.ID);


    private DevilFruits() {}

    /** L'oggetto di un frutto, per mostrarne nome e icona. */
    public static ItemStack stackOf(DevilFruit fruit) {
        return ITEMS.getEntries().stream()
                .filter(item -> item.get() instanceof DevilFruitItem edible && edible.fruit() == fruit)
                .findFirst().map(ItemStack::new).orElse(ItemStack.EMPTY);
    }

    public static void register(IEventBus modBus) {
        DevilFruit.register(NeoForge.EVENT_BUS);
        Forms.register();
        for (DevilFruit fruit : DevilFruit.values()) ITEMS.register(fruit.item(), () -> new DevilFruitItem(fruit));
        ITEMS.register(modBus);
        Sea.register(NeoForge.EVENT_BUS);
        modBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) ITEMS.getEntries().forEach(item -> event.accept(item.get()));
        });
    }
}
