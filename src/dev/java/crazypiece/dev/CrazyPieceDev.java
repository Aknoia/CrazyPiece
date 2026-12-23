package crazypiece.dev;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = CrazyPieceDev.ID, dist = Dist.CLIENT)
public final class CrazyPieceDev {
    static final String ID = "crazypiece_dev";

    static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ID, path);
    }

    public CrazyPieceDev(IEventBus modBus) {
        FxAuthor.registerIfRequested();
        FrameRecorder.registerIfRequested(NeoForge.EVENT_BUS);
        Checks.registerIfRequested(NeoForge.EVENT_BUS);
        OpenWorld.registerIfRequested(NeoForge.EVENT_BUS);
        Watcher.registerIfRequested(NeoForge.EVENT_BUS);
    }
}
