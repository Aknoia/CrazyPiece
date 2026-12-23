package crazypiece.bounty;

import crazypiece.CrazyPiece;
import crazypiece.combat.Defeats;
import crazypiece.people.Fighter;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.portal.DimensionTransition;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

/** Con le manette nell'altra mano il colpo finale a un ricercato non uccide: lo arresta. */
public final class Arrest {
    private static final float HALF_HEART = 1;
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CrazyPiece.ID);
    public static final DeferredItem<Item> HANDCUFFS = ITEMS.register("handcuffs", () -> new Item(new Item.Properties().stacksTo(1)) {
        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
            lines.add(Component.translatable("item.crazypiece.handcuffs.use").withStyle(ChatFormatting.GRAY));
        }
    });

    private Arrest() {}

    public static void register(IEventBus modBus, IEventBus gameBus) {
        ITEMS.register(modBus);
        modBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) event.accept(HANDCUFFS.get());
        });
        // Priorità normale: il cuore di Goro Goro riparte prima, e chi è ancora in piedi non si arresta.
        gameBus.addListener((LivingDeathEvent event) -> {
            if (!(event.getSource().getEntity() instanceof ServerPlayer captor) || captor == event.getEntity() || !captor.getOffhandItem().is(HANDCUFFS.get())) return;
            if (event.getEntity() instanceof Fighter pirate && pirate.bounty() > 0) {
                event.setCanceled(true);
                Defeats.settle(pirate, event.getSource(), true);
                pirate.discard();
            }
            if (event.getEntity() instanceof ServerPlayer wanted && Bounties.posted(wanted.server, wanted.getUUID()) > 0) {
                event.setCanceled(true);
                // Chi ascolta la morte dopo di qui non la vede più: il conto si chiude da qui.
                Defeats.settle(wanted, event.getSource(), true);
                seize(wanted, captor);
            }
        });
    }

    /** Non perde nulla e torna dove rinascerebbe, con mezzo cuore. */
    private static void seize(ServerPlayer wanted, ServerPlayer captor) {
        wanted.setHealth(HALF_HEART);
        wanted.removeAllEffects();
        wanted.clearFire();
        wanted.stopRiding();
        wanted.displayClientMessage(Component.translatable("message.crazypiece.bounty.arrested", captor.getName()), false);
        // Al prossimo tick: qui il colpo che lo ha steso non è ancora finito.
        wanted.server.tell(new TickTask(wanted.server.getTickCount(), () -> {
            if (wanted.isAlive() && !wanted.hasDisconnected()) {
                wanted.changeDimension(wanted.findRespawnPositionAndUseSpawnBlock(true, DimensionTransition.DO_NOTHING));
            }
        }));
    }
}
