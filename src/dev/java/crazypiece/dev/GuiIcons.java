package crazypiece.dev;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.function.Consumer;

/** Le icone dell'interfaccia, 16 per 16: una per mossa, più quelle di sezioni, Ambizioni e statistiche, bianche perché si colorano a schermo. */
final class GuiIcons {
    private static final int SIZE = 16;
    private static final Color INK = new Color(0x140C14);

    /** Dal più scuro al più chiaro. */
    record Ramp(Color dark, Color mid, Color light, Color hot) {}

    private static final Ramp FIRE = new Ramp(new Color(0xB8340E), new Color(0xFF8A3D), new Color(0xFFC94F), new Color(0xFFF6D0));
    private static final Ramp BOLT = new Ramp(new Color(0x2C62BE), new Color(0x6FC8FF), new Color(0xB9E8FF), Color.WHITE);
    private static final Ramp ICE = new Ramp(new Color(0x2F6C93), new Color(0x74B9DA), new Color(0xB9E6F6), Color.WHITE);
    private static final Ramp RUBBER = new Ramp(new Color(0x8A1C16), new Color(0xD8342B), new Color(0xFF8A7E), Color.WHITE);
    private static final Ramp FUR = new Ramp(new Color(0x3A2716), new Color(0xD9A441), new Color(0xF6E3B4), Color.WHITE);
    private static final Ramp SCALPEL = new Ramp(new Color(0x1F5E86), new Color(0x5CC8E8), new Color(0xB5ECF8), Color.WHITE);
    private static final Ramp HAKI = new Ramp(new Color(0x5636A0), new Color(0xB796FF), new Color(0xDCCBFF), Color.WHITE);
    private static final Ramp PLAIN = new Ramp(new Color(0x9A9A9A), new Color(0xD8D8D8), Color.WHITE, Color.WHITE);
    private static final Color SKIN = new Color(0xF2B98A);
    private static final Color SKIN_SHADE = new Color(0xC57F52);
    private static final Color BLACK = new Color(0x2A2036);
    private static final Color RED = new Color(0xFF4A44);

    private final BufferedImage image = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
    private final Graphics2D graphics = image.createGraphics();
    final Ramp ramp;

    private GuiIcons(Ramp ramp) {
        this.ramp = ramp;
    }

    /** @param assets la cartella {@code assets/crazypiece} */
    static void write(Path assets) {
        Path moves = assets.resolve("textures/gui/sprites/move");
        Path icons = assets.resolve("textures/gui/sprites/icon");
        writeFire(moves);
        writeLightning(moves);
        writeIce(moves);
        writeRubber(moves);
        writeLeopard(moves);
        writeSurgery(moves);
        ParamishaIcons.write(moves);
        ThirdWaveIcons.write(moves);
        writeHaki(moves);
        writeSigns(icons);
        writeStates(assets.resolve("textures/mob_effect"));
    }

    /** Gli stati che si vedono nell'inventario. */
    private static void writeStates(Path to) {
        save(to, "frozen", ICE, it -> {
            it.line(it.ramp.mid, 2, 8, 1, 8, 15);
            it.line(it.ramp.mid, 2, 1, 8, 15, 8);
            it.line(it.ramp.light, 1, 3, 3, 12, 12);
            it.line(it.ramp.light, 1, 12, 3, 3, 12);
            it.box(it.ramp.hot, 7, 7, 2, 2);
        });
        save(to, "unconscious", HAKI, it -> {
            it.shape(it.ramp.dark, 0, 8, 4, 5, 12, 5, 16, 8, 12, 12, 4, 12);
            it.shape(it.ramp.hot, 2, 8, 5, 6, 11, 6, 14, 8, 11, 11, 5, 11);
            it.line(it.ramp.dark, 1, 2, 3, 13, 3);
        });
    }

    static void save(Path folder, String name, Ramp ramp, Consumer<GuiIcons> drawing) {
        var icon = new GuiIcons(ramp);
        drawing.accept(icon);
        icon.outline();
        HakiTextures.save(icon.image, folder.resolve(name + ".png"));
    }

    private static void writeFire(Path to) {
        save(to, "hiken", FIRE, it -> {
            it.shape(it.ramp.dark, 1, 8, 6, 2, 5, 6, 10, 4, 10, 12, 5, 11, 6, 14);
            it.shape(it.ramp.mid, 2, 8, 7, 4, 10, 5, 10, 11, 6, 11);
            it.shape(it.ramp.light, 5, 8, 9, 6, 9, 10);
            it.fist(9, 5, SKIN, SKIN_SHADE);
        });
        save(to, "higan", FIRE, it -> {
            it.box(SKIN, 1, 8, 4, 5);
            it.box(SKIN, 4, 8, 4, 2);
            it.box(SKIN, 3, 5, 2, 3);
            it.box(SKIN_SHADE, 1, 12, 4, 1);
            for (int[] shot : new int[][]{{9, 8}, {12, 5}, {12, 11}}) {
                it.box(it.ramp.dark, shot[0] - 1, shot[1] - 1, 4, 3);
                it.box(it.ramp.light, shot[0], shot[1] - 1, 2, 3);
                it.box(it.ramp.hot, shot[0] + 1, shot[1], 1, 1);
            }
        });
        save(to, "kagero", FIRE, it -> {
            it.line(it.ramp.dark, 2, 1, 5, 5, 4, 8, 6, 11, 9);
            it.line(it.ramp.mid, 1, 1, 9, 4, 10, 7, 9, 10, 10);
            it.line(it.ramp.dark, 1, 2, 13, 6, 12, 9, 12);
            it.ball(9, 5, 6);
        });
        save(to, "shiranui", FIRE, it -> {
            for (int y : new int[]{0, 5}) {
                it.line(it.ramp.dark, 3, 2, 9 + y, 11, 3 + y);
                it.line(it.ramp.light, 1, 2, 9 + y, 12, 2 + y);
                it.shape(it.ramp.hot, 14, 1 + y, 10, 1 + y, 13, 5 + y);
            }
        });
        save(to, "otebisha", FIRE, it -> {
            for (int[] jet : new int[][]{{1, 1, 4}, {4, 8, 11}}) {
                int x = jet[0];
                int y = jet[1];
                it.shape(it.ramp.dark, x, y + 3, x + 8, y, x + 11, y + 3, x + 8, y + 6);
                it.shape(it.ramp.mid, x + 1, y + 3, x + 8, y + 1, x + 10, y + 3, x + 8, y + 5);
                it.line(it.ramp.hot, 1, x + 5, y + 3, x + 9, y + 3);
            }
        });
        save(to, "jujika", FIRE, it -> {
            it.box(it.ramp.dark, 6, 1, 5, 14);
            it.box(it.ramp.dark, 2, 4, 13, 5);
            it.box(it.ramp.mid, 7, 1, 3, 13);
            it.box(it.ramp.mid, 2, 5, 12, 3);
            it.box(it.ramp.hot, 8, 2, 1, 11);
            it.box(it.ramp.hot, 3, 6, 10, 1);
        });
        save(to, "kaen_ryuo", FIRE, it -> {
            for (int i = 0; i < 3; i++) {
                int x = 2 + i * 4;
                it.shape(it.ramp.dark, x, 13, x + 1, 6, x + 5, 1, x + 3, 7, x + 3, 13);
                it.shape(it.ramp.light, x + 1, 12, x + 2, 6, x + 4, 3, x + 2, 9);
            }
            it.box(it.ramp.mid, 2, 12, 11, 2);
        });
        save(to, "hotarubi", FIRE, it -> {
            for (int[] spark : new int[][]{{3, 3}, {10, 2}, {6, 7}, {12, 8}, {2, 11}, {9, 12}}) {
                it.box(it.ramp.dark, spark[0] - 1, spark[1], 4, 2);
                it.box(it.ramp.dark, spark[0], spark[1] - 1, 2, 4);
                it.box(it.ramp.light, spark[0], spark[1], 2, 2);
                it.box(it.ramp.hot, spark[0], spark[1], 1, 1);
            }
        });
        save(to, "hibashira", FIRE, it -> {
            it.shape(it.ramp.dark, 4, 14, 5, 4, 8, 0, 11, 4, 12, 14);
            it.shape(it.ramp.mid, 5, 14, 6, 5, 8, 2, 10, 5, 11, 14);
            it.box(it.ramp.hot, 8, 5, 1, 9);
            it.line(it.ramp.light, 1, 2, 12, 5, 14, 11, 14, 14, 12);
            it.line(it.ramp.light, 1, 4, 8, 12, 6);
        });
        save(to, "enjomo", FIRE, it -> {
            for (int i = 0; i < 5; i++) it.flame(1 + i * 3, i % 4 == 0 ? 11 : 13, i % 4 == 0 ? 6 : i == 2 ? 6 : 7);
            it.ring(it.ramp.light, 1, 9, 13, 5);
        });
        save(to, "kyokaen", FIRE, it -> {
            it.shape(it.ramp.dark, 8, 0, 13, 4, 13, 11, 8, 15, 3, 11, 3, 4);
            it.shape(it.ramp.mid, 8, 2, 12, 5, 12, 10, 8, 13, 4, 10, 4, 5);
            it.shape(it.ramp.light, 8, 4, 10, 6, 10, 9, 8, 11, 6, 9, 6, 6);
            it.line(it.ramp.hot, 1, 5, 9, 9, 4);
        });
        save(to, "entei", FIRE, it -> {
            for (int i = 0; i < 8; i++) {
                double angle = Math.PI * i / 4;
                it.line(it.ramp.dark, 2, 8, 8, (int) Math.round(7.5 + 7 * Math.cos(angle)), (int) Math.round(7.5 + 7 * Math.sin(angle)));
            }
            it.ball(2, 2, 11);
        });
    }

    private static void writeLightning(Path to) {
        save(to, "lightning_step", BOLT, it -> {
            it.line(it.ramp.dark, 1, 1, 4, 6, 4);
            it.line(it.ramp.dark, 1, 0, 8, 5, 8);
            it.line(it.ramp.dark, 1, 1, 12, 4, 12);
            it.bolt(6, 1);
        });
        save(to, "vari", BOLT, it -> {
            it.box(SKIN, 1, 5, 4, 6);
            it.box(SKIN_SHADE, 1, 10, 4, 1);
            it.line(it.ramp.dark, 3, 5, 8, 8, 4, 9, 9, 14, 6);
            it.line(it.ramp.light, 1, 5, 8, 8, 4, 9, 9, 14, 6);
            it.line(it.ramp.mid, 1, 6, 10, 9, 13, 12, 12);
        });
        save(to, "kari", BOLT, it -> {
            it.ring(it.ramp.dark, 1, 1, 13, 13);
            for (int i = 0; i < 8; i++) {
                double angle = Math.PI * (i + 0.5) / 4;
                it.line(it.ramp.mid, 1, 8, 8, (int) Math.round(7.5 + 6 * Math.cos(angle)), (int) Math.round(7.5 + 6 * Math.sin(angle)));
            }
            it.ball(5, 5, 5);
        });
        save(to, "el_thor", BOLT, it -> {
            it.box(new Color(0x6C7486), 2, 1, 12, 3);
            it.box(new Color(0xA7AFBF), 4, 0, 7, 2);
            it.box(it.ramp.dark, 5, 4, 6, 10);
            it.box(it.ramp.mid, 6, 4, 4, 10);
            it.box(it.ramp.hot, 7, 4, 2, 10);
            it.line(it.ramp.light, 1, 2, 13, 5, 14, 10, 14, 13, 13);
        });
        save(to, "hino", BOLT, it -> {
            it.shape(it.ramp.dark, 8, 5, 4, 1, 0, 3, 3, 9, 7, 10, 8, 14, 9, 10, 13, 9, 15, 3, 12, 1);
            it.line(it.ramp.mid, 1, 2, 4, 6, 8);
            it.line(it.ramp.mid, 1, 14, 4, 10, 8);
            it.box(it.ramp.light, 7, 6, 3, 6);
            it.box(it.ramp.hot, 8, 4, 1, 4);
        });
        save(to, "kiten", BOLT, it -> {
            it.shape(it.ramp.dark, 1, 7, 4, 6, 9, 6, 10, 3, 12, 5, 15, 7, 14, 9, 11, 10, 11, 14, 9, 14, 8, 10, 5, 10, 4, 14, 2, 14, 2, 10);
            it.line(it.ramp.light, 1, 3, 8, 10, 8, 13, 7);
            it.box(it.ramp.hot, 12, 6, 1, 1);
            it.line(it.ramp.mid, 1, 1, 6, 0, 3);
        });
        save(to, "jamboule", BOLT, it -> {
            it.line(it.ramp.dark, 4, 1, 14, 5, 14, 5, 10, 9, 10, 9, 6);
            it.line(it.ramp.mid, 2, 1, 14, 5, 14, 5, 10, 9, 10, 9, 6);
            it.shape(it.ramp.light, 6, 3, 11, 2, 15, 4, 15, 6, 11, 5, 15, 8, 14, 9, 8, 8);
            it.line(it.ramp.light, 1, 8, 3, 5, 0);
            it.line(it.ramp.light, 1, 11, 2, 9, 0);
            it.box(INK, 11, 4, 1, 1);
        });
        save(to, "amaru", BOLT, it -> {
            it.ring(it.ramp.light, 3, 0, 9, 8);
            it.box(it.ramp.mid, 6, 2, 4, 4);
            it.shape(it.ramp.dark, 1, 8, 5, 6, 11, 6, 15, 8, 14, 13, 11, 11, 11, 15, 5, 15, 5, 11, 2, 13);
            it.shape(it.ramp.mid, 5, 8, 11, 8, 10, 15, 6, 15);
            it.box(it.ramp.hot, 7, 3, 1, 1);
            it.box(it.ramp.hot, 9, 3, 1, 1);
        });
    }

    private static void writeIce(Path to) {
        save(to, "ice_age", ICE, it -> {
            it.box(it.ramp.dark, 0, 12, 16, 3);
            it.box(it.ramp.light, 0, 11, 16, 1);
            for (int[] spike : new int[][]{{1, 4, 7}, {4, 1, 4}, {8, 3, 2}, {12, 1, 6}}) {
                it.shape(it.ramp.mid, spike[0], 12, spike[0] + 2, spike[2], spike[0] + 4, 12);
                it.line(it.ramp.hot, 1, spike[0] + 1, 11, spike[0] + 2, spike[2] + 1);
            }
        });
        save(to, "ice_time", ICE, it -> {
            it.box(it.ramp.dark, 3, 1, 10, 14);
            it.box(it.ramp.mid, 4, 2, 8, 12);
            it.box(it.ramp.dark, 6, 3, 4, 4);
            it.box(it.ramp.dark, 5, 8, 6, 5);
            it.line(it.ramp.hot, 1, 4, 5, 7, 2);
            it.line(it.ramp.hot, 1, 4, 9, 11, 2);
        });
        save(to, "ice_time_capsule", ICE, it -> {
            it.shape(it.ramp.dark, 0, 14, 3, 8, 5, 14);
            it.shape(it.ramp.mid, 3, 14, 8, 5, 10, 14);
            it.shape(it.ramp.light, 7, 14, 15, 1, 14, 14);
            it.line(it.ramp.hot, 1, 11, 12, 14, 4);
            it.box(it.ramp.dark, 0, 14, 15, 1);
        });
        save(to, "ice_saber", ICE, it -> {
            it.shape(it.ramp.mid, 4, 10, 13, 1, 14, 3, 6, 12);
            it.line(it.ramp.hot, 1, 5, 11, 13, 2);
            it.line(new Color(0x5CA05A), 2, 2, 14, 5, 11);
            it.line(it.ramp.dark, 1, 3, 9, 7, 13);
        });
        save(to, "ice_ball", ICE, it -> {
            it.ball(1, 1, 13);
            it.box(it.ramp.dark, 6, 5, 4, 3);
            it.box(it.ramp.dark, 5, 8, 6, 4);
            it.line(it.ramp.hot, 1, 3, 7, 7, 3);
        });
        save(to, "partisan", ICE, it -> {
            for (int y = 0; y < 3; y++) {
                it.line(it.ramp.dark, 1, 1 + y, 3 + y * 5, 9 + y, 3 + y * 5);
                it.shape(it.ramp.light, 8 + y, 1 + y * 5, 13 + y, 3 + y * 5, 8 + y, 6 + y * 5);
                it.box(it.ramp.hot, 9 + y, 3 + y * 5, 3, 1);
            }
        });
        save(to, "pheasant_beak", ICE, it -> {
            it.shape(it.ramp.dark, 7, 7, 2, 1, 1, 6, 5, 10, 0, 15, 6, 13, 10, 10, 14, 6, 15, 4, 12, 3, 10, 5);
            it.shape(it.ramp.mid, 7, 8, 3, 3, 3, 6, 6, 10, 10, 9, 12, 5);
            it.line(it.ramp.light, 1, 2, 13, 7, 10, 11, 5);
            it.box(it.ramp.hot, 12, 4, 1, 1);
            it.line(it.ramp.light, 1, 11, 2, 9, 0);
        });
    }

    private static void writeRubber(Path to) {
        save(to, "pistol", RUBBER, it -> {
            it.box(SKIN, 0, 7, 9, 3);
            it.box(SKIN_SHADE, 0, 9, 9, 1);
            it.fist(8, 5, SKIN, SKIN_SHADE);
            it.line(it.ramp.mid, 1, 1, 4, 6, 4);
            it.line(it.ramp.mid, 1, 0, 13, 5, 13);
        });
        save(to, "gatling", RUBBER, it -> {
            for (int[] fist : new int[][]{{8, 0}, {4, 5}, {9, 9}}) {
                it.box(it.ramp.mid, 0, fist[1] + 3, fist[0], 1);
                it.fist(fist[0], fist[1], SKIN, SKIN_SHADE);
            }
        });
        save(to, "bazooka", RUBBER, it -> {
            it.box(SKIN, 0, 3, 9, 3);
            it.box(SKIN, 0, 10, 9, 3);
            it.box(SKIN, 9, 1, 3, 7);
            it.box(SKIN, 9, 8, 3, 7);
            it.box(SKIN_SHADE, 9, 7, 3, 1);
            it.line(it.ramp.mid, 1, 14, 2, 14, 13);
        });
        save(to, "muchi", RUBBER, it -> {
            it.line(it.ramp.mid, 1, 2, 3, 7, 1, 12, 3, 14, 8);
            it.line(SKIN, 3, 2, 13, 8, 10, 12, 11);
            it.box(it.ramp.dark, 10, 9, 5, 4);
        });
        save(to, "rocket", RUBBER, it -> {
            it.line(SKIN, 2, 4, 12, 12, 4);
            it.box(new Color(0x8C8C8C), 11, 0, 5, 5);
            it.ball(1, 9, 5);
            it.line(it.ramp.mid, 1, 0, 6, 4, 3);
            it.line(it.ramp.mid, 1, 8, 15, 12, 11);
        });
        save(to, "fusen", RUBBER, it -> {
            it.ball(1, 2, 12);
            it.box(SKIN, 6, 0, 4, 3);
            it.line(it.ramp.hot, 1, 4, 8, 6, 5);
        });
        save(to, "gigant_pistol", RUBBER, it -> {
            it.box(SKIN, 0, 7, 3, 3);
            it.box(SKIN, 3, 1, 12, 14);
            it.box(SKIN_SHADE, 8, 4, 7, 1);
            it.box(SKIN_SHADE, 8, 8, 7, 1);
            it.box(SKIN_SHADE, 8, 11, 7, 1);
            it.box(SKIN_SHADE, 3, 14, 12, 1);
        });
        save(to, "gear_second", RUBBER, it -> {
            it.fist(4, 8, it.ramp.light, it.ramp.mid);
            it.line(it.ramp.hot, 1, 4, 6, 3, 4, 5, 2, 4, 0);
            it.line(it.ramp.hot, 1, 8, 6, 7, 4, 9, 2, 8, 0);
            it.line(it.ramp.hot, 1, 12, 6, 11, 4, 13, 2, 12, 0);
        });
        save(to, "gear_fourth", RUBBER, it -> {
            it.box(SKIN, 5, 3, 6, 9);
            it.box(BLACK, 1, 4, 4, 8);
            it.box(BLACK, 11, 4, 4, 8);
            it.box(it.ramp.mid, 1, 4, 4, 1);
            it.box(it.ramp.mid, 11, 4, 4, 1);
            it.box(SKIN_SHADE, 5, 7, 6, 1);
            it.line(it.ramp.hot, 1, 2, 3, 5, 0, 8, 2, 11, 0, 13, 3);
            it.box(BLACK, 5, 12, 6, 3);
        });
        save(to, "kong_gun", RUBBER, it -> {
            it.box(BLACK, 0, 5, 6, 6);
            it.box(BLACK, 6, 2, 9, 12);
            it.box(it.ramp.mid, 2, 5, 1, 6);
            it.box(it.ramp.mid, 4, 5, 1, 6);
            for (int y = 4; y < 13; y += 3) it.box(new Color(0x4A4058), 9, y, 6, 1);
        });
    }

    private static void writeLeopard(Path to) {
        save(to, "leopard_hybrid", FUR, it -> {
            it.box(SKIN, 3, 3, 5, 11);
            it.box(BLACK, 3, 1, 5, 3);
            it.box(INK, 5, 7, 2, 1);
            it.muzzle(8, 1);
        });
        save(to, "leopard_beast", FUR, it -> {
            it.box(it.ramp.mid, 2, 6, 10, 4);
            it.box(it.ramp.mid, 11, 3, 5, 4);
            it.box(it.ramp.mid, 11, 2, 2, 1);
            it.box(it.ramp.light, 14, 5, 2, 2);
            it.box(INK, 13, 4, 1, 1);
            for (int x : new int[]{2, 5, 9, 11}) it.box(it.ramp.mid, x, 10, 2, 4);
            it.line(it.ramp.mid, 1, 2, 7, 0, 4, 1, 1);
            for (int[] spot : new int[][]{{3, 7}, {5, 8}, {7, 6}, {9, 8}}) it.box(it.ramp.dark, spot[0], spot[1], 1, 1);
        });
        save(to, "leopard_claws", FUR, it -> {
            for (int x = 0; x < 3; x++) {
                it.line(RED, 3, 4 + x * 4, 1, 1 + x * 4, 14);
                it.line(it.ramp.hot, 1, 4 + x * 4, 1, 1 + x * 4, 14);
            }
        });
        save(to, "leopard_pounce", FUR, it -> {
            it.shape(it.ramp.mid, 2, 9, 9, 3, 14, 4, 14, 7, 10, 8, 5, 12);
            it.line(it.ramp.mid, 2, 11, 7, 15, 11);
            it.line(it.ramp.mid, 2, 4, 10, 0, 14);
            it.box(it.ramp.dark, 6, 7, 1, 1);
            it.box(it.ramp.dark, 9, 5, 1, 1);
            it.line(it.ramp.light, 1, 4, 15, 10, 15);
        });
        save(to, "leopard_bite", FUR, it -> {
            it.box(RED, 1, 4, 14, 8);
            for (int x = 1; x < 14; x += 4) {
                it.shape(it.ramp.hot, x, 1, x + 4, 1, x + 2, 8);
                it.shape(it.ramp.hot, x, 15, x + 4, 15, x + 2, 8);
            }
        });
        save(to, "tail_grip", FUR, it -> {
            it.box(PLAIN.mid, 6, 2, 5, 13);
            for (int y = 4; y < 14; y += 4) {
                it.line(it.ramp.mid, 2, 3, y, 13, y + 2);
                it.box(it.ramp.dark, 7, y, 2, 1);
            }
            it.line(it.ramp.mid, 2, 0, 15, 3, 12);
        });
        save(to, "kamie_bushin", FUR, it -> {
            it.box(it.ramp.mid, 6, 1, 4, 4);
            it.box(it.ramp.mid, 6, 5, 4, 5);
            it.box(BLACK, 6, 10, 1, 5);
            it.box(BLACK, 9, 10, 1, 5);
            it.box(it.ramp.dark, 7, 6, 1, 1);
            it.box(it.ramp.dark, 8, 8, 1, 1);
            it.line(it.ramp.hot, 1, 0, 5, 4, 8, 0, 11);
            it.line(it.ramp.hot, 1, 15, 5, 11, 8, 15, 11);
        });
        save(to, "leopard_maul", FUR, it -> {
            it.box(it.ramp.mid, 4, 1, 8, 6);
            it.box(it.ramp.mid, 3, 0, 2, 2);
            it.box(it.ramp.mid, 11, 0, 2, 2);
            it.box(INK, 5, 3, 1, 1);
            it.box(INK, 10, 3, 1, 1);
            it.box(it.ramp.light, 6, 4, 4, 2);
            for (int x = 0; x < 3; x++) it.line(RED, 2, 4 + x * 5, 8, 1 + x * 5, 15);
        });
        save(to, "leopard_dash", FUR, it -> {
            it.shape(it.ramp.mid, 3, 11, 8, 6, 12, 5, 11, 9, 6, 13);
            it.box(it.ramp.mid, 11, 3, 4, 4);
            it.box(INK, 13, 4, 1, 1);
            for (int y : new int[]{5, 8, 11}) it.line(it.ramp.light, 1, 0, y, 4, y);
            for (int x = 0; x < 3; x++) it.line(RED, 1, 12 + x * 2, 8, 10 + x * 2, 14);
        });
        save(to, "leopard_wheel", FUR, it -> {
            it.ring(it.ramp.light, 1, 1, 13, 13);
            it.shape(it.ramp.mid, 5, 5, 9, 4, 12, 7, 10, 11, 6, 11, 4, 8);
            it.box(it.ramp.dark, 7, 6, 1, 1);
            it.box(it.ramp.dark, 9, 8, 1, 1);
            it.box(it.ramp.dark, 6, 9, 1, 1);
            it.line(it.ramp.mid, 2, 11, 8, 14, 11);
        });
    }

    private static void writeSurgery(Path to) {
        Color violet = new Color(0x9A74FF);
        save(to, "room", SCALPEL, it -> {
            it.ring(it.ramp.mid, 1, 1, 13, 13);
            it.ring(it.ramp.light, 2, 2, 11, 11);
            it.line(it.ramp.dark, 1, 2, 11, 14, 11);
            it.box(SKIN, 7, 6, 2, 2);
            it.box(BLACK, 6, 8, 4, 3);
        });
        save(to, "shambles", SCALPEL, it -> {
            it.ring(it.ramp.light, 1, 1, 5, 5);
            it.ring(it.ramp.light, 9, 9, 5, 5);
            it.line(it.ramp.mid, 1, 8, 3, 13, 3, 13, 7);
            it.line(it.ramp.mid, 1, 7, 12, 2, 12, 2, 8);
            it.box(it.ramp.hot, 12, 6, 3, 1);
            it.box(it.ramp.hot, 1, 8, 3, 1);
        });
        save(to, "amputate", SCALPEL, it -> {
            it.box(SKIN, 5, 0, 5, 6);
            it.box(SKIN, 7, 10, 5, 6);
            it.box(it.ramp.mid, 5, 5, 5, 1);
            it.box(it.ramp.mid, 7, 10, 5, 1);
            it.line(it.ramp.hot, 1, 0, 9, 16, 6);
        });
        save(to, "takt", SCALPEL, it -> {
            it.box(SKIN, 6, 8, 2, 7);
            it.box(SKIN, 5, 12, 6, 4);
            it.shape(new Color(0x8C8C8C), 3, 4, 7, 1, 12, 2, 13, 5, 8, 7);
            it.line(it.ramp.mid, 1, 1, 9, 1, 5);
            it.line(it.ramp.mid, 1, 14, 11, 14, 7);
        });
        save(to, "mes", SCALPEL, it -> {
            it.shape(it.ramp.dark, 8, 0, 15, 4, 15, 12, 8, 16, 1, 12, 1, 4);
            it.shape(it.ramp.mid, 8, 2, 13, 5, 13, 11, 8, 14, 3, 11, 3, 5);
            it.box(RED, 5, 6, 3, 3);
            it.box(RED, 9, 6, 3, 3);
            it.box(RED, 6, 7, 5, 3);
            it.box(RED, 7, 10, 3, 1);
            it.box(it.ramp.hot, 6, 6, 1, 1);
        });
        save(to, "injection_shot", SCALPEL, it -> {
            it.line(it.ramp.hot, 1, 1, 14, 15, 0);
            it.line(it.ramp.light, 1, 2, 14, 15, 1);
            it.line(BLACK, 3, 1, 15, 5, 11);
            it.line(it.ramp.mid, 1, 3, 8, 8, 13);
        });
        save(to, "counter_shock", SCALPEL, it -> {
            it.box(SKIN, 0, 2, 4, 4);
            it.box(SKIN, 0, 10, 4, 4);
            it.line(it.ramp.hot, 1, 4, 4, 8, 6, 7, 8, 12, 8, 15, 5);
            it.line(it.ramp.light, 1, 4, 12, 8, 10, 7, 8, 11, 11, 15, 11);
        });
        save(to, "radio_knife", SCALPEL, it -> {
            it.line(it.ramp.hot, 2, 2, 14, 13, 2);
            it.line(BLACK, 3, 1, 15, 4, 12);
            it.line(it.ramp.mid, 1, 4, 5, 7, 6, 6, 8, 10, 10, 9, 12, 13, 13);
        });
        save(to, "gamma_knife", SCALPEL, it -> {
            it.shape(violet, 7, 10, 13, 1, 15, 2, 10, 12);
            it.line(it.ramp.hot, 1, 9, 10, 13, 3);
            it.box(BLACK, 3, 11, 6, 3);
            it.box(SKIN, 2, 12, 4, 4);
        });
    }

    /** Mezzo muso di leopardo, 6 per 13. */
    private void muzzle(int x, int y) {
        box(ramp.mid, x, y + 2, 5, 11);
        box(ramp.mid, x + 3, y, 3, 3);
        box(new Color(0xF4D53C), x + 1, y + 6, 2, 1);
        box(ramp.light, x, y + 8, 3, 4);
        box(INK, x, y + 8, 2, 1);
        box(ramp.dark, x + 3, y + 4, 1, 1);
        box(ramp.dark, x + 4, y + 9, 1, 1);
    }

    private static void writeHaki(Path to) {
        save(to, "kenbunshoku", HAKI, it -> it.eye());
        save(to, "busoshoku_koka", HAKI, it -> {
            it.box(BLACK, 1, 7, 6, 5);
            it.fist(6, 4, BLACK, new Color(0x120C1A));
            it.line(it.ramp.mid, 1, 7, 4, 13, 4);
            it.line(it.ramp.dark, 1, 1, 7, 5, 7);
        });
        save(to, "ryuo", HAKI, it -> {
            it.box(BLACK, 1, 5, 4, 7);
            it.box(BLACK, 3, 3, 2, 3);
            it.box(it.ramp.dark, 1, 5, 1, 7);
            for (int i = 0; i < 3; i++) {
                it.line(i == 1 ? it.ramp.light : it.ramp.mid, 1, 7 + i * 3, 5 - i, 8 + i * 3, 8, 7 + i * 3, 11 + i);
            }
        });
        save(to, "naibu_hakai", HAKI, it -> {
            it.box(BLACK, 5, 1, 6, 4);
            it.box(BLACK, 3, 5, 10, 9);
            it.line(RED, 1, 8, 6, 6, 9, 9, 10, 7, 13);
            it.line(RED, 1, 9, 10, 12, 8);
            it.line(RED, 1, 6, 9, 4, 11);
            it.box(new Color(0xFFD0C8), 8, 9, 1, 1);
        });
        save(to, "haoshoku", HAKI, it -> {
            it.ring(it.ramp.dark, 1, 1, 13, 13);
            it.ring(it.ramp.mid, 3, 3, 9, 9);
            it.box(it.ramp.hot, 7, 7, 2, 3);
            it.box(it.ramp.hot, 7, 5, 2, 1);
            for (int[] bolt : new int[][]{{1, 1, 3, 4, 2, 5}, {14, 1, 12, 4, 13, 5}, {1, 14, 4, 12, 4, 11}, {14, 14, 11, 12, 11, 11}}) it.line(RED, 1, bolt);
        });
        save(to, "haoshoku_coat", HAKI, it -> {
            it.fist(4, 5, BLACK, new Color(0x120C1A));
            it.line(it.ramp.mid, 1, 5, 5, 11, 5);
            it.line(RED, 1, 1, 2, 4, 3, 3, 6, 1, 7);
            it.line(RED, 1, 13, 1, 11, 3, 14, 5, 13, 8);
            it.line(RED, 1, 2, 14, 5, 13, 8, 14, 12, 13);
        });
    }

    private static void writeSigns(Path to) {
        save(to, "character", PLAIN, it -> {
            it.box(it.ramp.light, 5, 2, 6, 6);
            it.box(it.ramp.light, 3, 9, 10, 5);
        });
        save(to, "powers", PLAIN, it -> {
            it.shape(it.ramp.light, 8, 1, 12, 6, 12, 11, 9, 14, 6, 14, 3, 11, 4, 6, 6, 7);
            it.box(it.ramp.dark, 7, 9, 2, 4);
        });
        save(to, "faction", PLAIN, it -> {
            it.box(it.ramp.mid, 2, 1, 2, 14);
            it.shape(it.ramp.light, 4, 2, 14, 2, 11, 6, 14, 10, 4, 10);
        });
        save(to, "guide", PLAIN, it -> {
            it.box(it.ramp.light, 1, 3, 6, 10);
            it.box(it.ramp.light, 9, 3, 6, 10);
            it.box(it.ramp.dark, 7, 4, 2, 10);
            for (int y = 5; y < 11; y += 2) {
                it.box(it.ramp.dark, 3, y, 3, 1);
                it.box(it.ramp.dark, 10, y, 3, 1);
            }
        });
        save(to, "observation", PLAIN, it -> it.eye());
        save(to, "armament", PLAIN, it -> {
            it.box(it.ramp.mid, 1, 6, 6, 5);
            it.fist(7, 4, it.ramp.light, it.ramp.dark);
        });
        save(to, "conqueror", PLAIN, it -> {
            it.shape(it.ramp.light, 1, 4, 5, 8, 8, 2, 11, 8, 15, 4, 13, 13, 3, 13);
            it.box(it.ramp.dark, 3, 11, 10, 1);
        });
        save(to, "strength", PLAIN, it -> {
            it.fist(5, 2, it.ramp.light, it.ramp.dark);
            it.box(it.ramp.mid, 6, 10, 5, 4);
        });
        save(to, "resistance", PLAIN, it -> {
            it.shape(it.ramp.light, 2, 2, 14, 2, 14, 8, 8, 15, 2, 8);
            it.shape(it.ramp.dark, 8, 4, 12, 4, 12, 8, 8, 12);
        });
        save(to, "agility", PLAIN, it -> {
            it.shape(it.ramp.light, 6, 2, 10, 2, 10, 9, 14, 11, 14, 14, 6, 14);
            it.line(it.ramp.mid, 1, 1, 5, 4, 5);
            it.line(it.ramp.mid, 1, 0, 8, 4, 8);
            it.line(it.ramp.mid, 1, 2, 11, 4, 11);
        });
        save(to, "spirit", PLAIN, it -> {
            it.shape(it.ramp.light, 8, 1, 13, 9, 11, 14, 5, 14, 3, 9);
            it.box(it.ramp.dark, 6, 9, 1, 3);
        });
        save(to, "fruit_power", PLAIN, it -> {
            it.graphics.setColor(it.ramp.light);
            it.graphics.fillOval(3, 5, 10, 9);
            it.line(it.ramp.mid, 1, 8, 5, 8, 2, 11, 1);
            it.line(it.ramp.dark, 1, 5, 8, 7, 9, 7, 11);
            it.line(it.ramp.dark, 1, 10, 8, 10, 10);
        });
    }

    // ---- pezzi

    void box(Color color, int x, int y, int width, int height) {
        graphics.setColor(color);
        graphics.fillRect(x, y, width, height);
    }

    void shape(Color color, int... points) {
        var polygon = new Polygon();
        for (int i = 0; i < points.length; i += 2) polygon.addPoint(points[i], points[i + 1]);
        graphics.setColor(color);
        graphics.fillPolygon(polygon);
    }

    void line(Color color, int thickness, int... points) {
        graphics.setColor(color);
        graphics.setStroke(new BasicStroke(thickness, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
        for (int i = 2; i < points.length; i += 2) graphics.drawLine(points[i - 2], points[i - 1], points[i], points[i + 1]);
    }

    void ring(Color color, int x, int y, int width, int height) {
        graphics.setColor(color);
        graphics.setStroke(new BasicStroke(1));
        graphics.drawOval(x, y, width, height);
    }

    void ball(int x, int y, int size) {
        Color[] layers = {ramp.dark, ramp.mid, ramp.light, ramp.hot};
        for (int i = 0; i < layers.length; i++) {
            int inset = Math.round(i * size / 8f);
            if (size - 2 * inset <= 0) return;
            graphics.setColor(layers[i]);
            graphics.fillOval(x + inset, y + inset, size - 2 * inset, size - 2 * inset);
        }
    }

    private void flame(int x, int base, int height) {
        shape(ramp.dark, x - 1, base, x + 1, base - height, x + 4, base);
        box(ramp.mid, x, base - height / 2, 2, height / 2);
        box(ramp.light, x, base - 2, 2, 2);
    }

    private void bolt(int x, int y) {
        shape(ramp.dark, x + 5, y - 1, x + 9, y - 1, x + 6, y + 5, x + 10, y + 5, x + 1, y + 14, x + 4, y + 7, x, y + 7);
        shape(ramp.light, x + 5, y, x + 8, y, x + 5, y + 6, x + 8, y + 6, x + 3, y + 11, x + 5, y + 6, x + 2, y + 6);
    }

    /** Un pugno visto di lato, 7 per 7. */
    void fist(int x, int y, Color light, Color shade) {
        box(light, x, y, 7, 7);
        box(shade, x + 2, y + 2, 5, 1);
        box(shade, x + 2, y + 4, 5, 1);
        box(shade, x, y + 6, 7, 1);
        box(shade, x + 1, y + 2, 1, 3);
    }

    private void eye() {
        shape(ramp.dark, 0, 8, 4, 4, 8, 3, 12, 4, 16, 8, 12, 12, 8, 13, 4, 12);
        shape(ramp.light, 2, 8, 5, 5, 8, 4, 11, 5, 14, 8, 11, 11, 8, 12, 5, 11);
        graphics.setColor(ramp.dark);
        graphics.fillOval(5, 5, 6, 6);
        box(INK, 7, 7, 2, 2);
    }

    /** Un contorno scuro stacca l'icona da qualunque fondo. */
    private void outline() {
        graphics.dispose();
        var filled = new boolean[SIZE][SIZE];
        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) filled[x][y] = image.getRGB(x, y) >>> 24 != 0;
        }
        for (int x = 0; x < SIZE; x++) {
            for (int y = 0; y < SIZE; y++) {
                if (filled[x][y]) continue;
                boolean touches = x > 0 && filled[x - 1][y] || x < SIZE - 1 && filled[x + 1][y]
                        || y > 0 && filled[x][y - 1] || y < SIZE - 1 && filled[x][y + 1];
                if (touches) image.setRGB(x, y, INK.getRGB());
            }
        }
    }
}
