package com.aknoia.crazypiece.client.screens.skilltree;

import com.aknoia.crazypiece.client.gui.GuiDraw;
import com.aknoia.crazypiece.client.gui.HitBox;
import com.aknoia.crazypiece.client.gui.UiColors;
import com.aknoia.crazypiece.client.gui.UiSounds;
import com.aknoia.crazypiece.skilltree.SkillNode;
import com.aknoia.crazypiece.skilltree.SkillTreeDef;
import com.aknoia.crazypiece.skilltree.SkillTreeEnums.AbilityStatus;
import com.aknoia.crazypiece.skilltree.StatEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Player;

import java.util.List;

/**
 * Side panel describing the selected skill node: icon, description, requirement chips,
 * stats and the unlock button.
 */
public class NodeInspector {
    private static final String LANG = "gui.crazypiece.skill_tree.inspector.";

    private static final int PADDING = 12;
    private static final int BIG_ICON_BOX = 44;
    private static final int BIG_ICON = 32;
    private static final int LINE_H = 10;
    private static final int STAT_LINE_H = 11;
    private static final int CHIP_MIN_H = 12;
    private static final int CHIP_PADDING = 12;
    private static final int CHIP_GAP = 4;
    private static final int CHIP_ROW_GAP = 2;
    /** Space kept free at the bottom for the cost block and unlock button. */
    private static final int BOTTOM_BLOCK_H = 54;
    private static final int UNLOCK_BUTTON_H = 24;
    /** How long to wait for the server to confirm an unlock (2 seconds). */
    private static final int PENDING_UNLOCK_TIMEOUT_TICKS = 40;

    // Colors used only by the inspector
    private static final int PILL_UNLOCKED_BG = 0xFF1D3027;
    private static final int PILL_UNLOCKED_BORDER = 0xFF435149;
    private static final int PILL_UNLOCKED_TEXT = 0xFF9BE0AD;
    private static final int PILL_LOCKED_BG = 0xFF1F262A;
    private static final int PILL_LOCKED_BORDER = 0xFF394348;
    private static final int PILL_LOCKED_TEXT = 0xFFAAB1B3;
    private static final int CATEGORY_TEXT = UiColors.TEXT_SECONDARY;
    private static final int CHIP_OK_BG = 0xFF16251E;
    private static final int CHIP_OK_BORDER = 0xFF41634C;
    private static final int CHIP_OK_TEXT = 0xFFA9DFB8;
    private static final int LABEL_TEXT = 0xFF8E999B;
    private static final int STAT_LABEL = 0xFFA1ACAB;
    private static final int STAT_VALUE = 0xFFEEE7D6;
    private static final int UNLOCK_BG_UNLOCKED = 0xFF1D262C;
    private static final int UNLOCK_BG_READY = 0xFF816B3B;
    private static final int UNLOCK_BG_READY_HOVER = 0xFF9C8247;
    private static final int UNLOCK_BORDER_UNLOCKED = 0xFF384348;
    private static final int UNLOCK_BORDER_READY = 0xFFA78949;
    private static final int UNLOCK_TEXT_UNLOCKED = 0xFF7D8A8E;
    private static final int UNLOCK_TEXT_READY = 0xFFFFF2CF;

    private final SkillTreeState state;
    private HitBox unlockHit;

    public NodeInspector(SkillTreeState state) {
        this.state = state;
    }

    public void render(GuiGraphics g, int mouseX, int mouseY, int x, int y, int w, int h) {
        Font font = state.font;
        GuiDraw.drawInspectorFrame(g, font, x, y, w, h, Component.translatable(LANG + "title"));

        SkillTreeDef current = state.currentTree();
        SkillNode node = current.findNode(state.selectedNodeId);
        if (node == null && !current.nodes.isEmpty()) node = current.nodes.get(0);

        if (node == null) {
            g.drawCenteredString(font, Component.translatable(LANG + "no_node"), x + w / 2, y + h / 2, UiColors.TEXT_MUTED);
            return;
        }

        // Status pill
        boolean unlocked = node.status == AbilityStatus.UNLOCKED;
        boolean available = node.status == AbilityStatus.AVAILABLE;
        String pillText = I18n.get(unlocked ? "gui.crazypiece.skill_tree.status.unlocked"
                : available ? "gui.crazypiece.skill_tree.status.available" : "gui.crazypiece.skill_tree.status.locked");
        GuiDraw.drawPill(g, font, pillText, x + w - 10, y + 5,
                unlocked ? PILL_UNLOCKED_BG : available ? UiColors.PILL_AVAILABLE_BG : PILL_LOCKED_BG,
                unlocked ? PILL_UNLOCKED_BORDER : available ? UiColors.PILL_AVAILABLE_BORDER : PILL_LOCKED_BORDER,
                unlocked ? PILL_UNLOCKED_TEXT : available ? UiColors.PILL_AVAILABLE_TEXT : PILL_LOCKED_TEXT);

        // Node preview
        int previewY = y + GuiDraw.INSPECTOR_HEAD_H + 10;
        int bigIconX = x + w / 2 - BIG_ICON_BOX / 2;
        GuiDraw.drawIconBox(g, bigIconX, previewY, BIG_ICON_BOX);

        ResourceLocation bigIcon = TreeCanvas.abilityIcon(node.icon);
        if (bigIcon != null) {
            GuiDraw.drawIcon(g, bigIcon, bigIconX + 6, previewY + 6, BIG_ICON);
        } else if (node.fallback != null) {
            g.drawCenteredString(font, node.fallback, bigIconX + BIG_ICON_BOX / 2, previewY + 16, UiColors.GOLD_PALE);
        }

        int cursorY = previewY + BIG_ICON_BOX + 6;
        g.drawCenteredString(font, node.name, x + w / 2, cursorY, UiColors.TEXT);
        cursorY += 12;
        g.drawCenteredString(font, node.category.key, x + w / 2, cursorY, CATEGORY_TEXT);
        cursorY += 13;

        // Description
        int descW = w - 2 * PADDING;
        g.drawWordWrap(font, Component.literal(node.desc), x + PADDING, cursorY, descW, UiColors.TEXT_BODY);
        int descLines = font.split(Component.literal(node.desc), descW).size();
        cursorY += descLines * LINE_H + 6;

        GuiDraw.divider(g, x + 10, x + w - 10, cursorY);
        cursorY += 8;

        cursorY = renderRequirements(g, node, unlocked, x, y, w, h, cursorY);

        GuiDraw.divider(g, x + 10, x + w - 10, cursorY);
        cursorY += 8;

        // Stats
        if (!node.stats.isEmpty()) {
            g.drawString(font, Component.translatable(LANG + "stats"), x + PADDING, cursorY, LABEL_TEXT);
            cursorY += STAT_LINE_H;
            for (StatEntry stat : node.stats) {
                if (stat.value.isEmpty()) continue;
                if (cursorY > y + h - 65) break;
                g.drawString(font, stat.label, x + PADDING, cursorY, STAT_LABEL);
                GuiDraw.drawRightAligned(g, font, stat.value, x + w - PADDING, cursorY, STAT_VALUE);
                cursorY += STAT_LINE_H;
            }
        }

        renderUnlockButton(g, node, current, unlocked, available, mouseX, mouseY, x, y, w, h);
    }

    /** Draws the requirement chips, wrapping rows; returns the y below them. */
    private int renderRequirements(GuiGraphics g, SkillNode node, boolean unlocked, int x, int y, int w, int h, int cursorY) {
        Font font = state.font;
        Player localPlayer = Minecraft.getInstance().player;
        List<RequirementChips.Chip> chips = RequirementChips.build(node, localPlayer, unlocked);
        if (chips.isEmpty()) {
            chips = List.of(new RequirementChips.Chip(I18n.get(LANG + "no_prereqs"), RequirementChips.State.LABEL, false));
        }

        int rowStartX = x + PADDING;
        int rowEndX = x + w - PADDING;
        int tagX = rowStartX;
        int maxTagW = w - 2 * PADDING;
        int lastRowH = CHIP_MIN_H;
        // Above the cost/button block, keeping one line for the "+N more" note
        int limitY = y + h - 62 - 11;
        int hidden = 0;

        for (RequirementChips.Chip chip : chips) {
            if (chip.newRow() && tagX > rowStartX) {
                tagX = rowStartX;
                cursorY += lastRowH + CHIP_ROW_GAP;
                lastRowH = CHIP_MIN_H;
            }

            String tagText = switch (chip.state()) {
                case OK -> "✓ " + chip.text();
                case MISSING -> "◇ " + chip.text();
                case LABEL -> chip.text();
            };

            List<FormattedCharSequence> wrappedLines = font.split(Component.literal(tagText), maxTagW - CHIP_PADDING);
            if (wrappedLines.isEmpty()) wrappedLines = List.of(FormattedCharSequence.EMPTY);

            int textW = 0;
            for (FormattedCharSequence line : wrappedLines) textW = Math.max(textW, font.width(line));

            int tagW = Math.min(textW + CHIP_PADDING, maxTagW);
            int tagH = Math.max(CHIP_MIN_H, wrappedLines.size() * LINE_H + 2);

            if (tagX + tagW > rowEndX && tagX > rowStartX) {
                tagX = rowStartX;
                cursorY += lastRowH + CHIP_ROW_GAP;
                lastRowH = CHIP_MIN_H;
            }

            // Do not draw past the limit: count the hidden chips instead
            if (cursorY + tagH > limitY) {
                hidden++;
                continue;
            }

            int tagColor;
            switch (chip.state()) {
                case OK -> {
                    GuiDraw.box(g, tagX, cursorY, tagW, tagH, CHIP_OK_BG, CHIP_OK_BORDER);
                    tagColor = CHIP_OK_TEXT;
                }
                case MISSING -> {
                    GuiDraw.box(g, tagX, cursorY, tagW, tagH, UiColors.DANGER_BG, UiColors.DANGER_BORDER);
                    tagColor = UiColors.DANGER_TEXT;
                }
                default -> tagColor = LABEL_TEXT;
            }
            for (int lineIdx = 0; lineIdx < wrappedLines.size(); lineIdx++) {
                g.drawString(font, wrappedLines.get(lineIdx), tagX + 6, cursorY + 2 + lineIdx * LINE_H, tagColor);
            }

            lastRowH = Math.max(lastRowH, tagH);
            tagX += tagW + CHIP_GAP;
            if (tagX + 20 > rowEndX) {
                tagX = rowStartX;
                cursorY += lastRowH + CHIP_ROW_GAP;
                lastRowH = CHIP_MIN_H;
            }
        }

        if (tagX > rowStartX) {
            cursorY += lastRowH + 4;
        } else {
            cursorY += 2;
        }

        if (hidden > 0) {
            g.drawString(font, Component.translatable(LANG + "more_requirements", hidden), x + PADDING, cursorY, LABEL_TEXT);
            cursorY += STAT_LINE_H;
        }
        return cursorY;
    }

    private void renderUnlockButton(GuiGraphics g, SkillNode node, SkillTreeDef current, boolean unlocked, boolean available,
                                    int mouseX, int mouseY, int x, int y, int w, int h) {
        int bottomBlockY = y + h - BOTTOM_BLOCK_H;
        GuiDraw.divider(g, x + 10, x + w - 10, bottomBlockY);

        boolean canAfford = SkillTreeData.canAfford(node, current, Minecraft.getInstance().player);
        boolean pending = state.isUnlockPending();
        // Without a Mine Mine no Mi node there is nothing the server could unlock
        boolean linked = node.liveNode != null;
        boolean canUnlock = available && canAfford && !pending && linked;

        int spent = SkillTreeData.spentTp(current);
        int limit = SkillTreeData.tpLimit(current);
        int totalCost = node.costs.values().stream().mapToInt(Integer::intValue).sum();
        boolean limitExceeded = limit > 0 && (spent + totalCost) > limit;

        unlockHit = new HitBox(x + PADDING, bottomBlockY + 22, w - 2 * PADDING, UNLOCK_BUTTON_H);
        int btnFill = unlocked ? UNLOCK_BG_UNLOCKED : canUnlock ? UNLOCK_BG_READY : UiColors.BUTTON_DISABLED_BG;
        int btnBorder = unlocked ? UNLOCK_BORDER_UNLOCKED : canUnlock ? UNLOCK_BORDER_READY : UiColors.BUTTON_DISABLED_BORDER;
        int btnText = unlocked ? UNLOCK_TEXT_UNLOCKED : canUnlock ? UNLOCK_TEXT_READY : UiColors.TEXT_DISABLED;
        String labelKey;
        if (unlocked) {
            labelKey = "unlocked";
        } else if (pending && state.pendingUnlockNode == node) {
            labelKey = "pending";
        } else if (!linked) {
            labelKey = "not_linked";
        } else if (available) {
            if (canAfford) {
                labelKey = "unlock";
            } else if (limitExceeded) {
                labelKey = "limit_reached";
            } else {
                labelKey = "insufficient_points";
            }
        } else {
            labelKey = "prereqs_missing";
        }

        if (canUnlock && unlockHit.containsInclusive(mouseX, mouseY)) btnFill = UNLOCK_BG_READY_HOVER;

        GuiDraw.box(g, unlockHit, btnFill, btnBorder);
        g.drawCenteredString(state.font, Component.translatable("gui.crazypiece.skill_tree.unlock_button." + labelKey),
                unlockHit.x() + unlockHit.w() / 2, unlockHit.y() + 8, btnText);
    }

    /**
     * Handles a click on the unlock button; returns true if consumed. Only sends the request:
     * the node is shown as unlocked after the server confirms (see {@link #tickPendingUnlock}).
     */
    public boolean click(double mouseX, double mouseY) {
        if (unlockHit == null || !unlockHit.containsInclusive(mouseX, mouseY)) return false;
        if (state.isUnlockPending()) return true;
        SkillTreeDef current = state.currentTree();
        if (current == null) return true;
        SkillNode node = current.findNode(state.selectedNodeId);
        if (node != null && SkillTreeData.requestUnlock(node, current, Minecraft.getInstance().player)) {
            UiSounds.click();
            state.pendingUnlockNode = node;
            state.pendingUnlockTicks = PENDING_UNLOCK_TIMEOUT_TICKS;
        }
        return true;
    }

    /** Called every client tick: waits for the server to confirm the pending unlock, if any. */
    public void tickPendingUnlock(Player player) {
        if (!state.isUnlockPending()) return;
        if (SkillTreeData.checkPendingUnlock(state.pendingUnlockNode, player)) {
            UiSounds.levelUp();
            state.pendingUnlockNode = null;
        } else if (--state.pendingUnlockTicks <= 0) {
            // Refused by the server (it sends nothing back): leave the node as it is
            state.pendingUnlockNode = null;
        }
    }
}
