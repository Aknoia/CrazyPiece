package crazypiece.dev;

import crazypiece.dev.Skin.Part;

import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.Random;

/** I vestiti dei personaggi, disegnati da zero, e i loro oggetti. Sono persone qualunque, nessuno del manga. */
final class PeopleTextures {
    private static final int TAN = 0xE0A878, PALE = 0xF0C39C, DARK = 0x9A6642;
    private static final int WHITE = 0xF2F2EE, NAVY = 0x2B4A86, LEATHER = 0x6B4527, GOLD = 0xE8BE4A, BLACK = 0x2A2730;

    private PeopleTextures() {}

    /** @param assets la cartella {@code assets/crazypiece} */
    static void write(Path assets) {
        Path people = assets.resolve("textures/entity/person");
        HakiTextures.save(merchant(), people.resolve("merchant.png"));
        HakiTextures.save(marineOffice(), people.resolve("marine_office.png"));
        HakiTextures.save(pirate(), people.resolve("pirate_recruiter.png"));
        HakiTextures.save(hunter(), people.resolve("hunter_recruiter.png"));
        HakiTextures.save(guildman(), people.resolve("cross_guild_contact.png"));
        HakiTextures.save(soldier(21, PALE, 0x4A3524), people.resolve("marine_soldier_1.png"));
        HakiTextures.save(soldier(22, TAN, 0x1F1B1D), people.resolve("marine_soldier_2.png"));
        HakiTextures.save(officer(), people.resolve("marine_officer_1.png"));
        HakiTextures.save(buccaneer(24, PALE, 0x9A4A24, 0x3F7F62), people.resolve("pirate_1.png"));
        HakiTextures.save(buccaneer(25, DARK, 0x18130F, 0xC7912F), people.resolve("pirate_2.png"));
        HakiTextures.save(tracker(), people.resolve("bounty_hunter_1.png"));
        HakiTextures.save(rifle(), assets.resolve("textures/item/rifle.png"));
        HakiTextures.save(newspaper(), assets.resolve("textures/item/newspaper.png"));
        HakiTextures.save(posterItem(), assets.resolve("textures/item/poster.png"));
        // Le monete piccole sono di rame, poi d'argento, poi d'oro; crescono con il valore.
        int[][] metals = {{1, 0xC77B4A}, {5, 0xD08A52}, {10, 0xAEB6C4}, {50, 0xC2CAD6}, {100, 0xE0B43C}, {500, 0xF2CB4C}};
        for (int i = 0; i < metals.length; i++) HakiTextures.save(coin(8 + i, metals[i][1]), assets.resolve("textures/item/belly_coin_" + metals[i][0] + ".png"));
        int[][] notes = {{1000, 0x8FB08A}, {5000, 0x8AA3C2}, {10000, 0xC79A78}};
        for (int[] note : notes) HakiTextures.save(note(note[1]), assets.resolve("textures/item/belly_note_" + note[0] + ".png"));
        HakiTextures.save(pouch(), assets.resolve("textures/item/belly_pouch.png"));
        HakiTextures.save(handcuffs(), assets.resolve("textures/item/handcuffs.png"));
        HakiTextures.save(poster(), assets.resolve("textures/block/poster.png"));
    }

    private static void boots(Skin it, int trousers, int boots) {
        it.band(0, 12, trousers, Skin.LEGS).ends(trousers, boots, Skin.LEGS).band(9, 12, boots, Skin.LEGS);
    }

    /** Grembiule verde acqua, baffi, borsa a tracolla. */
    private static BufferedImage merchant() {
        var it = Skin.body(11, TAN, 0x5A3A20, 0x3A2A1C);
        it.front(Part.HEAD, 2, 6, 4, 1, 0x5A3A20).front(Part.HEAD, 1, 7, 1, 1, 0x5A3A20).front(Part.HEAD, 6, 7, 1, 1, 0x5A3A20);
        it.band(0, 12, WHITE, Part.BODY).ends(WHITE, LEATHER, Part.BODY).band(0, 7, WHITE, Skin.ARMS).ends(WHITE, 0, Skin.ARMS);
        it.front(Part.BODY, 3, 0, 2, 1, TAN);
        it.front(Part.JACKET, 1, 3, 6, 9, 0x2FA394).front(Part.JACKET, 1, 0, 1, 3, 0x247F73).front(Part.JACKET, 6, 0, 1, 3, 0x247F73);
        it.front(Part.JACKET, 2, 8, 4, 2, 0x247F73);
        it.band(10, 11, LEATHER, Part.BODY);
        for (int i = 0; i < 8; i++) it.back(Part.JACKET, i, i, 1, 2, LEATHER);
        // Un cappello di tela con la tesa.
        it.band(0, 2, 0xD9C08A, Part.HAT).ends(0xD9C08A, 0, Part.HAT).band(1, 2, 0x2FA394, Part.HAT);
        boots(it, 0x6E5A44, 0x3B2A1C);
        return it.image;
    }

    /** Berretto bianco e blu, fazzoletto, spalline, mantello corto. */
    private static BufferedImage marineOffice() {
        var it = Skin.body(12, PALE, 0x2D2A33, 0x2F5D86);
        it.band(0, 12, WHITE, Part.BODY).ends(WHITE, NAVY, Part.BODY).band(0, 10, WHITE, Skin.ARMS).ends(GOLD, 0, Skin.ARMS);
        it.band(9, 10, NAVY, Skin.ARMS);
        it.front(Part.BODY, 2, 0, 4, 1, NAVY).front(Part.BODY, 3, 1, 2, 3, NAVY);
        for (int y = 4; y < 10; y += 2) it.front(Part.BODY, 2, y, 1, 1, GOLD).front(Part.BODY, 5, y, 1, 1, GOLD);
        it.band(10, 11, NAVY, Part.BODY).front(Part.BODY, 3, 10, 2, 1, GOLD);
        it.band(0, 1, GOLD, Skin.SLEEVES);
        it.band(0, 2, WHITE, Part.HAT).ends(WHITE, 0, Part.HAT).band(2, 3, NAVY, Part.HAT);
        it.front(Part.HAT, 3, 1, 2, 1, NAVY);
        boots(it, NAVY, BLACK);
        return it.image;
    }

    /** Bandana rossa, benda, maglia a righe e gilè. */
    private static BufferedImage pirate() {
        var it = Skin.body(13, DARK, 0x1E1A1C, 0x20160E);
        it.front(Part.HEAD, 4, 3, 4, 1, BLACK).front(Part.HEAD, 5, 4, 2, 1, BLACK);
        it.band(6, 8, 0x1E1A1C, Part.HEAD).front(Part.HEAD, 3, 6, 2, 1, 0xB9785A);
        it.band(0, 12, WHITE, Part.BODY).ends(WHITE, LEATHER, Part.BODY);
        for (int y = 1; y < 10; y += 2) it.band(y, y + 1, 0x8E2B2B, Part.BODY);
        it.band(0, 4, WHITE, Skin.ARMS).ends(WHITE, 0, Skin.ARMS).band(1, 2, 0x8E2B2B, Skin.ARMS).band(3, 4, 0x8E2B2B, Skin.ARMS);
        it.front(Part.JACKET, 0, 0, 2, 10, LEATHER).front(Part.JACKET, 6, 0, 2, 10, LEATHER).back(Part.JACKET, 0, 0, 8, 10, LEATHER);
        it.band(9, 11, 0xC83A33, Part.BODY).front(Part.BODY, 3, 9, 2, 2, GOLD);
        it.band(0, 3, 0xC83A33, Part.HAT).ends(0xC83A33, 0, Part.HAT).back(Part.HAT, 3, 3, 2, 3, 0x96291F);
        boots(it, 0x3C4457, 0x241A14);
        return it.image;
    }

    /** Cappello scuro, sciarpa, cappotto lungo con le cinghie. */
    private static BufferedImage hunter() {
        var it = Skin.body(14, PALE, 0x8A6A3A, 0x4C5E3C);
        int coat = 0x4F5B43;
        it.band(0, 12, 0xC9B892, Part.BODY).ends(coat, coat, Part.BODY).band(0, 10, coat, Skin.ARMS).ends(coat, 0, Skin.ARMS).band(10, 12, LEATHER, Skin.ARMS);
        it.band(0, 12, coat, Part.JACKET).front(Part.JACKET, 3, 2, 2, 10, 0xC9B892);
        it.band(0, 2, 0xA8472F, Part.JACKET);
        for (int i = 0; i < 7; i++) it.front(Part.JACKET, i, 3 + i, 1, 1, LEATHER);
        it.band(9, 10, LEATHER, Part.JACKET).front(Part.JACKET, 3, 9, 2, 1, GOLD);
        it.band(0, 6, coat, Skin.PANTS);
        it.band(0, 2, 0x3A2C22, Part.HAT).ends(0x3A2C22, 0, Part.HAT).band(2, 3, 0x2A1F18, Part.HAT);
        boots(it, 0x5B4A38, 0x2A1F18);
        return it.image;
    }

    /** Bombetta viola, giacca a scacchi e guanti bianchi: la Cross Guild è nata in un circo. */
    private static BufferedImage guildman() {
        var it = Skin.body(27, PALE, 0x5B2A6E, 0x2A2A2A);
        int purple = 0x5A3A86;
        it.front(Part.HEAD, 2, 6, 4, 1, 0x5B2A6E);
        it.band(0, 12, purple, Part.BODY).ends(purple, purple, Part.BODY).band(0, 9, purple, Skin.ARMS).ends(purple, 0, Skin.ARMS).band(9, 12, WHITE, Skin.ARMS);
        for (int y = 0; y < 10; y += 2) for (int x = y / 2 % 2 * 2; x < 8; x += 4) it.front(Part.BODY, x, y, 2, 2, 0xD9A23C).back(Part.BODY, x, y, 2, 2, 0xD9A23C);
        it.front(Part.BODY, 3, 0, 2, 9, WHITE).front(Part.BODY, 2, 1, 4, 2, 0xC83A33).band(10, 11, BLACK, Part.BODY);
        it.band(0, 3, purple, Part.HAT).ends(purple, 0, Part.HAT).band(2, 3, 0xD9A23C, Part.HAT);
        boots(it, 0x2E2A38, 0xC83A33);
        return it.image;
    }

    /** Maglia bianca, fazzoletto e pantaloni blu, berretto con la fascia. */
    private static BufferedImage soldier(long seed, int skin, int hair) {
        var it = Skin.body(seed, skin, hair, 0x33506E);
        it.band(0, 12, WHITE, Part.BODY).ends(WHITE, NAVY, Part.BODY).band(0, 4, WHITE, Skin.ARMS).ends(WHITE, 0, Skin.ARMS).band(3, 4, NAVY, Skin.ARMS);
        // Il colletto alla marinara, con il nodo davanti e il quadrato dietro.
        it.front(Part.BODY, 1, 0, 6, 1, NAVY).front(Part.BODY, 2, 1, 4, 1, NAVY).front(Part.BODY, 3, 2, 2, 3, NAVY).back(Part.BODY, 1, 0, 6, 4, NAVY);
        it.band(10, 11, LEATHER, Part.BODY).front(Part.BODY, 3, 10, 2, 1, GOLD);
        it.band(0, 2, WHITE, Part.HAT).ends(WHITE, 0, Part.HAT).band(2, 3, NAVY, Part.HAT);
        boots(it, NAVY, BLACK);
        return it.image;
    }

    /** Vestito scuro, cravatta e il lungo cappotto bianco con le spalline. */
    private static BufferedImage officer() {
        var it = Skin.body(23, TAN, 0x6E6A66, 0x3A3A3A);
        int suit = 0x3A3F52;
        it.front(Part.HEAD, 2, 6, 4, 1, 0x6E6A66);
        it.band(0, 12, suit, Part.BODY).ends(suit, suit, Part.BODY).band(0, 10, suit, Skin.ARMS).ends(suit, 0, Skin.ARMS);
        it.front(Part.BODY, 3, 0, 2, 5, WHITE).front(Part.BODY, 3, 1, 2, 4, 0x8E2B2B);
        it.band(0, 12, WHITE, Part.JACKET).front(Part.JACKET, 2, 0, 4, 12, 0);
        it.band(0, 8, WHITE, Skin.SLEEVES).ends(GOLD, 0, Skin.SLEEVES).band(0, 1, GOLD, Skin.SLEEVES).band(7, 8, NAVY, Skin.SLEEVES);
        // Due segni sulla schiena, dove sul cappotto c'è scritto Giustizia: a questa misura le lettere non ci stanno.
        it.back(Part.JACKET, 3, 2, 2, 3, BLACK).back(Part.JACKET, 3, 6, 2, 3, BLACK);
        it.band(0, 5, WHITE, Skin.PANTS);
        for (Part leg : Skin.PANTS) it.front(leg, 0, 0, 4, 5, 0);
        boots(it, suit, BLACK);
        return it.image;
    }

    /** Un pirata qualunque: bandana, gilè aperto, fascia in vita e pantaloni corti. */
    private static BufferedImage buccaneer(long seed, int skin, int hair, int cloth) {
        var it = Skin.body(seed, skin, hair, 0x2B221A);
        it.front(Part.HEAD, 2, 7, 4, 1, hair);
        it.band(0, 12, skin, Part.BODY).ends(skin, cloth, Part.BODY);
        it.front(Part.JACKET, 0, 0, 2, 10, cloth).front(Part.JACKET, 6, 0, 2, 10, cloth).back(Part.JACKET, 0, 0, 8, 10, cloth);
        it.band(9, 11, 0x7A2E3A, Part.BODY).band(9, 11, LEATHER, Skin.ARMS);
        it.band(0, 2, cloth, Part.HAT).ends(cloth, 0, Part.HAT).back(Part.HAT, 5, 2, 2, 3, cloth);
        it.band(0, 12, skin, Skin.LEGS).band(0, 7, 0x4A4F63, Skin.LEGS).ends(0x4A4F63, LEATHER, Skin.LEGS).band(10, 12, LEATHER, Skin.LEGS);
        return it.image;
    }

    /** Cappello a tesa, fazzoletto sul volto e cartucciera. */
    private static BufferedImage tracker() {
        var it = Skin.body(26, TAN, 0x2B2320, 0x5E4A2A);
        int coat = 0x5A4636;
        it.band(6, 8, 0x8E2B2B, Part.HEAD);
        it.band(0, 12, coat, Part.BODY).ends(coat, coat, Part.BODY).band(0, 11, coat, Skin.ARMS).ends(coat, 0, Skin.ARMS);
        it.front(Part.BODY, 3, 0, 2, 9, 0xB9A47C).band(9, 11, BLACK, Part.BODY).front(Part.BODY, 3, 9, 2, 2, GOLD);
        for (int i = 0; i < 8; i++) it.front(Part.JACKET, 7 - i, 1 + i, 1, 2, i % 2 == 0 ? LEATHER : GOLD);
        it.band(0, 3, 0x33291F, Part.HAT).ends(0x33291F, 0, Part.HAT).band(2, 3, 0x8E2B2B, Part.HAT);
        boots(it, 0x3E3A38, 0x241A14);
        return it.image;
    }

    private static BufferedImage rifle() {
        return pixels(new String[]{
                "..............oo", ".............oso", "............oso.", "...........oso..", "..........oso...", ".........oso....", "........olso....", ".......olwo.....",
                "......olwo......", ".....oswo.......", "....ogowo.......", "...owwoo........", "..owwdo.........", ".owwdo..........", ".owdo...........", "..oo............"},
                "o", 0xFF2A2018, "s", 0xFFB4BAC4, "l", 0xFF9B6B3E, "w", 0xFF7A4E2A, "d", 0xFF5A371C, "g", 0xFFE0B43C);
    }

    private static BufferedImage newspaper() {
        return pixels(new String[]{
                "................", "..ddddddddddd...", ".dwwwwwwwwwwwd..", ".dwkkkkkkkkkwdd.", ".dwwwwwwwwwwwdgd", ".dwkkkkwkkkkwdgd", ".dwkppkwwwwwwdgd",
                ".dwkppkwkkkkwdgd", ".dwkppkwwwwwwdgd", ".dwkkkkwkkkkwdgd", ".dwwwwwwwwwwwdgd", ".dwkkkkwkkkkwdgd", ".dwwwwwwwwwwwdgd", ".dwwwwwwwwwwwggd",
                "..dddddddddddd..", "................"}, "d", 0xFF4A4238, "w", 0xFFEDE6D2, "k", 0xFF8C8574, "g", 0xFFC9C0A8, "p", 0xFF5D564A);
    }

    private static BufferedImage posterItem() {
        return pixels(new String[]{
                "..pppppppppppp..", "..pkkpkkkpkkpp..", "..pppppppppppp..", "..ppkkkkkkkkpp..", "..ppkhhhhhhkpp..", "..ppkhsssshkpp..", "..ppksksskskpp..",
                "..ppkssssssKpp..", "..ppksskksskpp..", "..ppkkkkkkkkpp..", "..pppppppppppp..", "..pkkkkkkkkkkp..", "..pppppppppppp..", "..ppkkkkkkkkpp..",
                "..pppppppppppo..", "..oooooooooooo.."}, "p", 0xFFE6D3A8, "k", 0xFF3B2A1A, "K", 0xFF3B2A1A, "h", 0xFF6B4527, "s", 0xFFE0A878, "o", 0xFFB59C6A);
    }

    /** Il segno del Belly: una B con due tratti in alto e in basso. */
    private static final String[] SIGN = {".#...", "####.", ".#.##", ".###.", ".#.##", "####.", ".#..."};

    private static BufferedImage coin(int size, int metal) {
        var image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        double middle = 7.5;
        double radius = size / 2.0 + 0.5;
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                double away = Math.hypot(x - middle, y - middle);
                if (away > radius) continue;
                double light = away > radius - 1 ? 0.45 : away > radius - 2 ? 1.18 - (x + y) / 60.0 : 0.92;
                image.setRGB(x, y, shade(metal, light));
            }
        }
        sign(image, 5, 4, shade(metal, 0.4));
        return image;
    }

    private static BufferedImage note(int paper) {
        var image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 3; y < 13; y++) {
            for (int x = 0; x < 16; x++) {
                boolean edge = x == 0 || x == 15 || y == 3 || y == 12;
                boolean line = x == 2 || x == 13 || y == 5 && (x < 5 || x > 10) || y == 10 && (x < 5 || x > 10);
                image.setRGB(x, y, shade(paper, edge ? 0.5 : line ? 0.75 : 1.12));
            }
        }
        sign(image, 5, 4, shade(paper, 0.35));
        return image;
    }

    private static BufferedImage pouch() {
        var image = pixels(new String[]{
                "................", "....oo.oo.oo....", "...olmomlomdo...", "....olmmmmdo....", ".....occccro....", "....olmmmmddo...", "...ollmmmmmddo..", "..ollmmmmmmmddo.",
                "..olmmmmmmmmddo.", "..olmmmmmmmmddo.", "..olmmmmmmmmddo.", "..olmmmmmmmdddo.", "..oommmmmmmddoo.", "...oodddddddoo..", ".....ooooooo....", "................"},
                "o", 0xFF2E1E12, "l", 0xFFC79A62, "m", 0xFFA67840, "d", 0xFF7C5428, "c", 0xFFE0B43C, "r", 0xFFAA7E22);
        sign(image, 5, 6, 0xFFF2CB4C);
        return image;
    }

    private static void sign(BufferedImage image, int left, int top, int color) {
        for (int y = 0; y < SIGN.length; y++) {
            for (int x = 0; x < SIGN[y].length(); x++) if (SIGN[y].charAt(x) == '#') image.setRGB(left + x, top + y, color);
        }
    }

    private static int shade(int color, double light) {
        int shaded = 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) shaded |= Math.min((int) ((color >> shift & 255) * light), 255) << shift;
        return shaded;
    }

    private static BufferedImage handcuffs() {
        return pixels(new String[]{
                "................", "...oooo.........", "..ollmmo........", ".olmoodmo.......", ".olo..odo.......", ".omo..odo.......", ".omoooddo.......", "..ommddoo.......",
                "...oooo.olo.....", "........olooooo.", ".........olllmmo", "........olmoodmo", "........omo..odo", "........omo..odo", "........omdooddo", ".........oddddo."},
                "o", 0xFF26262C, "l", 0xFFD8DCE4, "m", 0xFF9BA1AE, "d", 0xFF636977);
    }

    /** Il foglio, 48 per 64, con i bordi strappati, la scritta e il riquadro del volto. Il resto lo scrive il gioco. */
    private static BufferedImage poster() {
        var image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        var random = new Random(30);
        for (int y = 0; y < 64; y++) {
            int left = 8 + (random.nextInt(4) == 0 ? 1 : 0);
            int right = 56 - (random.nextInt(4) == 0 ? 1 : 0);
            for (int x = left; x < right; x++) {
                if ((y == 0 || y == 63) && random.nextInt(4) == 0) continue;
                boolean edge = x < 10 || x > 53 || y < 2 || y > 61;
                int shade = random.nextInt(9) - 4 - (edge ? 26 : 0);
                image.setRGB(x, y, 0xFF000000 | 0xE6 + shade << 16 | 0xD3 + shade << 8 | 0xA8 + shade);
            }
        }
        String[][] letters = {
                {"#...#", "#...#", "#...#", "#.#.#", "#.#.#", "##.##", "#...#", "#...#"}, {".###.", "#...#", "#...#", "#...#", "#####", "#...#", "#...#", "#...#"},
                {"#...#", "##..#", "##..#", "#.#.#", "#.#.#", "#..##", "#..##", "#...#"}, {"#####", "..#..", "..#..", "..#..", "..#..", "..#..", "..#..", "..#.."},
                {"#####", "#....", "#....", "####.", "#....", "#....", "#....", "#####"}, {"####.", "#...#", "#...#", "#...#", "#...#", "#...#", "#...#", "####."}};
        for (int i = 0; i < letters.length; i++) {
            for (int y = 0; y < 8; y++) {
                for (int x = 0; x < 5; x++) {
                    // Un punto in più di larghezza: il tratto è grosso come sui manifesti.
                    if (letters[i][y].charAt(x) == '#') for (int wide = 0; wide < 2; wide++) image.setRGB(11 + i * 7 + x + wide, 4 + y, 0xFF3B2A1A);
                }
            }
        }
        for (int i = 0; i < 26; i++) {
            for (int[] at : new int[][]{{19 + i, 14}, {19 + i, 39}, {19, 14 + i}, {44, 14 + i}}) image.setRGB(at[0], at[1], 0xFF3B2A1A);
        }
        return image;
    }

    /** Un'immagine scritta a lettere; un punto è vuoto. */
    static BufferedImage pixels(String[] rows, Object... palette) {
        var image = new BufferedImage(rows[0].length(), rows.length, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < rows.length; y++) {
            for (int x = 0; x < rows[y].length(); x++) {
                for (int i = 0; i < palette.length; i += 2) {
                    if (((String) palette[i]).charAt(0) == rows[y].charAt(x)) image.setRGB(x, y, (Integer) palette[i + 1]);
                }
            }
        }
        return image;
    }
}
