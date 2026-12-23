package crazypiece.dev;

import java.awt.Color;
import java.nio.file.Path;

/** Le icone delle mosse dell'ondata 2, disegnate con gli strumenti di {@link GuiIcons}. */
final class ParamishaIcons {
    private static final GuiIcons.Ramp PEARL = ramp(0xB88A9A, 0xFFD9EC, 0xFFF1E0, 0xFFFFFF);
    private static final GuiIcons.Ramp GEM = ramp(0x2C7A78, 0x7FE8D0, 0xC8FFF2, 0xFFFFFF);
    private static final GuiIcons.Ramp BOMB = ramp(0x3B3530, 0xFF7A1A, 0xF2E25C, 0xFFFCE8);
    private static final GuiIcons.Ramp STEEL = ramp(0x3D4652, 0xAEB8C4, 0xDDE3EA, 0xFFFFFF);
    private static final GuiIcons.Ramp THORN = ramp(0x33502A, 0x8BCF6B, 0xF3F0DC, 0xFFFFFF);
    private static final GuiIcons.Ramp SPRING = ramp(0x5A3218, 0xD98E5F, 0xF6D6B8, 0xFFFFFF);
    private static final GuiIcons.Ramp LEMON = ramp(0x8A3B57, 0xFFB3C7, 0xFFFFFF, 0xFFFFFF);
    private static final GuiIcons.Ramp CLOWN = ramp(0x2B2D6E, 0xB98CFF, 0xE5383B, 0xFFFFFF);
    private static final Color SKIN = new Color(0xF2B98A);
    private static final Color SHADE = new Color(0xC57F52);
    private static final Color DARK = new Color(0x2A2036);

    private ParamishaIcons() {}

    private static GuiIcons.Ramp ramp(int dark, int mid, int light, int hot) {
        return new GuiIcons.Ramp(new Color(dark), new Color(mid), new Color(light), new Color(hot));
    }

    static void write(Path to) {
        smooth(to);
        diamond(to);
        bombs(to);
        blades(to);
        spikes(to);
        springs(to);
        weights(to);
        pieces(to);
    }

    /** Uno scoppio a punte. */
    private static void star(GuiIcons it, int x, int y, int r) {
        Color[] colors = {it.ramp.mid(), it.ramp.light(), it.ramp.hot()};
        for (int i = 0; i < 3; i++) {
            int out = r - i * 2, in = Math.max(out / 2, 1);
            if (out < 1) return;
            it.shape(colors[i], x - out, y, x - in, y - in, x, y - out, x + in, y - in, x + out, y, x + in, y + in, x, y + out, x - in, y + in);
        }
    }

    private static void smooth(Path to) {
        GuiIcons.save(to, "sube_spur", PEARL, it -> {
            it.line(it.ramp.dark(), 3, 1, 6, 14, 14);
            it.line(it.ramp.light(), 1, 1, 5, 14, 13);
            it.box(SKIN, 7, 1, 3, 3);
            it.line(it.ramp.mid(), 3, 7, 5, 9, 9);
            it.line(SKIN, 1, 4, 4, 11, 6);
        });
    }

    private static void diamond(Path to) {
        GuiIcons.save(to, "diamond_body", GEM, it -> {
            it.shape(it.ramp.mid(), 2, 6, 5, 2, 11, 2, 14, 6, 8, 14);
            it.shape(it.ramp.light(), 5, 6, 8, 2, 11, 6);
            it.shape(it.ramp.dark(), 11, 6, 14, 6, 8, 14);
            it.shape(it.ramp.hot(), 4, 5, 6, 3, 7, 3, 5, 6);
        });
        GuiIcons.save(to, "diamond_shield", GEM, it -> {
            it.shape(it.ramp.dark(), 2, 2, 14, 2, 14, 8, 8, 15, 2, 8);
            it.shape(it.ramp.mid(), 3, 3, 13, 3, 13, 8, 8, 13, 3, 8);
            it.shape(it.ramp.light(), 3, 3, 8, 3, 8, 13, 3, 8);
            it.line(it.ramp.hot(), 1, 5, 5, 7, 9);
        });
        GuiIcons.save(to, "brilliant_punk", GEM, it -> {
            it.shape(it.ramp.dark(), 4, 4, 11, 2, 15, 7, 11, 13, 4, 11);
            it.shape(it.ramp.mid(), 5, 5, 11, 3, 13, 7, 6, 8);
            it.shape(it.ramp.hot(), 10, 4, 13, 7, 9, 7);
            for (int y : new int[]{5, 8, 11}) it.line(it.ramp.light(), 1, 0, y, 3, y);
        });
        GuiIcons.save(to, "diamond_quake", GEM, it -> {
            it.shape(it.ramp.mid(), 5, 0, 11, 0, 11, 6, 8, 9, 5, 6);
            it.shape(it.ramp.hot(), 6, 1, 8, 1, 7, 5);
            it.line(it.ramp.dark(), 2, 0, 11, 5, 10, 8, 12, 11, 10, 15, 11);
            it.line(it.ramp.light(), 1, 1, 14, 5, 13, 8, 15, 11, 13, 15, 14);
        });
        GuiIcons.save(to, "diamond_kick", GEM, it -> {
            it.shape(DARK, 1, 1, 5, 1, 6, 7, 2, 8);
            it.shape(it.ramp.mid(), 3, 6, 11, 7, 11, 11, 2, 10);
            it.shape(it.ramp.light(), 10, 5, 13, 5, 13, 13, 10, 12);
            it.box(it.ramp.hot(), 5, 7, 4, 1);
            it.line(it.ramp.hot(), 1, 15, 4, 15, 13);
        });
        GuiIcons.save(to, "diamond_throw", GEM, it -> {
            it.box(SKIN, 7, 1, 7, 3);
            it.box(DARK, 6, 1, 3, 3);
            it.line(it.ramp.mid(), 2, 3, 13, 5, 6);
            it.line(it.ramp.mid(), 2, 6, 13, 8, 6);
            it.shape(it.ramp.light(), 2, 11, 8, 11, 8, 15, 2, 15);
            it.line(it.ramp.hot(), 1, 11, 6, 15, 8, 14, 12);
        });
        GuiIcons.save(to, "diamond_fall", GEM, it -> {
            it.box(it.ramp.mid(), 4, 1, 4, 8);
            it.box(SKIN, 8, 2, 4, 7);
            it.box(it.ramp.hot(), 5, 2, 1, 3);
            it.line(it.ramp.light(), 1, 2, 0, 2, 7);
            it.line(it.ramp.light(), 1, 13, 0, 13, 7);
            it.shape(it.ramp.dark(), 4, 10, 12, 10, 8, 14);
            it.line(it.ramp.hot(), 1, 1, 15, 14, 15);
        });
    }

    private static void bombs(Path to) {
        GuiIcons.save(to, "nose_fancy_cannon", BOMB, it -> {
            it.box(SKIN, 0, 8, 5, 4);
            it.box(SKIN, 4, 8, 3, 2);
            it.box(SHADE, 0, 11, 5, 1);
            star(it, 11, 6, 5);
        });
        GuiIcons.save(to, "nose_fancy_double", BOMB, it -> {
            star(it, 5, 10, 5);
            star(it, 11, 5, 5);
        });
        GuiIcons.save(to, "kicky_bomb", BOMB, it -> {
            it.line(it.ramp.dark(), 3, 1, 14, 8, 7);
            it.shape(DARK, 7, 5, 10, 3, 12, 7, 9, 9);
            star(it, 12, 4, 4);
        });
        GuiIcons.save(to, "breeze_breath_bomb", BOMB, it -> {
            it.box(it.ramp.dark(), 4, 4, 11, 3);
            it.box(new Color(0x6A625A), 4, 4, 11, 1);
            it.box(it.ramp.dark(), 4, 6, 5, 3);
            it.shape(new Color(0x6E4A2C), 2, 8, 6, 8, 4, 14, 1, 14);
            it.line(it.ramp.hot(), 1, 10, 10, 14, 10);
            it.line(it.ramp.hot(), 1, 9, 12, 12, 12);
        });
        GuiIcons.save(to, "zenshin_kibaku", BOMB, it -> {
            star(it, 8, 8, 8);
            it.box(it.ramp.dark(), 7, 4, 3, 3);
            it.box(it.ramp.dark(), 6, 7, 5, 5);
        });
        GuiIcons.save(to, "swallow_blast", BOMB, it -> {
            it.box(SKIN, 1, 2, 11, 12);
            it.box(DARK, 5, 5, 8, 6);
            it.box(new Color(0x8A1C16), 5, 9, 7, 2);
            it.ball(11, 8, 6);
        });
        GuiIcons.save(to, "blast_fists", BOMB, it -> {
            star(it, 10, 6, 6);
            it.box(SKIN, 2, 8, 7, 6);
            for (int y = 9; y < 14; y += 2) it.box(SHADE, 7, y, 2, 1);
            it.box(it.ramp.dark(), 0, 9, 2, 5);
        });
    }

    private static void blades(Path to) {
        GuiIcons.save(to, "spider", STEEL, it -> {
            it.box(it.ramp.mid(), 6, 1, 4, 4);
            it.box(it.ramp.mid(), 1, 6, 14, 2);
            it.box(it.ramp.dark(), 5, 6, 6, 5);
            it.box(it.ramp.mid(), 5, 11, 2, 4);
            it.box(it.ramp.mid(), 9, 11, 2, 4);
            it.box(it.ramp.hot(), 6, 1, 1, 2);
            it.box(it.ramp.hot(), 1, 6, 5, 1);
        });
        GuiIcons.save(to, "sparkling_daisy", STEEL, it -> {
            for (int i = 0; i < 8; i++) {
                double turn = i * Math.PI / 4;
                it.line(i % 2 == 0 ? it.ramp.hot() : it.ramp.mid(), 2, 8, 8, (int) Math.round(8 + Math.cos(turn) * 6), (int) Math.round(8 + Math.sin(turn) * 6));
            }
            it.box(it.ramp.dark(), 7, 7, 3, 3);
        });
        GuiIcons.save(to, "spar_claw", STEEL, it -> {
            it.box(SKIN, 1, 9, 5, 5);
            for (int i = 0; i < 4; i++) {
                it.line(it.ramp.mid(), 2, 4 + i, 9 + i / 2, 8 + i * 2, 2 + i * 2, 14, 3 + i * 3);
                it.line(it.ramp.hot(), 1, 8 + i * 2, 2 + i * 2, 14, 3 + i * 3);
            }
        });
        GuiIcons.save(to, "spiral_hollow", STEEL, it -> {
            for (int i = 0; i < 8; i++) {
                double turn = i * Math.PI / 4, next = turn + 0.6;
                it.shape(it.ramp.mid(), (int) (8 + Math.cos(turn) * 4), (int) (8 + Math.sin(turn) * 4), (int) Math.round(8 + Math.cos(next) * 7.5),
                        (int) Math.round(8 + Math.sin(next) * 7.5), (int) (8 + Math.cos(turn + 0.9) * 4), (int) (8 + Math.sin(turn + 0.9) * 4));
            }
            it.ring(it.ramp.dark(), 2, 8, 8, 4);
            it.box(it.ramp.hot(), 7, 7, 2, 2);
        });
        GuiIcons.save(to, "spar_break", STEEL, it -> {
            for (int i = 0; i < 5; i++) {
                it.line(it.ramp.mid(), 2, 1 + i % 2 * 2, 2 + i * 3, 13 + i % 2, 2 + i * 3);
                it.line(it.ramp.hot(), 1, 4, 2 + i * 3, 11, 2 + i * 3);
            }
        });
        GuiIcons.save(to, "atomic_spar", STEEL, it -> {
            it.line(it.ramp.mid(), 3, 2, 2, 13, 13);
            it.line(it.ramp.mid(), 3, 13, 2, 2, 13);
            it.line(it.ramp.hot(), 1, 2, 2, 13, 13);
            it.line(it.ramp.hot(), 1, 13, 2, 2, 13);
        });
        GuiIcons.save(to, "atomic_spurt", STEEL, it -> {
            it.shape(DARK, 3, 2, 8, 2, 8, 6, 13, 8, 13, 10, 3, 10);
            it.shape(it.ramp.mid(), 1, 11, 15, 11, 13, 14, 3, 14);
            it.line(it.ramp.hot(), 1, 2, 13, 13, 13);
        });
    }

    /** Un aculeo da base a punta. */
    private static void spike(GuiIcons it, int x, int y, int toX, int toY) {
        double length = Math.hypot(toX - x, toY - y), sideX = -(toY - y) / length * 1.7, sideY = (toX - x) / length * 1.7;
        it.shape(it.ramp.mid(), (int) Math.round(x + sideX), (int) Math.round(y + sideY), toX, toY, (int) Math.round(x - sideX), (int) Math.round(y - sideY));
        it.line(it.ramp.light(), 1, (x + toX) / 2, (y + toY) / 2, toX, toY);
    }

    private static void spikes(Path to) {
        GuiIcons.save(to, "stinger_finger", THORN, it -> {
            it.box(SKIN, 1, 6, 4, 6);
            for (int i = 0; i < 4; i++) spike(it, 5, 7 + i, 15, 2 + i * 4);
        });
        GuiIcons.save(to, "double_stinger", THORN, it -> {
            spike(it, 2, 5, 15, 4);
            spike(it, 1, 11, 13, 11);
        });
        GuiIcons.save(to, "sewing_stinger", THORN, it -> {
            spike(it, 5, 2, 4, 13);
            spike(it, 10, 2, 11, 13);
            for (int x = 1; x < 15; x += 3) it.box(it.ramp.dark(), x, 14, 2, 1);
        });
        GuiIcons.save(to, "stinger_hedgehog", THORN, it -> {
            for (int i = 0; i < 10; i++) {
                double turn = i * Math.PI / 5;
                spike(it, 8, 8, (int) Math.round(8 + Math.cos(turn) * 7), (int) Math.round(8 + Math.sin(turn) * 7));
            }
            it.box(it.ramp.dark(), 6, 6, 5, 5);
        });
        GuiIcons.save(to, "stinger_step", THORN, it -> {
            it.shape(it.ramp.dark(), 3, 1, 7, 1, 7, 6, 13, 7, 13, 9, 3, 9);
            for (int x = 4; x < 14; x += 3) spike(it, x, 9, x, 15);
        });
        GuiIcons.save(to, "toge_doping", THORN, it -> {
            it.shape(SHADE, 2, 13, 3, 6, 8, 3, 13, 6, 12, 10, 7, 13);
            it.shape(SKIN, 3, 12, 4, 6, 8, 4, 12, 6, 11, 9, 6, 12);
            spike(it, 14, 0, 9, 6);
        });
        GuiIcons.save(to, "stinger_flail", THORN, it -> {
            it.line(SKIN, 3, 1, 14, 6, 9);
            for (int i = 0; i < 8; i++) {
                double turn = i * Math.PI / 4;
                spike(it, 10, 6, (int) Math.round(10 + Math.cos(turn) * 5.5), (int) Math.round(6 + Math.sin(turn) * 5.5));
            }
            it.box(it.ramp.dark(), 8, 4, 4, 4);
        });
        GuiIcons.save(to, "sea_urchin_stinger", THORN, it -> {
            for (int i = 0; i < 6; i++) {
                double turn = Math.PI + i * Math.PI / 5;
                spike(it, 8, 8, (int) Math.round(8 + Math.cos(turn) * 7), (int) Math.round(8 + Math.sin(turn) * 7));
            }
            it.box(SKIN, 5, 8, 6, 6);
            it.box(DARK, 6, 10, 1, 1);
            it.box(DARK, 9, 10, 1, 1);
        });
    }

    private static void coil(GuiIcons it, int x, int y, int toY, int half) {
        for (int at = y; at < toY; at += 3) {
            it.line(it.ramp.mid(), 2, x - half, at, x + half, at + 1);
            it.line(it.ramp.dark(), 1, x + half, at + 1, x - half, at + 3);
        }
    }

    private static void springs(Path to) {
        GuiIcons.save(to, "spring_snipe", SPRING, it -> {
            it.fist(10, 1, SKIN, SHADE);
            it.line(it.ramp.dark(), 2, 9, 7, 6, 9);
            coil(it, 4, 9, 14, 3);
            it.line(it.ramp.light(), 1, 1, 6, 6, 2);
        });
        GuiIcons.save(to, "spring_hopper", SPRING, it -> {
            it.line(it.ramp.dark(), 2, 1, 13, 5, 3, 9, 13, 13, 3);
            it.line(it.ramp.light(), 1, 1, 13, 5, 3, 9, 13, 13, 3);
            for (int[] spot : new int[][]{{5, 2}, {9, 13}, {13, 2}}) it.box(it.ramp.hot(), spot[0] - 1, spot[1] - 1, 3, 2);
        });
        GuiIcons.save(to, "spring_death_knock", SPRING, it -> {
            for (int x = 1; x < 9; x += 3) {
                it.line(it.ramp.mid(), 2, x, 4, x + 1, 12);
                it.line(it.ramp.dark(), 1, x + 1, 12, x + 3, 4);
            }
            it.fist(9, 5, SKIN, SHADE);
        });
    }

    private static void weights(Path to) {
        GuiIcons.save(to, "one_kilo", LEMON, it -> {
            it.shape(it.ramp.mid(), 1, 8, 3, 3, 8, 1, 13, 3, 15, 8);
            it.shape(it.ramp.light(), 5, 8, 6, 3, 8, 1, 10, 3, 11, 8);
            it.line(it.ramp.dark(), 1, 8, 8, 8, 14, 6, 14);
        });
        GuiIcons.save(to, "kilo_press", LEMON, it -> {
            it.shape(it.ramp.dark(), 4, 5, 12, 5, 14, 11, 2, 11);
            it.shape(it.ramp.mid(), 5, 6, 11, 6, 12, 10, 4, 10);
            it.ring(it.ramp.dark(), 1, 8, 4, 2);
            for (int x : new int[]{2, 14}) it.line(it.ramp.light(), 1, x, 1, x, 6);
            it.line(it.ramp.dark(), 1, 1, 14, 5, 13, 8, 15, 11, 13, 15, 14);
        });
        GuiIcons.save(to, "crescendo_stone", LEMON, it -> {
            for (int i = 0; i < 4; i++) {
                it.box(it.ramp.dark(), 1 + i * 4, 11 - i * 3, 3, 4 + i * 3);
                it.box(it.ramp.mid(), 1 + i * 4, 11 - i * 3, 3, 2);
            }
        });
        GuiIcons.save(to, "kilo_guillotine", LEMON, it -> {
            it.shape(it.ramp.dark(), 1, 2, 15, 2, 15, 6, 1, 11);
            it.shape(it.ramp.light(), 2, 3, 14, 3, 14, 5, 2, 9);
            it.line(it.ramp.mid(), 1, 1, 11, 15, 6);
            it.line(it.ramp.dark(), 1, 3, 14, 13, 14);
        });
    }

    private static void pieces(Path to) {
        GuiIcons.save(to, "bara_ho", CLOWN, it -> {
            it.box(it.ramp.dark(), 0, 6, 3, 5);
            it.box(it.ramp.mid(), 4, 8, 1, 1);
            it.fist(5, 5, SKIN, SHADE);
            for (int i = 0; i < 3; i++) it.line(STEEL.hot(), 1, 11, 6 + i * 2, 15, 4 + i * 3);
        });
        GuiIcons.save(to, "kirihanashi", CLOWN, it -> {
            it.box(it.ramp.dark(), 0, 9, 2, 4);
            it.box(it.ramp.dark(), 4, 7, 3, 4);
            it.fist(9, 3, SKIN, SHADE);
            it.line(it.ramp.light(), 1, 7, 13, 12, 11);
        });
        GuiIcons.save(to, "hau_bara_ho", CLOWN, it -> {
            it.box(DARK, 9, 1, 4, 9);
            it.box(DARK, 9, 10, 6, 3);
            it.box(SKIN, 3, 9, 6, 4);
            for (int y : new int[]{8, 10, 12}) it.line(SKIN, 1, 8, y, 12, y - 1);
            it.box(it.ramp.dark(), 1, 9, 2, 4);
            it.line(it.ramp.mid(), 1, 1, 15, 14, 15);
        });
        GuiIcons.save(to, "kinkyu_dasshutsu", CLOWN, it -> {
            it.box(SKIN, 5, 1, 6, 5);
            it.box(it.ramp.light(), 7, 3, 2, 2);
            it.line(it.ramp.mid(), 1, 4, 8, 6, 8);
            it.line(it.ramp.mid(), 1, 10, 8, 12, 8);
            it.box(it.ramp.dark(), 3, 10, 10, 5);
            it.box(SHADE, 7, 10, 2, 1);
        });
        GuiIcons.save(to, "bara_senbei", CLOWN, it -> {
            it.shape(STEEL.mid(), 0, 10, 5, 7, 11, 7, 16, 10, 11, 14, 5, 14);
            it.line(STEEL.hot(), 1, 1, 10, 5, 8, 11, 8, 14, 10);
            it.box(it.ramp.dark(), 5, 2, 2, 8);
            it.box(it.ramp.dark(), 9, 2, 2, 8);
        });
        GuiIcons.save(to, "bara_festival", CLOWN, it -> {
            it.box(SKIN, 6, 1, 4, 4);
            it.box(it.ramp.light(), 7, 3, 2, 1);
            for (int[] bit : new int[][]{{1, 3}, {12, 3}, {3, 7}, {8, 7}, {13, 8}, {1, 11}, {6, 11}, {11, 12}}) {
                it.box((bit[0] + bit[1]) % 3 == 0 ? SKIN : it.ramp.dark(), bit[0], bit[1], 2, 2);
            }
            it.box(it.ramp.mid(), 4, 14, 3, 1);
            it.box(it.ramp.mid(), 9, 14, 3, 1);
        });
        GuiIcons.save(to, "kirimomi_circus", CLOWN, it -> {
            it.line(it.ramp.mid(), 2, 2, 13, 12, 11, 3, 8, 11, 5, 5, 3);
            it.box(DARK, 7, 1, 3, 5);
            it.box(SKIN, 7, 6, 3, 3);
            it.box(it.ramp.light(), 13, 9, 2, 2);
            it.box(it.ramp.light(), 1, 5, 2, 2);
        });
        GuiIcons.save(to, "bara_car", CLOWN, it -> {
            it.box(it.ramp.dark(), 1, 7, 11, 4);
            it.box(SKIN, 9, 3, 5, 5);
            it.box(it.ramp.light(), 13, 5, 2, 2);
            for (int x : new int[]{4, 11}) {
                it.box(DARK, x - 2, 11, 4, 4);
                it.box(it.ramp.light(), x - 1, 12, 2, 2);
            }
        });
    }
}
