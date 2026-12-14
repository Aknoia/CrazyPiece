package com.aknoia.crazypiece.client.hud;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.client.gui.GuiDraw;
import com.aknoia.crazypiece.client.gui.UiColors;
import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.ability.AbilityView;
import com.aknoia.crazypiece.integration.minepiece.MinePieceAbilities;
import com.aknoia.crazypiece.integration.minepiece.MinePieceAbilityProvider;
import com.aknoia.crazypiece.integration.mmnm.AbilityEntry;
import com.aknoia.crazypiece.integration.mmnm.AbilityInfo;
import com.aknoia.crazypiece.integration.mmnm.MmnmAbilities;
import com.aknoia.crazypiece.integration.tpp.TPPAbilityProvider;
import com.aknoia.crazypiece.network.ModNetwork;
import com.aknoia.crazypiece.network.packets.PacketBattleMode;
import com.aknoia.crazypiece.network.packets.PacketRequestTechniques;
import com.aknoia.crazypiece.network.packets.PacketSetHotbarSlot;
import com.aknoia.crazypiece.registry.AbilityRegistry;
import com.aknoia.crazypiece.stats.PlayerStats;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Client-side state and HUD rendering of the unified ability bar ("battle mode").
 * <p>
 * Holds the abilities assigned to each slot, the selected slot and whether the bar is
 * active. While active, the bar replaces the vanilla hotbar on screen.
 * <p>
 * The slots are saved on the server ({@link PlayerStats}): every change is sent with
 * {@link PacketSetHotbarSlot}, and on login {@link #loadSaved} receives the saved ids. The
 * display data is rebuilt from the abilities the player has unlocked; since MMNM may sync them
 * a little after login, unresolved slots are retried once per second for a while.
 */
public class AbilityHotbarOverlay {
    public static final int SLOTS = PlayerStats.HOTBAR_SLOTS;
    private static final int SLOT_SIZE = 20;
    private static final int GAP = 2;
    private static final int BOTTOM_MARGIN = 2;
    private static final int ICON_INSET = 2;
    private static final int ICON_SIZE = 16;

    private static final int COLOR_SLOT_BACKGROUND = 0xAA000000;
    private static final int COLOR_BORDER_SELECTED = 0xFFFFFFFF;
    private static final int COLOR_BORDER = 0xFF555555;
    private static final int COLOR_SLOT_NUMBER = 0xFFFFFF;
    private static final int COLOR_COOLDOWN_SHADE = 0xB0000000;
    private static final int COLOR_COOLDOWN_TEXT = 0xFFFF5555;
    private static final float TICKS_PER_SECOND = 20.0f;

    private static final int ENERGY_MARGIN = 6;
    private static final int ENERGY_MIN_WIDTH = 54;
    private static final int ENERGY_BAR_HEIGHT = 2;
    private static final int COLOR_ENERGY_LABEL = 0xFFAAAAAA;
    private static final int COLOR_ENERGY_TEXT = 0xFFFFFFFF;
    private static final int COLOR_ENERGY_BAR = 0xFF3FC3F2;
    private static final int COLOR_COLA_BAR = 0xFFC0703A;
    /** Gap between the cola counter and the energy below it. */
    private static final int COUNTER_GAP = 4;

    private static final String OVERLAY_ID = "ability_hotbar";

    /** How often unresolved saved slots are looked up again, and for how many attempts. */
    private static final int RESOLVE_INTERVAL_TICKS = 20;
    private static final int RESOLVE_ATTEMPTS = 30;

    private static final AbilityView[] HOTBAR = new AbilityView[SLOTS];
    /** Saved ability id of each slot ("" if empty); a slot may have an id but no display data yet. */
    private static final String[] SAVED_IDS = new String[SLOTS];
    private static int resolveAttemptsLeft = 0;
    private static int resolveTimer = 0;
    /** Item held when the MinePiece techniques were last requested; null if not requested yet. */
    private static Item techniquesRequestedWith = null;
    private static boolean active = false;
    private static int selected = 0;

    static {
        Arrays.fill(SAVED_IDS, "");
    }

    public static boolean isActive() { return active; }

    /** Turns the bar on or off and tells the server, which lets the player guard while it is on. */
    public static void toggle() {
        active = !active;
        ModNetwork.sendToServer(new PacketBattleMode(active));
    }

    public static int getSelected() { return selected; }
    public static void setSelected(int slot) { selected = Math.floorMod(slot, SLOTS); }

    public static AbilityView getSlot(int slot) {
        return (slot >= 0 && slot < SLOTS) ? HOTBAR[slot] : null;
    }

    /** Assigns an ability to a slot and saves it on the server. */
    public static void setSlot(int slot, AbilityView entry) {
        if (slot < 0 || slot >= SLOTS) return;
        HOTBAR[slot] = entry;
        SAVED_IDS[slot] = entry == null ? "" : entry.id();
        ModNetwork.sendToServer(new PacketSetHotbarSlot(slot, SAVED_IDS[slot]));
    }

    /** Empties a slot and saves it on the server. */
    public static void clearSlot(int slot) {
        setSlot(slot, null);
    }

    /** Replaces every slot with the ids saved on the server (sent on login). */
    public static void loadSaved(String[] abilityIds) {
        for (int i = 0; i < SLOTS; i++) {
            HOTBAR[i] = null;
            SAVED_IDS[i] = i < abilityIds.length && abilityIds[i] != null ? abilityIds[i] : "";
        }
        resolveAttemptsLeft = RESOLVE_ATTEMPTS;
        resolveTimer = 0;
        techniquesRequestedWith = null;
    }

    /** Fills the slots that have a saved id but no display data from an already built list. */
    public static void resolveFrom(List<AbilityView> unlocked) {
        for (int i = 0; i < SLOTS; i++) {
            if (HOTBAR[i] != null || SAVED_IDS[i].isEmpty()) continue;
            for (AbilityView info : unlocked) {
                if (info.id().equals(SAVED_IDS[i])) {
                    HOTBAR[i] = info;
                    break;
                }
            }
        }
    }

    private static boolean hasUnresolvedSlots() {
        for (int i = 0; i < SLOTS; i++) {
            if (HOTBAR[i] == null && !SAVED_IDS[i].isEmpty()) return true;
        }
        return false;
    }

    /** Builds the display data only for the unlocked abilities that are saved in a slot. */
    public static void resolveSavedSlots(Player player) {
    	Set<String> saved = new HashSet<>(Arrays.asList(SAVED_IDS));

        AbilityRegistry.refresh(player);
        List<AbilityView> found = AbilityRegistry.getUnlocked().stream()
                .filter(v -> saved.contains(v.id()) || saved.contains(v.rawId()))
                .toList();

        resolveFrom(found);
    }

    /**
     * Asks the server for the MinePiece techniques while a saved one has no display data. Which
     * ones are usable depends on the held weapon, so it asks again only when that changes.
     */
    private static void requestMissingTechniques(Player player) {
        if (!Mods.isLoaded(Mods.MINE_PIECE) || player.tickCount % RESOLVE_INTERVAL_TICKS != 0) return;
        Item held = player.getMainHandItem().getItem();
        if (held == techniquesRequestedWith) return;
        for (int i = 0; i < SLOTS; i++) {
            if (HOTBAR[i] == null && SAVED_IDS[i].startsWith(MinePieceAbilityProvider.SOURCE + ":")) {
                techniquesRequestedWith = held;
                ModNetwork.sendToServer(new PacketRequestTechniques());
                return;
            }
        }
    }

    /** Forgets the slots of the server being left (they belong to that server's save). */
    private static void reset() {
        Arrays.fill(HOTBAR, null);
        Arrays.fill(SAVED_IDS, "");
        resolveAttemptsLeft = 0;
        active = false;
        selected = 0;
        ClientCooldowns.clear();
        MinePieceAbilityProvider.setTechniques(List.of());
        techniquesRequestedWith = null;
    }

    public static void render(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
        if (!active) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui) return;

        int total = SLOTS * SLOT_SIZE + (SLOTS - 1) * GAP;
        int x0 = (width - total) / 2;
        int y = height - SLOT_SIZE - BOTTOM_MARGIN;
        boolean mmnmLoaded = Mods.isLoaded(Mods.MINE_MINE_NO_MI);
        boolean minePieceLoaded = Mods.isLoaded(Mods.MINE_PIECE);

        for (int i = 0; i < SLOTS; i++) {
            int x = x0 + i * (SLOT_SIZE + GAP);
            boolean sel = (i == selected);

            g.fill(x, y, x + SLOT_SIZE, y + SLOT_SIZE, COLOR_SLOT_BACKGROUND);
            int c = sel ? COLOR_BORDER_SELECTED : COLOR_BORDER;
            g.fill(x, y, x + SLOT_SIZE, y + 1, c);
            g.fill(x, y + SLOT_SIZE - 1, x + SLOT_SIZE, y + SLOT_SIZE, c);
            g.fill(x, y, x + 1, y + SLOT_SIZE, c);
            g.fill(x + SLOT_SIZE - 1, y, x + SLOT_SIZE, y + SLOT_SIZE, c);

            AbilityView entry = HOTBAR[i];
            if (entry != null && entry.icon() != null) {
                g.blit(entry.icon().texture(), x + ICON_INSET, y + ICON_INSET, 0, 0,
                        ICON_SIZE, ICON_SIZE, ICON_SIZE, ICON_SIZE);
            }

            // Slot number as shown on the keyboard: 1..9, then 0
            g.drawString(mc.font, String.valueOf((i + 1) % 10), x + ICON_INSET, y + ICON_INSET, COLOR_SLOT_NUMBER, true);

            if (entry != null && mc.player != null) {
                float cooldown = 0.0f;
                if (TPPAbilityProvider.SOURCE.equals(entry.source())) {
                    cooldown = ClientCooldowns.getRemainingTicks(entry.id(), partialTick);
                } else if (MinePieceAbilityProvider.SOURCE.equals(entry.source())) {
                    if (minePieceLoaded) cooldown = MinePieceAbilities.getCooldownTicks(mc.player, entry.id());
                } else if (mmnmLoaded) {
                    cooldown = MmnmAbilities.getCooldownTicks(mc.player, entry.rawId());
                }
                if (entry.icon() == null && cooldown <= 0.0f) {
                    g.drawCenteredString(mc.font, GuiDraw.initials(entry.name().getString()), x + SLOT_SIZE / 2 + 1,
                            y + SLOT_SIZE - mc.font.lineHeight - 1, UiColors.ABILITY_INITIALS);
                }
                renderCooldown(g, mc, cooldown, x, y);
            }
        }

        if (minePieceLoaded && mc.player != null) {
            MinePieceAbilities.Energy energy = MinePieceAbilities.getEnergy(mc.player);
            if (energy != null) {
                renderCounter(g, mc, Component.translatable("gui.crazypiece.ability_hotbar.minepiece.energy"),
                        energy.current(), energy.max(), COLOR_ENERGY_BAR, x0 + total + ENERGY_MARGIN, y, width);
            }
        }
        // Mine Mine no Mi's cola, only for Cyborgs, above the energy
        int[] cola = mmnmLoaded && mc.player != null ? MmnmAbilities.getCola(mc.player) : null;
        if (cola != null) {
            renderCounter(g, mc, Component.translatable("gui.crazypiece.ability_hotbar.mmnm.cola"),
                    cola[0], cola[1], COLOR_COLA_BAR, x0 + total + ENERGY_MARGIN, y - SLOT_SIZE - COUNTER_GAP, width);
        }
    }

    /** A label, "current/max" and a thin bar, to the right of the hotbar (MinePiece draws its own HUD on the left). */
    private static void renderCounter(GuiGraphics g, Minecraft mc, Component label, long current, long max, int barColor,
            int x, int y, int screenWidth) {
        String value = current + "/" + max;
        int w = Math.max(ENERGY_MIN_WIDTH, Math.max(mc.font.width(label), mc.font.width(value)));
        int left = Math.min(x, screenWidth - w - BOTTOM_MARGIN);   // always inside narrow windows

        g.drawString(mc.font, label, left, y, COLOR_ENERGY_LABEL, true);
        g.drawString(mc.font, value, left, y + mc.font.lineHeight, COLOR_ENERGY_TEXT, true);

        int barTop = y + SLOT_SIZE - ENERGY_BAR_HEIGHT;
        g.fill(left, barTop, left + w, barTop + ENERGY_BAR_HEIGHT, COLOR_SLOT_BACKGROUND);
        if (max > 0) {
            int filled = (int) (w * Mth.clamp(current / (double) max, 0.0, 1.0));
            g.fill(left, barTop, left + filled, barTop + ENERGY_BAR_HEIGHT, barColor);
        }
    }

    /** Darkens the slot and draws the remaining seconds while the ability is on cooldown. */
    private static void renderCooldown(GuiGraphics g, Minecraft mc, float cooldownTicks, int x, int y) {
        if (cooldownTicks <= 0.0f) return;

        g.fill(x + 1, y + 1, x + SLOT_SIZE - 1, y + SLOT_SIZE - 1, COLOR_COOLDOWN_SHADE);
        String seconds = String.valueOf((int) Math.ceil(cooldownTicks / TICKS_PER_SECOND));
        g.drawCenteredString(mc.font, seconds, x + SLOT_SIZE / 2,
                y + (SLOT_SIZE - mc.font.lineHeight) / 2 + 1, COLOR_COOLDOWN_TEXT);
    }

    /** Mod bus listener that registers the ability bar overlay. */
    @Mod.EventBusSubscriber(modid = CrazyPiece.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ModBusEvents {
        @SubscribeEvent
        public static void onRegisterOverlays(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll(OVERLAY_ID, AbilityHotbarOverlay::render);
        }
    }

    /**
     * Forge bus listener that hides the vanilla hotbar while the ability bar is active, resolves
     * the saved slots and clears them when leaving the server.
     */
    @Mod.EventBusSubscriber(modid = CrazyPiece.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static class ForgeBusEvents {
        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Player player = Minecraft.getInstance().player;
            if (player != null) requestMissingTechniques(player);

            if (resolveAttemptsLeft <= 0) return;
            if (++resolveTimer < RESOLVE_INTERVAL_TICKS) return;
            resolveTimer = 0;

            // Every provider checks its own mod: TPP slots are resolved also without Mine Mine no Mi
            if (player == null) return;
            if (!hasUnresolvedSlots()) {
                resolveAttemptsLeft = 0;
                return;
            }
            resolveAttemptsLeft--;
            resolveSavedSlots(player);
        }

        @SubscribeEvent
        public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
            reset();
        }

        /** Respawn resets the cooldowns; on a dimension change the server sends them again. */
        @SubscribeEvent
        public static void onClone(ClientPlayerNetworkEvent.Clone event) {
            ClientCooldowns.clear();
        }

        @SubscribeEvent
        public static void onOverlayPre(RenderGuiOverlayEvent.Pre event) {
            if (!active) return;
            if (event.getOverlay().id().equals(VanillaGuiOverlay.HOTBAR.id())) {
                event.setCanceled(true);
            }
        }
    }
}
