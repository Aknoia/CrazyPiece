package crazypiece.dev;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Prove senza mani, con {@code -Dcrazypiece.frames=cartella}. Finché nella cartella esiste il file {@code record}
 * salva un'immagine per tick, con davanti il nome scritto nel file; finché esiste {@code hold} tiene premuto il tasto R, finché esiste {@code use} il
 * tasto destro del mouse, finché esiste {@code choose} il tasto V. {@code scroll} contiene di quanti scatti girare la
 * rotella in giù, e sparisce subito.
 */
final class FrameRecorder {
    private static final String OUTPUT = System.getProperty("crazypiece.frames");
    private static final Map<String, InputConstants.Key> KEYS = Map.of(
            "hold", InputConstants.Type.KEYSYM.getOrCreate(InputConstants.KEY_R),
            "choose", InputConstants.Type.KEYSYM.getOrCreate(InputConstants.KEY_V),
            "use", InputConstants.Type.MOUSE.getOrCreate(InputConstants.MOUSE_BUTTON_RIGHT));

    private static final Set<String> HELD = new HashSet<>();
    private static long lastSaved;

    private FrameRecorder() {}

    static void registerIfRequested(IEventBus gameBus) {
        if (OUTPUT == null) return;
        gameBus.addListener((ClientTickEvent.Pre event) -> {
            KEYS.forEach(FrameRecorder::hold);
            scroll();
        });
        gameBus.addListener((RenderFrameEvent.Post event) -> save());
    }

    private static void hold(String file, InputConstants.Key key) {
        boolean wanted = Files.exists(Path.of(OUTPUT, file));
        if (wanted ? HELD.add(file) : HELD.remove(file)) KeyMapping.set(key, wanted);
    }

    private static void scroll() {
        var file = Path.of(OUTPUT, "scroll");
        if (!HELD.contains("choose") || !Files.exists(file)) return;
        try {
            int clicks = Integer.parseInt(Files.readString(file).strip());
            Files.delete(file);
            for (int i = 0; i < clicks; i++) {
                NeoForge.EVENT_BUS.post(new InputEvent.MouseScrollingEvent(0, -1, false, false, false, 0, 0));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void save() {
        var minecraft = Minecraft.getInstance();
        if (minecraft.level == null || !Files.exists(Path.of(OUTPUT, "record"))) return;
        long time = minecraft.level.getGameTime();
        if (time == lastSaved) return;
        lastSaved = time;
        String scene;
        try {
            scene = Files.readString(Path.of(OUTPUT, "record")).strip();
        } catch (IOException e) {
            return; // Le prove, su un altro thread, hanno appena finito la scena.
        }
        try (NativeImage image = Screenshot.takeScreenshot(minecraft.getMainRenderTarget())) {
            image.writeToFile(Path.of(OUTPUT, scene + (scene.isEmpty() ? "" : "-") + "%06d.png".formatted(time)));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
