package crazypiece.dev;

import com.mojang.blaze3d.platform.Window;
import crazypiece.CrazyPiece;
import crazypiece.client.ClientMoves;
import crazypiece.client.screen.PlayerScreen;
import crazypiece.faction.CrewRequest;
import crazypiece.faction.Factions;
import crazypiece.faction.Rank;
import crazypiece.fruit.DevilFruit;
import crazypiece.level.Experience;
import crazypiece.level.Reserve;
import crazypiece.level.SpendPoints;
import crazypiece.level.Stat;
import crazypiece.level.StatPoints;
import crazypiece.move.Move;
import crazypiece.move.Moves;
import crazypiece.move.QuickSlots;
import crazypiece.people.Job;
import crazypiece.people.People;
import crazypiece.people.Resident;
import crazypiece.people.Speak;
import net.minecraft.client.InputType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.AbstractContainerWidget;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.lwjgl.glfw.GLFW;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/** La schermata del giocatore: scala, scorrimento, tastiera, pulsanti da tenere premuti. Fotografa ogni pagina in ogni misura. */
final class GuiChecks extends Checks {
    private static final String[] PAGES = {"overview", "stats", "fruit", "moves", "haki", "rank", "crew", "bounty", "keys", "rules"};
    private static final int[][] SIZES = {{1920, 1080}, {1280, 720}, {854, 480}};

    private int marker;
    private long hudNanos;
    private int hudFrames;
    private long layerStart;
    private Resident resident;

    GuiChecks() {
        NeoForge.EVENT_BUS.addListener((RenderGuiLayerEvent.Pre event) -> layerStart = System.nanoTime());
        NeoForge.EVENT_BUS.addListener((RenderGuiLayerEvent.Post event) -> {
            if (!event.getName().getNamespace().equals(CrazyPiece.ID)) return;
            hudNanos += System.nanoTime() - layerStart;
            if (event.getName().getPath().equals("level")) hudFrames++;
        });
    }

    @Override
    void planFirstRun() {
        then(0, () -> {
            prepare("membership", "wallet", "experience", "stat_points", "quick_slots", "haki", "cooldowns");
            command("livello Dev1 18");
            command("soldi Dev1 10000000000");
            command("haki risveglia observation Dev1");
            command("haki risveglia armament Dev1");
            command("azzera_tp Dev1");
        });
        then(60, () -> {
            onClient(() -> spend(Stat.STRENGTH, 14));
            onClient(() -> spend(Stat.RESISTANCE, 10));
            onClient(() -> spend(Stat.AGILITY, 7));
            onClient(() -> spend(Stat.SPIRIT, 9));
            onClient(() -> spend(Stat.FRUIT_POWER, 5));
        });
        planScale();
        planHud();
        planPhotos();
        planPointer();
        planKeyboard();
        planHold();
        planLeaving();
    }

    private void planScale() {
        for (int[] size : SIZES) {
            String name = size[0] + "x" + size[1];
            then(5, () -> onClient(() -> Minecraft.getInstance().getWindow().setWindowed(size[0], size[1])));
            then(20, () -> onClient(() -> {
                check("the window is " + name, window().getWidth() == size[0] && window().getHeight() == size[1]);
                double normal = window().getGuiScale();
                openTab("overview");
                LOGGER.info("scale at {}: {} instead of {}, {}x{} units", name, window().getGuiScale(), normal, screen().width, screen().height);
                check("at " + name + " the screen has its own scale", window().getGuiScale() == expected(size));
                screen().onClose();
                check("closing puts the scale back at " + name, window().getGuiScale() == normal);
            }));
        }
        then(5, () -> onClient(() -> {
            openTab("rules");
            Minecraft.getInstance().getWindow().setWindowed(1280, 720);
        }));
        then(20, () -> onClient(() -> {
            check("resizing keeps the page and its scale", window().getGuiScale() == 2 && screen().width == 640 && hasButton("rules"));
            Minecraft.getInstance().setScreen(new TitleScreen());
            check("another screen gets the normal scale", window().getGuiScale() == normal() && screen().width == window().getGuiScaledWidth());
            openTab("rules");
        }));
        then(5, () -> player.kill());
        then(20, () -> {
            onClient(() -> {
                check("death gets the normal scale", !(screen() instanceof PlayerScreen) && window().getGuiScale() == normal());
                Minecraft.getInstance().player.respawn();
                Minecraft.getInstance().setScreen(null);
            });
        });
        then(20, this::stand);
    }

    // ---- durante il gioco

    private void planHud() {
        for (int[] size : SIZES) {
            then(5, () -> onClient(() -> Minecraft.getInstance().getWindow().setWindowed(size[0], size[1])));
            then(20, () -> {
                restore();
                record("hud_pieno_" + size[1]);
            });
            then(3, () -> {
                file("record", false);
                Reserve.VIGOR.spend(player, 40);
                Reserve.SPIRIT.spend(player, 50);
                use("kenbunshoku");
                use("busoshoku_koka");
                use("shiranui");
                file("choose", true);
            });
            then(8, () -> record("hud_scelta_" + size[1]));
            then(3, () -> {
                file("record", false);
                file("choose", false);
                use("kenbunshoku");
                use("busoshoku_koka");
            });
        }
        then(5, () -> {
            hudNanos = 0;
            hudFrames = 0;
        });
        then(60, () -> {
            double millis = hudNanos / 1e6 / Math.max(hudFrames, 1);
            check("the HUD costs %.3f ms a frame over %d frames".formatted(millis, hudFrames), hudFrames > 50 && millis < 0.2);
            // Due livelli insieme: un avviso solo.
            command("xp Dev1 " + (Experience.of(player).total() + 760));
        });
        then(20, () -> record("avviso_livello"));
        then(2, () -> file("record", false));
        then(55, () -> record("avviso_finito"));
        then(2, () -> {
            file("record", false);
            command("livello Dev1 45");
            command("haki risveglia conqueror Dev1");
        });
        then(85, () -> record("avviso_haki"));
        then(2, () -> {
            file("record", false);
            var moves = Stream.concat(Moves.of(player).stream(), Arrays.stream(DevilFruit.values()).flatMap(fruit -> fruit.moves().stream()));
            var missing = moves.map(Move::name).distinct().filter(name -> Minecraft.getInstance().getResourceManager()
                    .getResource(CrazyPiece.id("textures/gui/sprites/move/" + name + ".png")).isEmpty()).toList();
            check("every move has its icon " + missing, missing.isEmpty());
            command("haki dimentica Dev1");
            command("livello Dev1 18");
            command("haki risveglia observation Dev1");
            command("haki risveglia armament Dev1");
        });
        then(130, this::restore);
    }

    private void restore() {
        stand();
        for (String name : new String[]{"cooldowns", "vigor_full_at", "spirit_full_at"}) {
            player.removeData(NeoForgeRegistries.ATTACHMENT_TYPES.get(CrazyPiece.id(name)));
        }
    }

    private static double expected(int[] size) {
        int automatic = window().calculateScale(0, false);
        return Math.min(Math.max(Math.min(size[0] / 853, size[1] / 480), 2), automatic);
    }

    private void planPhotos() {
        then(1, () -> onClient(() -> openTab("rank")));
        then(8, () -> record("rank_civile"));
        then(2, () -> {
            file("record", false);
            onClient(() -> Minecraft.getInstance().setScreen(null));
            command("rango Dev1 rear_admiral");
            command("merito Dev1 1720");
            command("taglia Dev1 0");
            command("taglia Dev1 1500000000");
            resident = Resident.place(level, Job.MARINE_OFFICE, player.position().add(0, 0, 2), 180);
        });
        then(5, () -> onClient(() -> PacketDistributor.sendToServer(new Speak(resident.getId(), "duty/crazypiece:marines/patrol"))));
        then(5, () -> resident.discard());
        for (String language : new String[]{"it_it", "en_us"}) {
            then(1, () -> onClient(() -> {
                var minecraft = Minecraft.getInstance();
                minecraft.getLanguageManager().setSelected(language);
                minecraft.getLanguageManager().onResourceManagerReload(minecraft.getResourceManager());
            }));
            for (int[] size : SIZES) {
                then(5, () -> onClient(() -> {
                    Minecraft.getInstance().setScreen(null);
                    Minecraft.getInstance().getWindow().setWindowed(size[0], size[1]);
                }));
                for (String page : PAGES) {
                    then(page.equals(PAGES[0]) ? 20 : 2, () -> onClient(() -> openTab(page)));
                    // La sezione cambia colore in un attimo: si aspetta che abbia finito.
                    then(5, () -> record(page + "_" + size[1] + "_" + language.substring(0, 2)));
                    then(2, () -> file("record", false));
                }
            }
        }
        planResidents();
        planFactionPages();
        then(2, () -> onClient(() -> Minecraft.getInstance().setScreen(null)));
    }

    /** Le pagine che cambiano con chi sei: capitano, Drago Celeste, chi può sfidare e civile estratto. */
    private void planFactionPages() {
        page("crew", "capitano", () -> {
            command("fazione Dev1 pirates");
            player.getInventory().add(new ItemStack(Items.BLACK_BANNER));
            onClient(() -> PacketDistributor.sendToServer(new CrewRequest(CrewRequest.Kind.FOUND, player.getUUID(), "Il cappello di paglia")));
        });
        page("rank", "drago", () -> command("fazione Dev1 celestial_dragons"));
        FakePlayer[] holder = {null};
        page("rank", "sfida", () -> {
            holder[0] = rival("Rival", 4);
            command("livello Dev1 50");
            Factions.setRank(holder[0], Rank.FLEET_ADMIRAL);
            command("rango Dev1 admiral");
            command("merito Dev1 6000");
        });
        then(1, () -> {
            Factions.setRank(holder[0], Rank.RECRUIT);
            leave(holder[0]);
            command("livello Dev1 18");
            command("rango Dev1 rear_admiral");
            command("merito Dev1 1720");
        });
    }

    private void page(String page, String name, Runnable become) {
        then(2, () -> {
            onClient(() -> Minecraft.getInstance().setScreen(null));
            become.run();
        });
        for (int[] size : SIZES) {
            then(12, () -> onClient(() -> {
                Minecraft.getInstance().setScreen(null);
                Minecraft.getInstance().getWindow().setWindowed(size[0], size[1]);
            }));
            then(15, () -> onClient(() -> openTab(page)));
            then(6, () -> record(page + "_" + name + "_" + size[1]));
            then(2, () -> file("record", false));
        }
    }

    /** Un personaggio con le merci e uno senza. */
    private void planResidents() {
        for (Job job : new Job[]{Job.MERCHANT, Job.MARINE_OFFICE}) {
            then(2, () -> {
                onClient(() -> Minecraft.getInstance().setScreen(null));
                stand();
                resident = Resident.place(level, job, player.position().add(0, 0, 2), 180);
            });
            for (int[] size : SIZES) {
                then(8, () -> onClient(() -> {
                    Minecraft.getInstance().setScreen(null);
                    Minecraft.getInstance().getWindow().setWindowed(size[0], size[1]);
                }));
                then(15, () -> People.show(player, resident, true));
                then(6, () -> record("personaggio_" + job.getSerializedName() + "_" + size[1]));
                then(2, () -> file("record", false));
            }
            then(1, () -> resident.discard());
        }
    }

    // ---- mouse

    private void planPointer() {
        then(5, () -> onClient(() -> {
            openTab("moves");
            var list = panels().getFirst();
            var rows = buttons(list);
            var hidden = rows.stream().filter(row -> row.getY() > list.getBottom()).findFirst().orElseThrow();
            Component title = detail().getMessage();
            screen().mouseClicked(hidden.getX() + 5, hidden.getY() + 5, 0);
            check("a hidden button cannot be clicked", detail().getMessage().equals(title));
            int before = rows.getLast().getY();
            screen().mouseScrolled(list.getX() + 20, list.getY() + 40, 0, -50);
            check("the wheel scrolls to the last row", rows.getLast().getY() < before && rows.getLast().getBottom() <= list.getBottom());
            var last = rows.getLast();
            screen().mouseClicked(last.getX() + 5, last.getY() + 5, 0);
            screen().mouseReleased(last.getX() + 5, last.getY() + 5, 0);
            check("clicking a row chooses its move", detail().getMessage().equals(last.getMessage()));
        }));
        then(2, () -> onClient(() -> screen().keyPressed(GLFW.GLFW_KEY_3, 0, 0)));
        then(8, () -> {
            check("a number puts the move in that slot", QuickSlots.of(player).get(2).equals(Optional.of(move("entei"))));
            onClient(() -> {
                check("and chooses it", ClientMoves.chosenSlot() == 2);
                buttons(detail()).getFirst().onPress();
            });
        });
        then(8, () -> {
            check("the gold button takes it out", QuickSlots.of(player).get(2).isEmpty());
            onClient(() -> buttons(detail()).getFirst().onPress());
        });
        then(8, () -> check("and puts it in the first empty slot", QuickSlots.of(player).get(2).map(Move::name).equals(Optional.of("entei"))));
    }

    // ---- tastiera

    private void planKeyboard() {
        then(2, () -> onClient(() -> {
            openTab("overview");
            Minecraft.getInstance().setLastInputType(InputType.KEYBOARD_ARROW);
            press(GLFW.GLFW_KEY_E);
            check("E opens the next section", hasButton("moves"));
            press(GLFW.GLFW_KEY_Q);
            check("Q goes back", hasButton("stats"));
            press(GLFW.GLFW_KEY_Q);
            check("sections go around", hasButton("rules"));
            openTab("overview");
            var step = buttons(panels().getFirst()).getFirst();
            int top = step.getY();
            press(GLFW.GLFW_KEY_PAGE_DOWN);
            check("Page Down scrolls", step.getY() < top);
            press(GLFW.GLFW_KEY_PAGE_UP);
            check("Page Up goes back", step.getY() == top);
            openTab("bounty");
            var box = panels().getFirst().children().stream().filter(EditBox.class::isInstance).map(EditBox.class::cast).findFirst().orElseThrow();
            // Nella finestra piccola sta sotto il manifesto.
            screen().mouseScrolled(panels().getFirst().getX() + 20, panels().getFirst().getY() + 40, 0, -50);
            screen().mouseClicked(box.getX() + 2, box.getY() + 2, 0);
            box.setValue("");
            press(GLFW.GLFW_KEY_Q);
            press(GLFW.GLFW_KEY_1);
            screen().charTyped('q', 0);
            check("writing an epithet does not leave the page", hasButton("bounty") && box.getValue().equals("q"));
            openTab("moves");
            Component title = detail().getMessage();
            for (int i = 0; i < 30 && detail().getMessage().equals(title); i++) press(GLFW.GLFW_KEY_TAB);
            check("the keyboard reaches the rows and the detail follows", !detail().getMessage().equals(title));
            screen().onClose();
            Minecraft.getInstance().setScreen(new PlayerScreen(new KeyMapping("crazypiece_dev.unused2", -1, "crazypiece_dev")));
            check("it opens again on the same page", hasButton("moves") && panels().size() == 2);
        }));
    }

    private static void press(int key) {
        screen().keyPressed(key, 0, 0);
        screen().keyReleased(key, 0, 0);
    }

    // ---- TP

    private void planHold() {
        then(2, () -> onClient(() -> {
            openTab("stats");
            screen().children().stream().filter(child -> child instanceof AbstractButton button && button.getMessage().getString().equals("x10"))
                    .map(AbstractButton.class::cast).findFirst().orElseThrow().onPress();
            marker = StatPoints.free(Minecraft.getInstance().player);
            var plus = buttons(panels().getFirst()).getFirst();
            panels().getFirst().setFocused(plus);
            screen().setFocused(panels().getFirst());
            screen().keyPressed(GLFW.GLFW_KEY_ENTER, 0, 0);
        }));
        then(4, () -> {
            check("x10 waits while the key is held", StatPoints.free(player) == marker);
            record("tieni_premuto");
        });
        then(1, () -> onClient(() -> screen().keyReleased(GLFW.GLFW_KEY_ENTER, 0, 0)));
        then(25, () -> {
            file("record", false);
            check("letting go too soon spends nothing: " + StatPoints.free(player), StatPoints.free(player) == marker);
            onClient(() -> screen().keyPressed(GLFW.GLFW_KEY_ENTER, 0, 0));
        });
        then(25, () -> {
            check("holding spends them: " + marker + " to " + StatPoints.free(player), StatPoints.free(player) == Math.max(marker - 10, 0));
            onClient(() -> screen().keyReleased(GLFW.GLFW_KEY_ENTER, 0, 0));
        });
    }

    /** L'uscita dal mondo con la schermata aperta: il server si ferma, quindi il resto lo fa il client. */
    private void planLeaving() {
        then(5, () -> onClient(() -> {
            var minecraft = Minecraft.getInstance();
            openTab("haki");
            minecraft.level.disconnect();
            minecraft.disconnect(new TitleScreen());
            check("leaving the world gets the normal scale", window().getGuiScale() == normal());
            finish();
        }));
        then(200, () -> {});
    }

    @Override
    void planSecondRun() {
        // Dal primo istante: rientrare non deve mostrare avvisi.
        record("rientro");
        then(0, () -> file("record", false));
        then(1, () -> onClient(() -> {
            Minecraft.getInstance().setScreen(new PlayerScreen(new KeyMapping("crazypiece_dev.unused3", -1, "crazypiece_dev")));
            check("a new game opens on the first page", hasButton("stats") && panels().stream()
                    .anyMatch(panel -> panel.getMessage().equals(Component.translatable("screen.crazypiece.overview.next"))));
            screen().onClose();
        }));
        then(5, () -> {
            DevilFruit.removeFrom(player);
            command("haki dimentica Dev1");
            command("livello Dev1 1");
        });
        for (String page : new String[]{"overview", "fruit", "moves", "haki"}) {
            then(5, () -> onClient(() -> openTab(page)));
            then(12, () -> record("nuovo_" + page));
            then(2, () -> file("record", false));
        }
        then(5, () -> onClient(() -> Minecraft.getInstance().setScreen(null)));
        then(5, this::finish);
    }

    // ---- aiuti

    private static Window window() {
        return Minecraft.getInstance().getWindow();
    }

    private static double normal() {
        return window().calculateScale(Minecraft.getInstance().options.guiScale().get(), Minecraft.getInstance().isEnforceUnicode());
    }

    private static Screen screen() {
        return Minecraft.getInstance().screen;
    }

    /** Le pagine della sezione aperta hanno ognuna il suo pulsante. */
    private static boolean hasButton(String page) {
        var title = Component.translatable("screen.crazypiece.page." + page);
        return screen().children().stream().anyMatch(child -> child instanceof AbstractButton button && button.getMessage().equals(title));
    }

    static List<AbstractContainerWidget> panels() {
        return screen().children().stream().filter(AbstractContainerWidget.class::isInstance).map(AbstractContainerWidget.class::cast).toList();
    }

    private static AbstractContainerWidget detail() {
        return panels().get(1);
    }

    static List<AbstractButton> buttons(AbstractContainerWidget panel) {
        return panel.children().stream().filter(AbstractButton.class::isInstance).map(AbstractButton.class::cast).toList();
    }

    private static void spend(Stat stat, int points) {
        PacketDistributor.sendToServer(new SpendPoints(stat, points));
    }
}
