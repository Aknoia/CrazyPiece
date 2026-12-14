package com.aknoia.crazypiece.client.screens;

import com.aknoia.crazypiece.client.gui.GuiScaleFit;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.aknoia.crazypiece.client.gui.ClientNumberFormat;
import com.aknoia.crazypiece.client.gui.GuiDraw;
import com.aknoia.crazypiece.client.gui.HitBox;
import com.aknoia.crazypiece.client.gui.ScrollPanel;
import com.aknoia.crazypiece.client.gui.UiColors;
import com.aknoia.crazypiece.client.gui.UiSounds;
import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.network.ModNetwork;
import com.aknoia.crazypiece.network.packets.PacketRequestHaki;
import com.aknoia.crazypiece.stats.haki.HakiProgress;
import com.aknoia.crazypiece.stats.haki.HakiRequirement;
import com.aknoia.crazypiece.stats.haki.HakiStep;
import com.aknoia.crazypiece.stats.haki.HakiType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Haki progression screen: a card for each {@link HakiType} with level and exp bar on the left, and on
 * the right the details of the selected one (what the next steps need, how its exp is gained). The values
 * are asked to the server, again every second while it is open. Reachable from the Haki tab of
 * {@link StatsScreen}.
 */
public class HakiScreen extends Screen {
    /** Smallest size, in GUI pixels, the screen needs: below it the GUI scale is lowered (see {@link GuiScaleFit}). */
    private static final int MIN_FIT_WIDTH = 440;
    private static final int MIN_FIT_HEIGHT = 270;


    private static final int MAX_WIDTH = 420;
    private static final int MAX_HEIGHT = 250;
    private static final int SCREEN_MARGIN = 4;
    private static final int HEADER_H = 36;
    private static final int PADDING = 8;
    private static final int GAP = 6;

    // Cards
    private static final int MIN_CARD_W = 130;
    private static final int MAX_CARD_W = 160;
    private static final int CARD_PADDING = 6;
    private static final int ICON_BOX = 24;
    private static final int ICON_SIZE = 18;
    private static final int ACCENT_W = 2;
    private static final int BAR_H = 6;

    private static final int BACK_W = 82;
    private static final int BACK_H = 18;

    private static final int REFRESH_TICKS = 20;
    private static final int MINE_PIECE_MAX_LEVEL = 10;
    /** Up to two decimals: in Mine Mine no Mi a hit gives a small fraction of a point. */
    private static final DecimalFormat EXP_FORMAT =
            new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.ROOT));

    /** Last values sent by the server; null until the first answer. */
    private List<HakiProgress> progress = null;
    private HakiType selected = HakiType.OBSERVATION;
    private final ScrollPanel details = new ScrollPanel();
    private int ticks = 0;

    public HakiScreen() {
        super(Component.translatable("gui.crazypiece.haki.title"));
    }

    // ------------------------------------------------------------------
    // Layout
    // ------------------------------------------------------------------

    private HitBox frame() {
        int w = Math.min(MAX_WIDTH, this.width - 2 * SCREEN_MARGIN);
        int h = Math.min(MAX_HEIGHT, this.height - 2 * SCREEN_MARGIN);
        return new HitBox((this.width - w) / 2, (this.height - h) / 2, w, h);
    }

    private HitBox backButton() {
        HitBox f = frame();
        return new HitBox(f.right() - PADDING - BACK_W, f.y() + (HEADER_H - BACK_H) / 2, BACK_W, BACK_H);
    }

    private HitBox card(int index) {
        HitBox f = frame();
        int top = f.y() + HEADER_H + PADDING;
        int count = HakiType.values().length;
        int h = (f.bottom() - PADDING - top - (count - 1) * GAP) / count;
        int w = Mth.clamp(f.w() * 2 / 5, MIN_CARD_W, MAX_CARD_W);
        return new HitBox(f.x() + PADDING, top + index * (h + GAP), w, h);
    }

    private HitBox detailsBox() {
        HitBox f = frame();
        HitBox first = card(0);
        int x = first.right() + GAP;
        return new HitBox(x, first.y(), f.right() - PADDING - x, f.bottom() - PADDING - first.y());
    }

    /** The selected entry; call it only when there is at least one. */
    private HakiProgress selectedProgress() {
        for (HakiProgress entry : progress) {
            if (entry.type() == selected) return entry;
        }
        return progress.get(0);
    }

    // ------------------------------------------------------------------
    // Input and data
    // ------------------------------------------------------------------

    @Override
    public void tick() {
        if (ticks++ % REFRESH_TICKS == 0) ModNetwork.sendToServer(new PacketRequestHaki());
    }

    public void setProgress(List<HakiProgress> progress) {
        this.progress = progress;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            if (backButton().contains(mouseX, mouseY)) {
                UiSounds.click();
                Minecraft.getInstance().setScreen(new StatsScreen());
                return true;
            }
            for (int i = 0; progress != null && i < progress.size(); i++) {
                if (card(i).contains(mouseX, mouseY)) {
                    UiSounds.click();
                    selected = progress.get(i).type();
                    details.reset();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        return details.mouseScrolled(detailsBox(), mouseX, mouseY, delta) || super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    // ------------------------------------------------------------------
    // Rendering
    // ------------------------------------------------------------------

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float pt) {
        this.renderBackground(g);

        HitBox f = frame();
        GuiDraw.drawFrame(g, f.x(), f.y(), f.w(), f.h());
        GuiDraw.drawBrandHeader(g, this.font, f.x(), f.y(), f.w(), HEADER_H,
                Component.translatable("gui.crazypiece.haki.title"), Component.translatable("gui.crazypiece.haki.hint"));
        HitBox back = backButton();
        GuiDraw.drawButton(g, this.font, back, Component.translatable("gui.crazypiece.haki.back"),
                back.contains(mouseX, mouseY));

        if (progress != null && progress.isEmpty()) {
            g.drawCenteredString(this.font, Component.translatable("gui.crazypiece.haki.no_mods"),
                    f.x() + f.w() / 2, f.y() + f.h() / 2, UiColors.TEXT_MUTED);
        } else if (progress != null) {
            HakiProgress current = selectedProgress();
            for (int i = 0; i < progress.size(); i++) {
                HitBox box = card(i);
                renderCard(g, progress.get(i), box, progress.get(i) == current, box.contains(mouseX, mouseY));
            }
            renderDetails(g, current);
        }
        super.render(g, mouseX, mouseY, pt);
    }

    /** Icon, name and level on top; exp bar with its numbers below. */
    private void renderCard(GuiGraphics g, HakiProgress entry, HitBox b, boolean isSelected, boolean hovered) {
        int accent = accent(entry.type());
        int fill = isSelected ? UiColors.TAB_BG_ACTIVE : hovered ? UiColors.CARD_BG_HOVER : UiColors.CARD_BG;
        GuiDraw.box(g, b, fill, isSelected ? accent : UiColors.CARD_BORDER);
        g.fill(b.x() + 1, b.y() + 1, b.x() + 1 + ACCENT_W, b.bottom() - 1, accent);

        int iconX = b.x() + CARD_PADDING + ACCENT_W;
        int iconY = b.y() + CARD_PADDING;
        GuiDraw.box(g, iconX, iconY, ICON_BOX, ICON_BOX, UiColors.ICON_BOX_BG, UiColors.CARD_BORDER);
        String name = Component.translatable(entry.type().translationKey()).getString();
        if (Mods.isLoaded(Mods.MINE_PIECE)) {
            int inset = (ICON_BOX - ICON_SIZE) / 2;
            GuiDraw.drawIcon(g, icon(entry.type()), iconX + inset, iconY + inset, ICON_SIZE);
        } else {
            GuiDraw.drawInitials(g, this.font, name, iconX + ICON_BOX / 2, iconY + ICON_BOX / 2, 1);
        }

        int textX = iconX + ICON_BOX + CARD_PADDING;
        int rightX = b.right() - CARD_PADDING;
        g.drawString(this.font, GuiDraw.fit(this.font, name, rightX - textX), textX, iconY + 3, UiColors.TEXT);
        g.drawString(this.font, GuiDraw.fit(this.font, rankText(entry).getString(), rightX - textX),
                textX, iconY + 14, entry.unlocked() ? accent : UiColors.TEXT_DISABLED);

        if (entry.maxExp() <= 0) return;
        int barY = iconY + ICON_BOX + 5;
        boolean maxed = isMaxed(entry);
        double ratio = maxed ? 1.0 : Mth.clamp((double) entry.exp() / entry.maxExp(), 0.0, 1.0);
        GuiDraw.drawBar(g, iconX, barY, rightX - iconX, BAR_H, ratio, accent);
        int numbersY = barY + BAR_H + 3;
        if (maxed) {
            g.drawString(this.font, Component.translatable("gui.crazypiece.haki.max"), iconX, numbersY, accent);
            return;
        }
        g.drawString(this.font, Component.translatable("gui.crazypiece.haki.exp",
                EXP_FORMAT.format(entry.exp()), EXP_FORMAT.format(entry.maxExp())), iconX, numbersY, UiColors.TEXT_MUTED);
        GuiDraw.drawRightAligned(g, this.font, (int) (100.0 * ratio) + "%", rightX, numbersY, UiColors.TEXT_BODY);
    }

    /** The next steps of the selected Haki and how its exp is gained. */
    private void renderDetails(GuiGraphics g, HakiProgress entry) {
        details.begin(g, this.font, detailsBox(), Component.translatable(entry.type().translationKey()));
        for (HakiStep step : entry.steps()) {
            renderStep(entry, step);
            details.gap();
        }
        List<Component> sources = expSources(entry);
        if (!sources.isEmpty()) {
            details.sectionTitle(Component.translatable("gui.crazypiece.haki.sources"));
            for (Component source : sources) {
                details.bullet(source, accent(entry.type()), UiColors.TEXT_BODY);
            }
        }
        details.end();
    }

    /** Title and requirements of a step, or just that it is unlocked. */
    private void renderStep(HakiProgress entry, HakiStep step) {
        Component title = Component.translatable("gui.crazypiece.haki.step." + step.key(), entry.rank() + 1);
        if (step.isReached()) {
            details.sectionTitle(title, Component.translatable("gui.crazypiece.haki.unlocked"), UiColors.UNLOCKED);
            return;
        }
        details.sectionTitle(title);
        for (HakiRequirement requirement : step.requirements()) {
            boolean met = requirement.isMet();
            details.bullet(Component.translatable("gui.crazypiece.haki.requirement." + requirement.key(),
                            ClientNumberFormat.grouped((long) requirement.current()),
                            ClientNumberFormat.grouped((long) requirement.needed())),
                    met ? UiColors.UNLOCKED : UiColors.LOCKED_BORDER, met ? UiColors.UNLOCKED : UiColors.TEXT_BODY);
            if (requirement.hasProgress() && !met) {
                details.bulletBar(requirement.current() / requirement.needed(), accent(entry.type()));
            }
        }
    }

    /** What raises the exp in MinePiece and Void Century, for a Haki that has exp and is not at the top. */
    private static List<Component> expSources(HakiProgress entry) {
        List<Component> sources = new ArrayList<>();
        if (!entry.modId().equals(Mods.MINE_PIECE) || entry.maxExp() <= 0 || isMaxed(entry)) return sources;
        String prefix = "gui.crazypiece.haki.source." + entry.type().name().toLowerCase(Locale.ROOT) + ".";
        sources.add(Component.translatable(prefix + "main"));
        sources.add(Component.translatable(prefix + "extra"));
        if (Mods.isLoaded(Mods.VOID_CENTURY)) sources.add(Component.translatable(prefix + "master"));
        return sources;
    }

    private static boolean isMaxed(HakiProgress entry) {
        return entry.modId().equals(Mods.MINE_PIECE) && entry.rank() >= MINE_PIECE_MAX_LEVEL;
    }

    private static int accent(HakiType type) {
        return switch (type) {
            case OBSERVATION -> 0xFF4FB7E8; // light blue
            case ARMAMENT -> 0xFFA3AEBB;    // steel
            case CONQUEROR -> 0xFFE0564F;   // red
        };
    }

    /** MinePiece's own icon of the Haki: check that the mod is loaded first. */
    private static ResourceLocation icon(HakiType type) {
        String name = switch (type) {
            case OBSERVATION -> "observation_haki";
            case ARMAMENT -> "armament_haki";
            case CONQUEROR -> "sovereign_haki";
        };
        return ResourceLocation.fromNamespaceAndPath(Mods.MINE_PIECE, "textures/mob_effect/" + name + ".png");
    }

    private static Component rankText(HakiProgress entry) {
        if (entry.rank() == HakiProgress.NO_RANK) {
            return Component.translatable(entry.unlocked()
                    ? "gui.crazypiece.haki.unlocked" : "gui.crazypiece.haki.locked");
        }
        return entry.modId().equals(Mods.MINE_MINE_NO_MI)
                ? Component.translatable("gui.crazypiece.haki.mmnm_rank." + entry.rank())
                : Component.translatable("gui.crazypiece.haki.level", entry.rank(), MINE_PIECE_MAX_LEVEL);
    }

    @Override
    protected void init() {
        GuiScaleFit.fit(this, MIN_FIT_WIDTH, MIN_FIT_HEIGHT);
        super.init();
    }

    @Override
    public void removed() {
        super.removed();
        GuiScaleFit.restore();
    }
}
