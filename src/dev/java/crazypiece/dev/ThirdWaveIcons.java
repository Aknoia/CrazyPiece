package crazypiece.dev;

import java.awt.Color;
import java.nio.file.Path;

/** Le icone delle mosse dell'ondata 3, disegnate con gli strumenti di {@link GuiIcons}. */
final class ThirdWaveIcons {
    private static final GuiIcons.Ramp GAS = ramp(0x4B2E6B, 0x9E66CC, 0xE6D1F7, 0xFFFFFF);
    private static final GuiIcons.Ramp BLUE_FIRE = ramp(0x1B2F9A, 0x4FA4FF, 0xFFB054, 0xFFF6D8);
    private static final GuiIcons.Ramp SMOKE = ramp(0x6E727E, 0xC4C7D0, 0xF0F0F4, 0xFFFFFF);
    private static final GuiIcons.Ramp SNOW = ramp(0x5E7FA6, 0xA9C9EA, 0xEAF4FF, 0xFFFFFF);
    private static final GuiIcons.Ramp WAX = ramp(0x8C7F55, 0xD9CFAF, 0xF5F0DC, 0xFFB347);
    private static final GuiIcons.Ramp VENOM = ramp(0x3E1457, 0x8E3FB5, 0xD98CF0, 0xFFFFFF);
    private static final GuiIcons.Ramp SAND = ramp(0x7A5526, 0xD9B36C, 0xF3E0B0, 0xFFFFFF);
    private static final GuiIcons.Ramp MUCUS = ramp(0x6E7434, 0xC9CF7A, 0xEEF0C4, 0xFFB347);
    private static final GuiIcons.Ramp MUD = ramp(0x1E1710, 0x5C4932, 0x9A7D55, 0xD9C09A);
    private static final Color RED = new Color(0xC4142B);
    private static final Color SKIN = new Color(0xF2B98A);
    private static final Color DARK = new Color(0x2A2036);

    private ThirdWaveIcons() {}

    private static GuiIcons.Ramp ramp(int dark, int mid, int light, int hot) {
        return new GuiIcons.Ramp(new Color(dark), new Color(mid), new Color(light), new Color(hot));
    }

    static void write(Path to) {
        gas(to);
        smoke(to);
        snow(to);
        wax(to);
        venom(to);
        sand(to);
        mucus(to);
        mud(to);
    }

    /** Una nuvoletta larga 9 e alta 6. */
    private static void cloud(GuiIcons it, Color color, int x, int y) {
        it.box(color, x, y + 2, 9, 3);
        it.box(color, x + 2, y, 4, 6);
        it.box(color, x + 5, y + 1, 3, 5);
    }

    private static void flame(GuiIcons it, int x, int y) {
        it.shape(it.ramp.dark(), x, y + 9, x + 1, y + 4, x + 4, y, x + 7, y + 4, x + 8, y + 9);
        it.shape(it.ramp.mid(), x + 1, y + 9, x + 2, y + 5, x + 4, y + 2, x + 6, y + 5, x + 7, y + 9);
        it.box(it.ramp.hot(), x + 3, y + 6, 2, 3);
    }

    private static void gas(Path to) {
        GuiIcons.save(to, "gas_robe", GAS, it -> {
            cloud(it, it.ramp.dark(), 1, 1);
            cloud(it, it.ramp.mid(), 6, 5);
            cloud(it, it.ramp.light(), 2, 9);
        });
        GuiIcons.save(to, "gastanet", BLUE_FIRE, it -> {
            it.shape(DARK, 1, 6, 5, 3, 7, 8, 4, 13, 1, 11);
            it.shape(DARK, 15, 6, 11, 3, 9, 8, 12, 13, 15, 11);
            it.box(it.ramp.hot(), 7, 6, 2, 4);
            it.line(it.ramp.mid(), 1, 8, 0, 8, 4);
            it.line(it.ramp.light(), 1, 5, 1, 6, 4);
            it.line(it.ramp.light(), 1, 11, 1, 10, 4);
        });
        GuiIcons.save(to, "karakuni", GAS, it -> {
            it.box(it.ramp.mid(), 3, 1, 10, 1);
            it.box(it.ramp.mid(), 3, 14, 10, 1);
            it.box(it.ramp.mid(), 1, 3, 1, 10);
            it.box(it.ramp.mid(), 14, 3, 1, 10);
            it.box(SKIN, 6, 4, 5, 5);
            it.box(DARK, 7, 6, 1, 1);
            it.box(DARK, 9, 6, 1, 1);
            it.box(it.ramp.dark(), 5, 9, 7, 3);
            it.line(new Color(0xE5383B), 1, 3, 13, 13, 3);
        });
        GuiIcons.save(to, "miok_gas", BLUE_FIRE, it -> {
            cloud(it, new Color(0xB9C8E8), 6, 1);
            it.line(new Color(0xD9A46A), 2, 2, 14, 7, 9);
            flame(it, 5, 3);
        });
        GuiIcons.save(to, "blue_sword", BLUE_FIRE, it -> {
            it.line(it.ramp.dark(), 4, 5, 10, 13, 2);
            it.line(it.ramp.mid(), 2, 5, 10, 13, 2);
            it.line(it.ramp.hot(), 1, 6, 9, 11, 4);
            it.line(DARK, 3, 1, 14, 4, 11);
        });
        GuiIcons.save(to, "gastille", BLUE_FIRE, it -> {
            it.box(SKIN, 0, 5, 4, 6);
            it.shape(it.ramp.dark(), 4, 7, 11, 5, 11, 11, 4, 9);
            it.shape(it.ramp.mid(), 4, 7, 11, 6, 11, 10, 4, 9);
            it.shape(it.ramp.light(), 9, 8, 11, 5, 12, 2, 13, 5, 16, 8, 13, 11, 12, 14, 11, 11);
            it.box(it.ramp.hot(), 11, 7, 3, 3);
        });
    }

    private static void smoke(Path to) {
        GuiIcons.save(to, "white_blow", SMOKE, it -> {
            cloud(it, it.ramp.dark(), 0, 6);
            it.box(it.ramp.light(), 4, 6, 6, 4);
            it.box(SKIN, 9, 4, 6, 7);
            it.box(it.ramp.hot(), 10, 5, 3, 1);
        });
        GuiIcons.save(to, "white_out", SMOKE, it -> {
            it.box(DARK, 6, 1, 4, 14);
            for (int y : new int[]{3, 7, 11}) {
                it.line(it.ramp.dark(), 3, 2, y + 1, 14, y);
                it.line(it.ramp.light(), 2, 2, y, 14, y - 1);
            }
        });
        GuiIcons.save(to, "white_snake", SMOKE, it -> {
            it.line(it.ramp.dark(), 4, 1, 13, 6, 13, 8, 8, 5, 4);
            it.line(it.ramp.light(), 2, 1, 13, 6, 13, 8, 8, 5, 4);
            it.shape(it.ramp.mid(), 4, 2, 11, 1, 15, 4, 11, 7, 5, 6);
            it.box(DARK, 11, 3, 1, 1);
        });
        GuiIcons.save(to, "white_vine", SMOKE, it -> {
            it.box(DARK, 6, 1, 4, 9);
            it.line(it.ramp.light(), 2, 3, 14, 13, 12, 3, 9, 13, 6, 4, 3);
            it.line(it.ramp.hot(), 1, 8, 15, 8, 12);
        });
        GuiIcons.save(to, "white_launcher", SMOKE, it -> {
            cloud(it, it.ramp.dark(), 0, 9);
            cloud(it, it.ramp.mid(), 3, 6);
            cloud(it, it.ramp.light(), 6, 2);
            it.box(it.ramp.hot(), 11, 4, 3, 1);
        });
    }

    /** Una figura piccola, larga 4 e alta 9. */
    private static void figure(GuiIcons it, Color color, int x, int y) {
        it.box(color, x + 1, y, 2, 2);
        it.box(color, x, y + 3, 4, 3);
        it.box(color, x, y + 6, 1, 3);
        it.box(color, x + 3, y + 6, 1, 3);
    }

    private static void drop(GuiIcons it, Color color, int x, int y) {
        it.box(color, x + 1, y, 1, 1);
        it.box(color, x, y + 1, 3, 3);
    }

    /** Un disco schiacciato sul terreno. */
    private static void pool(GuiIcons it, Color edge, Color inside, int y) {
        it.box(edge, 3, y, 10, 5);
        it.box(edge, 1, y + 1, 14, 3);
        it.box(inside, 4, y + 1, 8, 3);
    }

    private static void snow(Path to) {
        GuiIcons.save(to, "fubuki", SNOW, it -> {
            it.line(it.ramp.mid(), 2, 1, 4, 11, 4, 13, 2);
            it.line(it.ramp.light(), 2, 3, 8, 15, 8);
            it.line(it.ramp.mid(), 2, 1, 12, 10, 12, 12, 14);
            for (int[] at : new int[][]{{3, 1}, {7, 6}, {13, 5}, {5, 10}, {13, 11}}) it.box(it.ramp.hot(), at[0], at[1], 1, 1);
        });
        GuiIcons.save(to, "yuki_rabi", SNOW, it -> {
            it.box(it.ramp.dark(), 3, 7, 11, 7);
            it.box(it.ramp.light(), 4, 7, 9, 6);
            it.box(it.ramp.light(), 5, 1, 2, 6);
            it.box(it.ramp.light(), 9, 1, 2, 6);
            it.box(it.ramp.mid(), 5, 2, 1, 4);
            it.box(it.ramp.mid(), 9, 2, 1, 4);
            it.box(DARK, 6, 9, 1, 2);
            it.box(DARK, 10, 9, 1, 2);
        });
        GuiIcons.save(to, "kamakura", SNOW, it -> {
            it.shape(it.ramp.dark(), 1, 14, 1, 8, 4, 3, 8, 1, 12, 3, 15, 8, 15, 14);
            it.shape(it.ramp.light(), 2, 13, 2, 8, 5, 4, 8, 2, 11, 4, 14, 8, 14, 13);
            it.line(it.ramp.mid(), 1, 2, 9, 14, 9);
            it.line(it.ramp.mid(), 1, 5, 5, 11, 5);
        });
        GuiIcons.save(to, "kamakura_jussoushi", SNOW, it -> {
            it.shape(it.ramp.dark(), 0, 15, 0, 7, 4, 1, 8, 0, 12, 1, 16, 7, 16, 15);
            it.shape(it.ramp.mid(), 1, 15, 1, 7, 5, 2, 8, 1, 11, 2, 15, 7, 15, 15);
            it.shape(it.ramp.light(), 4, 15, 4, 9, 6, 5, 8, 4, 10, 5, 12, 9, 12, 15);
            figure(it, DARK, 6, 6);
        });
        GuiIcons.save(to, "yuki_gaki", SNOW, it -> {
            it.box(it.ramp.dark(), 1, 3, 14, 11);
            for (int row = 0; row < 3; row++) for (int x = 0; x < 3; x++) it.box(it.ramp.light(), 2 + x * 4 + (row % 2), 4 + row * 3, 3, 2);
            it.box(it.ramp.hot(), 1, 2, 14, 1);
        });
        GuiIcons.save(to, "snow_embrace", SNOW, it -> {
            figure(it, SKIN, 6, 3);
            it.line(it.ramp.light(), 3, 14, 3, 11, 9, 4, 9);
            it.line(it.ramp.mid(), 2, 2, 4, 5, 11, 12, 11);
        });
        GuiIcons.save(to, "mannen_yuki", SNOW, it -> {
            it.box(it.ramp.light(), 1, 2, 14, 12);
            it.box(it.ramp.dark(), 2, 6, 12, 6);
            for (int x = 2; x < 14; x += 3) {
                it.shape(it.ramp.hot(), x, 6, x + 3, 6, x + 1, 9);
                it.shape(it.ramp.hot(), x, 12, x + 3, 12, x + 1, 9);
            }
            it.box(DARK, 4, 3, 2, 2);
            it.box(DARK, 10, 3, 2, 2);
        });
        GuiIcons.save(to, "tabira_yuki", SNOW, it -> {
            it.line(it.ramp.dark(), 4, 4, 12, 14, 2);
            it.line(it.ramp.light(), 2, 4, 12, 14, 2);
            it.line(DARK, 2, 2, 9, 7, 14);
            it.line(SKIN, 3, 1, 15, 4, 12);
        });
    }

    private static void wax(Path to) {
        GuiIcons.save(to, "candle_lock", WAX, it -> {
            it.line(SKIN, 3, 5, 0, 5, 9);
            it.line(SKIN, 3, 11, 0, 11, 9);
            it.box(it.ramp.dark(), 2, 7, 12, 7);
            it.box(it.ramp.light(), 3, 8, 10, 5);
            it.box(DARK, 7, 9, 2, 3);
        });
        GuiIcons.save(to, "candle_wall", WAX, it -> {
            it.box(it.ramp.dark(), 1, 3, 14, 12);
            it.box(it.ramp.light(), 2, 4, 12, 10);
            for (int x : new int[]{3, 7, 11}) {
                it.box(it.ramp.mid(), x, 4, 2, 5 + x % 4);
                it.box(it.ramp.hot(), x, 1, 1, 2);
            }
        });
        GuiIcons.save(to, "doru_kaijo", WAX, it -> {
            it.box(it.ramp.light(), 1, 4, 9, 4);
            it.shape(it.ramp.mid(), 9, 3, 15, 5, 9, 9);
            it.box(DARK, 3, 5, 2, 2);
            drop(it, it.ramp.light(), 3, 10);
            drop(it, it.ramp.light(), 8, 11);
        });
        GuiIcons.save(to, "doru_ball", WAX, it -> {
            it.shape(it.ramp.dark(), 4, 1, 12, 1, 15, 4, 15, 12, 12, 15, 4, 15, 1, 12, 1, 4);
            it.shape(it.ramp.light(), 4, 2, 11, 2, 14, 5, 14, 11, 11, 14, 5, 14, 2, 11, 2, 5);
            it.box(Color.WHITE, 4, 4, 4, 2);
            it.line(it.ramp.mid(), 1, 5, 12, 11, 12);
        });
        GuiIcons.save(to, "candle_champion", WAX, it -> {
            it.box(it.ramp.light(), 5, 1, 6, 4);
            it.box(it.ramp.mid(), 4, 6, 8, 5);
            it.box(new Color(0xC8453A), 4, 10, 8, 1);
            it.box(it.ramp.light(), 0, 6, 4, 5);
            it.box(it.ramp.light(), 12, 6, 4, 5);
            it.box(it.ramp.mid(), 5, 12, 2, 3);
            it.box(it.ramp.mid(), 9, 12, 2, 3);
            it.box(DARK, 6, 3, 4, 1);
        });
        GuiIcons.save(to, "wax_harpoon", WAX, it -> {
            it.line(it.ramp.dark(), 3, 2, 14, 11, 5);
            it.line(it.ramp.light(), 1, 2, 14, 11, 5);
            it.shape(it.ramp.light(), 15, 1, 8, 4, 12, 8);
            it.line(it.ramp.mid(), 1, 7, 6, 11, 10);
        });
        GuiIcons.save(to, "candle_service", WAX, it -> {
            for (int x : new int[]{1, 6, 11}) {
                int top = x == 6 ? 4 : 7;
                it.box(it.ramp.light(), x, top, 4, 12 - top);
                it.box(it.ramp.hot(), x + 1, top - 3, 2, 3);
            }
            it.box(it.ramp.dark(), 0, 12, 16, 3);
        });
        GuiIcons.save(to, "candle_jacket", WAX, it -> {
            figure(it, SKIN, 6, 2);
            it.box(it.ramp.dark(), 3, 5, 10, 10);
            it.box(it.ramp.light(), 4, 6, 8, 8);
            it.box(it.ramp.mid(), 7, 6, 2, 8);
        });
        GuiIcons.save(to, "doru_yakata", WAX, it -> {
            it.shape(it.ramp.dark(), 0, 8, 8, 1, 16, 8);
            it.box(it.ramp.light(), 2, 8, 12, 7);
            it.box(DARK, 6, 10, 4, 5);
            it.box(it.ramp.mid(), 3, 10, 2, 2);
            it.box(it.ramp.mid(), 11, 10, 2, 2);
        });
        GuiIcons.save(to, "wax_double", WAX, it -> {
            figure(it, SKIN, 2, 4);
            figure(it, it.ramp.light(), 10, 4);
            it.box(it.ramp.hot(), 11, 1, 2, 2);
            it.line(it.ramp.dark(), 1, 7, 8, 9, 8);
        });
    }

    private static void venom(Path to) {
        GuiIcons.save(to, "hydra", VENOM, it -> {
            it.line(it.ramp.dark(), 3, 8, 15, 3, 9, 3, 4);
            it.line(it.ramp.dark(), 3, 8, 15, 13, 9, 13, 4);
            it.line(it.ramp.mid(), 3, 8, 15, 8, 4);
            for (int x : new int[]{1, 6, 11}) {
                it.box(it.ramp.light(), x, x == 6 ? 1 : 3, 4, 3);
                it.box(DARK, x + 1, x == 6 ? 2 : 4, 1, 1);
            }
        });
        GuiIcons.save(to, "chloro_ball", VENOM, it -> {
            it.shape(it.ramp.mid(), 5, 2, 11, 2, 14, 5, 14, 11, 11, 14, 5, 14, 2, 11, 2, 5);
            it.shape(it.ramp.light(), 6, 4, 10, 4, 12, 6, 12, 10, 10, 12, 6, 12, 4, 10, 4, 6);
            it.box(it.ramp.hot(), 5, 4, 3, 2);
        });
        GuiIcons.save(to, "venom_road", VENOM, it -> {
            it.line(it.ramp.dark(), 6, 1, 13, 6, 12, 9, 6, 15, 4);
            it.line(it.ramp.mid(), 4, 1, 13, 6, 12, 9, 6, 15, 4);
            it.box(SKIN, 8, 5, 3, 3);
        });
        GuiIcons.save(to, "doku_fugu", VENOM, it -> {
            it.shape(it.ramp.mid(), 5, 3, 11, 3, 13, 6, 13, 10, 11, 13, 5, 13, 3, 10, 3, 6);
            for (int[] at : new int[][]{{7, 0, 2, 3}, {7, 13, 2, 3}, {0, 7, 3, 2}, {13, 7, 3, 2}}) it.box(it.ramp.light(), at[0], at[1], at[2], at[3]);
            it.box(DARK, 5, 6, 2, 2);
            it.box(DARK, 9, 6, 2, 2);
            it.box(it.ramp.dark(), 7, 10, 2, 1);
        });
        GuiIcons.save(to, "doku_gumo", VENOM, it -> {
            cloud(it, it.ramp.dark(), 0, 8);
            cloud(it, it.ramp.mid(), 6, 6);
            it.line(it.ramp.hot(), 1, 6, 1, 9, 1, 6, 4, 9, 4);
            it.line(it.ramp.light(), 1, 12, 1, 14, 1, 12, 3, 14, 3);
        });
        GuiIcons.save(to, "venom_demon", VENOM, it -> {
            it.box(RED, 2, 3, 12, 9);
            it.shape(RED, 1, 0, 5, 3, 2, 6);
            it.shape(RED, 15, 0, 11, 3, 14, 6);
            it.box(it.ramp.hot(), 4, 5, 3, 3);
            it.box(it.ramp.hot(), 9, 5, 3, 3);
            it.box(DARK, 5, 6, 1, 1);
            it.box(DARK, 10, 6, 1, 1);
            for (int x = 4; x < 12; x += 2) it.box(it.ramp.hot(), x, 10, 1, 3);
        });
    }

    private static void sand(Path to) {
        GuiIcons.save(to, "desert_spada", SAND, it -> {
            it.shape(it.ramp.dark(), 1, 14, 13, 1, 15, 3, 5, 15);
            it.shape(it.ramp.mid(), 2, 14, 13, 2, 14, 3, 5, 14);
            it.line(it.ramp.hot(), 1, 3, 13, 13, 2);
        });
        GuiIcons.save(to, "barchan", SAND, it -> {
            it.shape(it.ramp.dark(), 4, 0, 11, 2, 15, 8, 11, 14, 4, 16, 9, 11, 10, 8, 9, 5);
            it.shape(it.ramp.mid(), 6, 1, 11, 3, 14, 8, 11, 13, 6, 15, 10, 11, 11, 8, 10, 5);
            it.line(it.ramp.light(), 1, 12, 5, 13, 8, 12, 11);
        });
        GuiIcons.save(to, "dry_hand", SAND, it -> {
            it.box(it.ramp.mid(), 4, 7, 8, 7);
            for (int x = 4; x < 12; x += 2) it.box(it.ramp.light(), x, 2 + x % 3, 1, 6);
            it.box(it.ramp.dark(), 6, 9, 4, 3);
            drop(it, new Color(0x6FC8FF), 13, 2);
            drop(it, new Color(0x6FC8FF), 0, 6);
        });
        GuiIcons.save(to, "sables", SAND, it -> {
            for (int row = 0; row < 6; row++) {
                int half = 7 - row;
                it.box(row % 2 == 0 ? it.ramp.light() : it.ramp.mid(), 8 - half + row % 2, 1 + row * 2 + row / 3, half * 2, 2);
            }
        });
        GuiIcons.save(to, "ground_death", SAND, it -> {
            it.box(it.ramp.mid(), 0, 9, 16, 6);
            it.line(DARK, 1, 8, 9, 6, 12, 7, 15);
            it.line(DARK, 1, 8, 10, 12, 12, 15, 11);
            it.line(DARK, 1, 6, 12, 1, 13);
            it.box(SKIN, 6, 3, 4, 6);
            it.box(it.ramp.light(), 5, 8, 6, 1);
        });
        GuiIcons.save(to, "desert_girasole", SAND, it -> {
            pool(it, it.ramp.light(), it.ramp.mid(), 5);
            it.box(it.ramp.dark(), 6, 7, 4, 2);
            it.line(it.ramp.dark(), 1, 2, 7, 6, 6);
            it.line(it.ramp.dark(), 1, 14, 8, 10, 9);
            it.line(it.ramp.hot(), 1, 8, 0, 8, 4);
        });
        GuiIcons.save(to, "desert_la_spada", SAND, it -> {
            for (int i = 0; i < 4; i++) {
                it.line(it.ramp.dark(), 2, 1 + i * 4, 15, 3 + i * 4, 2);
                it.line(it.ramp.light(), 1, 1 + i * 4, 15, 3 + i * 4, 2);
            }
        });
        GuiIcons.save(to, "sables_pesado", SAND, it -> {
            it.shape(it.ramp.mid(), 6, 3, 10, 3, 13, 6, 13, 10, 10, 13, 6, 13, 3, 10, 3, 6);
            it.line(it.ramp.light(), 2, 5, 9, 8, 5, 11, 8);
            it.line(it.ramp.dark(), 1, 6, 11, 10, 10);
            for (int[] at : new int[][]{{0, 0}, {14, 0}, {0, 14}, {14, 14}}) it.box(it.ramp.hot(), at[0], at[1], 2, 2);
        });
    }

    private static void mucus(Path to) {
        GuiIcons.save(to, "beta_chain", MUCUS, it -> {
            it.line(it.ramp.dark(), 4, 2, 13, 6, 9, 9, 9, 14, 3);
            it.line(it.ramp.light(), 2, 2, 13, 6, 9, 9, 9, 14, 3);
            it.box(it.ramp.mid(), 0, 11, 4, 4);
            it.box(it.ramp.mid(), 12, 1, 4, 4);
        });
        GuiIcons.save(to, "beta_meteora", MUCUS, it -> {
            it.shape(new Color(0x5C5953), 7, 1, 13, 1, 15, 5, 14, 9, 9, 10, 6, 6);
            it.shape(new Color(0xA09B93), 8, 2, 12, 2, 13, 5, 9, 6);
            it.line(it.ramp.light(), 2, 1, 15, 4, 11, 8, 8);
            it.line(it.ramp.mid(), 2, 6, 4, 14, 8);
        });
        GuiIcons.save(to, "beta_launcher", MUCUS, it -> {
            for (int[] at : new int[][]{{1, 9}, {6, 5}, {11, 1}, {10, 9}}) {
                it.box(it.ramp.dark(), at[0], at[1], 5, 5);
                it.box(it.ramp.mid(), at[0], at[1], 4, 4);
                it.box(Color.WHITE, at[0] + 1, at[1] + 1, 1, 1);
            }
        });
        GuiIcons.save(to, "hanamizu", MUCUS, it -> {
            it.box(SKIN, 0, 4, 5, 6);
            it.line(it.ramp.light(), 1, 5, 6, 15, 5);
            it.line(it.ramp.light(), 1, 5, 9, 15, 9);
            it.line(it.ramp.dark(), 1, 5, 7, 15, 6);
            it.line(it.ramp.dark(), 1, 5, 10, 15, 10);
        });
        GuiIcons.save(to, "beta_ignite", MUCUS, it -> {
            it.box(new Color(0x7C7F88), 5, 9, 6, 6);
            it.box(new Color(0xB9BDC6), 6, 9, 1, 6);
            it.shape(new Color(0xE5533D), 4, 8, 5, 3, 8, 0, 11, 3, 12, 8);
            it.shape(it.ramp.hot(), 6, 8, 7, 4, 8, 2, 9, 4, 10, 8);
            drop(it, it.ramp.mid(), 1, 9);
            drop(it, it.ramp.mid(), 13, 8);
        });
    }

    private static void mud(Path to) {
        GuiIcons.save(to, "bottomless_swamp", MUD, it -> {
            pool(it, it.ramp.dark(), it.ramp.mid(), 9);
            it.box(SKIN, 7, 4, 2, 6);
            it.box(SKIN, 6, 3, 4, 2);
            it.box(it.ramp.light(), 3, 10, 2, 1);
            it.box(it.ramp.light(), 11, 11, 2, 1);
        });
        GuiIcons.save(to, "swamp_swallow", MUD, it -> {
            it.shape(it.ramp.mid(), 4, 1, 12, 1, 15, 5, 15, 12, 12, 15, 4, 15, 1, 12, 1, 5);
            it.shape(it.ramp.dark(), 5, 4, 11, 4, 13, 7, 13, 11, 11, 13, 5, 13, 3, 11, 3, 7);
            figure(it, SKIN, 6, 5);
        });
        GuiIcons.save(to, "swamp_store", MUD, it -> {
            it.box(it.ramp.dark(), 1, 4, 14, 10);
            it.box(it.ramp.mid(), 2, 5, 12, 3);
            it.box(it.ramp.mid(), 2, 9, 12, 4);
            it.box(it.ramp.hot(), 7, 7, 2, 3);
        });
        GuiIcons.save(to, "numa_gatling", MUD, it -> {
            cloud(it, it.ramp.mid(), 0, 5);
            for (int y : new int[]{5, 8, 11}) it.box(new Color(0xAEB4BE), 6, y, 8, 2);
            it.box(new Color(0x3B3F47), 6, 4, 2, 10);
            it.box(new Color(0xFFD98A), 14, 7, 2, 3);
        });
        GuiIcons.save(to, "mud_mask", MUD, it -> {
            it.box(SKIN, 5, 11, 6, 4);
            it.shape(it.ramp.dark(), 5, 0, 11, 0, 14, 4, 14, 9, 11, 12, 5, 12, 2, 9, 2, 4);
            it.shape(it.ramp.mid(), 5, 1, 11, 1, 13, 4, 13, 8, 10, 11, 6, 11, 3, 8, 3, 4);
            it.box(it.ramp.light(), 5, 3, 4, 2);
        });
    }
}
