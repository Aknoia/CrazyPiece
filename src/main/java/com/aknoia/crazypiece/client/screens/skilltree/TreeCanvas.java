package com.aknoia.crazypiece.client.screens.skilltree;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.client.gui.GuiDraw;
import com.aknoia.crazypiece.client.gui.UiColors;
import com.aknoia.crazypiece.skilltree.SkillNode;
import com.aknoia.crazypiece.skilltree.SkillTreeDef;
import com.aknoia.crazypiece.skilltree.SkillTreeEnums.AbilityEffect;
import com.aknoia.crazypiece.skilltree.SkillTreeEnums.AbilityStatus;
import com.aknoia.crazypiece.skilltree.StatEntry;
import com.mojang.math.Axis;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

/**
 * Pannable, zoomable canvas showing the nodes of the active skill tree and the links to their
 * prerequisites. Node positions are in "world" coordinates centered on
 * ({@link #WORLD_CENTER_X}, {@link #WORLD_CENTER_Y}).
 */
public class TreeCanvas {
    // World space of a tree (node coordinates come from the skill data)
    private static final float WORLD_CENTER_X = 450.0f;
    private static final float WORLD_CENTER_Y = 325.0f;
    private static final float WORLD_HEIGHT = 650.0f;

    // Zoom
    public static final float MIN_ZOOM = 0.42f;
    public static final float MAX_ZOOM = 1.8f;
    public static final float BUTTON_ZOOM_STEP = 0.12f;
    private static final float WHEEL_ZOOM_STEP = 0.1f;
    private static final float FIT_MIN_ZOOM = 0.48f;
    private static final float FIT_MAX_ZOOM = 1.0f;

    // Node drawing
    private static final int NODE_BASE_SIZE = 38;
    private static final int NODE_MIN_SIZE = 28;
    private static final int NODE_HIT_MARGIN = 2;
    private static final int NODE_MIN_ICON = 16;
    private static final int NODE_LABEL_MAX_W = 110;
    private static final int MARKER_SIZE = 10;
    private static final int GRID_BASE_STEP = 20;
    private static final int GRID_MIN_STEP = 16;
    private static final int TOOLTIP_WIDTH = 220;

    // Colors used only by the canvas
    private static final int GRID_DOT = 0x22FFFFFF;
    private static final int LINK_LOCKED = 0xFF34414A;
    private static final int RING_AVAILABLE_FILL = 0xFF14262F;
    private static final int MARKER_BG = 0xFF10171C;
    private static final int MARK_LOCKED = 0xFF7A858B;
    private static final int NAME_UNLOCKED = 0xFFBDEBCB;
    private static final int NAME_AVAILABLE = 0xFFB5E5F1;
    private static final int NAME_LOCKED = 0xFF9AA4A7;

    /** Screen-space position of a node center. */
    private record TreePoint(float x, float y) {}

    private final SkillTreeState state;

    public TreeCanvas(SkillTreeState state) {
        this.state = state;
    }

    /** Ability icon texture for a node icon name, or null. */
    public static ResourceLocation abilityIcon(String name) {
        if (name == null || name.isBlank()) return null;
        return ResourceLocation.fromNamespaceAndPath(CrazyPiece.MODID, "textures/abilities/" + name + ".png");
    }

    /** The tree drawn on the canvas: the active tree, or null if it is unknown. */
    private SkillTreeDef visibleTree() {
        String key = state.activeTreeKey;
        return key != null && SkillTreeData.trees().containsKey(key) ? SkillTreeData.trees().get(key) : null;
    }

    /** Zoom that fits a whole tree vertically in the canvas. */
    public float fitZoom() {
        int canvasH = Math.max(200, state.panelHeight() - 100);
        return Math.max(FIT_MIN_ZOOM, Math.min(FIT_MAX_ZOOM, (canvasH - 30.0f) / WORLD_HEIGHT));
    }

    /** Centers the active tree horizontally and resets vertical panning. */
    public void centerActiveTree() {
        int canvasW = Math.max(250, state.panelWidth() - 310);
        state.treePanX = canvasW / 2.0f - WORLD_CENTER_X * state.treeZoom;
        state.treePanY = 0.0f;
    }

    /** Resets zoom to fit and recenters. */
    public void resetView() {
        state.treeZoom = fitZoom();
        centerActiveTree();
    }

    /** Mouse wheel zoom, clamped to [{@link #MIN_ZOOM}, {@link #MAX_ZOOM}]. */
    public void zoomByWheel(double delta) {
        state.treeZoom = Mth.clamp(state.treeZoom + (delta > 0 ? WHEEL_ZOOM_STEP : -WHEEL_ZOOM_STEP), MIN_ZOOM, MAX_ZOOM);
    }

    private int nodeSize() {
        return Math.max(NODE_MIN_SIZE, Math.round(NODE_BASE_SIZE * state.treeZoom));
    }

    private TreePoint toScreen(float worldX, float worldY) {
        return new TreePoint(
                state.canvasX + state.canvasWidth / 2.0f + state.treePanX + (worldX - WORLD_CENTER_X) * state.treeZoom,
                state.canvasY + state.canvasHeight / 2.0f + state.treePanY + (worldY - WORLD_CENTER_Y) * state.treeZoom
        );
    }

    public void render(GuiGraphics g, int mouseX, int mouseY) {
        int cx = state.canvasX;
        int cy = state.canvasY;
        int cw = state.canvasWidth;
        int ch = state.canvasHeight;
        GuiDraw.box(g, cx, cy, cw, ch, UiColors.CANVAS_BG, UiColors.CANVAS_BORDER);

        g.enableScissor(cx + 1, cy + 1, cx + cw - 1, cy + ch - 1);

        // Dot grid
        int step = Math.max(GRID_MIN_STEP, Math.round(GRID_BASE_STEP * state.treeZoom));
        float startX = (cx + cw / 2.0f + state.treePanX) % step;
        float startY = (cy + ch / 2.0f + state.treePanY) % step;
        for (float gx = startX; gx < cw; gx += step) {
            for (float gy = startY; gy < ch; gy += step) {
                g.fill(Math.round(cx + gx), Math.round(cy + gy),
                        Math.round(cx + gx + 1), Math.round(cy + gy + 1), GRID_DOT);
            }
        }

        SkillTreeDef tree = visibleTree();
        if (tree != null) {
            // Links to prerequisites
            for (SkillNode node : tree.nodes) {
                TreePoint end = toScreen(node.x, node.y);
                for (String parentId : node.prereqs) {
                    SkillNode parent = tree.findNode(parentId);
                    if (parent == null) continue;
                    TreePoint start = toScreen(parent.x, parent.y);

                    boolean active = parent.status == AbilityStatus.UNLOCKED && node.status != AbilityStatus.LOCKED;
                    boolean avail = parent.status == AbilityStatus.UNLOCKED && node.status == AbilityStatus.AVAILABLE;
                    int lineColor = active ? UiColors.UNLOCKED : avail ? UiColors.AVAILABLE : LINK_LOCKED;
                    drawLine(g, start.x, start.y, end.x, end.y, lineColor, active ? 3 : 2);
                }
            }

            // Nodes
            for (SkillNode node : tree.nodes) {
                TreePoint point = toScreen(node.x, node.y);
                renderNode(g, node, point.x, point.y, node.id.equals(state.selectedNodeId), mouseX, mouseY);
            }
        }

        g.disableScissor();
    }

    private void renderNode(GuiGraphics g, SkillNode node, float centerX, float centerY,
                            boolean isSelected, int mouseX, int mouseY) {
        Font font = state.font;
        int ringSize = nodeSize();
        int half = ringSize / 2;
        int left = Math.round(centerX - half);
        int top = Math.round(centerY - half);

        boolean unlocked = node.status == AbilityStatus.UNLOCKED;
        boolean available = node.status == AbilityStatus.AVAILABLE;

        int ringFill = unlocked ? UiColors.SLOT_FILLED_FILL : available ? RING_AVAILABLE_FILL : UiColors.SLOT_EMPTY_FILL;
        int ringBorder = isSelected ? UiColors.GOLD : unlocked ? UiColors.UNLOCKED : available ? UiColors.AVAILABLE : UiColors.LOCKED_BORDER;

        if (isSelected) {
            g.fill(left - 3, top - 3, left + ringSize + 3, top + ringSize + 3, UiColors.SELECTION_GLOW);
        }
        GuiDraw.box(g, left, top, ringSize, ringSize, ringFill, ringBorder);

        // Icon, or fallback glyph
        int iconSize = Math.max(NODE_MIN_ICON, ringSize - 10);
        int iconLeft = left + (ringSize - iconSize) / 2;
        int iconTop = top + (ringSize - iconSize) / 2;
        ResourceLocation iconRes = abilityIcon(node.icon);
        if (iconRes != null) {
            GuiDraw.drawIcon(g, iconRes, iconLeft, iconTop, iconSize);
        } else if (node.fallback != null && !node.fallback.isBlank()) {
            g.drawCenteredString(font, node.fallback, Math.round(centerX), iconTop + 2, isSelected ? UiColors.GOLD_PALE : ringBorder);
        } else {
            g.drawCenteredString(font, "◆", Math.round(centerX), iconTop + 2, ringBorder);
        }

        // Status marker (top-right corner)
        int markerX = left + ringSize - 6;
        int markerY = top - 4;
        String mark = unlocked ? "✓" : available ? "◆" : "◇";
        int markColor = unlocked ? UiColors.UNLOCKED : available ? UiColors.AVAILABLE : MARK_LOCKED;
        GuiDraw.box(g, markerX, markerY, MARKER_SIZE, MARKER_SIZE, MARKER_BG, markColor);
        g.drawCenteredString(font, mark, markerX + MARKER_SIZE / 2, markerY + 1, markColor);

        // Name below the node
        String name = GuiDraw.fit(font, node.name, NODE_LABEL_MAX_W);
        int nameColor = unlocked ? NAME_UNLOCKED : available ? NAME_AVAILABLE : NAME_LOCKED;
        g.drawCenteredString(font, name, Math.round(centerX), top + ringSize + 3, nameColor);

        if (mouseX >= left - NODE_HIT_MARGIN && mouseX <= left + ringSize + NODE_HIT_MARGIN
                && mouseY >= top - NODE_HIT_MARGIN && mouseY <= top + ringSize + NODE_HIT_MARGIN) {
            state.hoveredTooltip = nodeTooltip(node);
        }
    }

    /** Node under the mouse, or null. */
    public SkillNode findNodeAt(double mouseX, double mouseY) {
        SkillTreeDef tree = visibleTree();
        if (tree == null) return null;
        for (SkillNode node : tree.nodes) {
            TreePoint pt = toScreen(node.x, node.y);
            int size = nodeSize();
            if (Math.abs(mouseX - pt.x) <= size / 2.0f + NODE_HIT_MARGIN
                    && Math.abs(mouseY - pt.y) <= size / 2.0f + NODE_HIT_MARGIN) {
                return node;
            }
        }
        return null;
    }

    private static void drawLine(GuiGraphics g, float x1, float y1, float x2, float y2, int color, int thickness) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float length = (float) Math.sqrt(dx * dx + dy * dy);
        if (length < 1.0f) return;
        g.pose().pushPose();
        g.pose().translate(x1, y1, 0);
        g.pose().mulPose(Axis.ZP.rotation((float) Math.atan2(dy, dx)));
        g.fill(0, -thickness / 2, Math.round(length), thickness / 2 + 1, color);
        g.pose().popPose();
    }

    private List<FormattedCharSequence> nodeTooltip(SkillNode node) {
        List<Component> components = new ArrayList<>();
        components.add(Component.literal(node.name).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        components.add(Component.literal(node.category.key).withStyle(ChatFormatting.DARK_GRAY));
        components.add(Component.literal(node.desc).withStyle(ChatFormatting.GRAY));
        if (node.effect != null && node.effect != AbilityEffect.NONE) {
            components.add(Component.literal(node.effect.key).withStyle(ChatFormatting.AQUA));
        }
        if (!node.stats.isEmpty()) {
            components.add(Component.empty());
            for (StatEntry s : node.stats) {
                components.add(Component.literal("• ").withStyle(ChatFormatting.YELLOW)
                        .append(Component.literal(s.label + ": ").withStyle(ChatFormatting.GRAY))
                        .append(Component.literal(s.value).withStyle(ChatFormatting.WHITE)));
            }
        }
        List<FormattedCharSequence> wrapped = new ArrayList<>();
        for (Component c : components) wrapped.addAll(state.font.split(c, TOOLTIP_WIDTH));
        return List.copyOf(wrapped);
    }
}
