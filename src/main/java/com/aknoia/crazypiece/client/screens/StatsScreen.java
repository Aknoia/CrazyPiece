package com.aknoia.crazypiece.client.screens;

import com.aknoia.crazypiece.client.gui.GuiScaleFit;
import java.util.ArrayList;
import java.util.List;

import com.aknoia.crazypiece.client.gui.ClientNumberFormat;
import com.aknoia.crazypiece.client.gui.FlatButton;
import com.aknoia.crazypiece.client.gui.GuiDraw;
import com.aknoia.crazypiece.client.gui.HitBox;
import com.aknoia.crazypiece.client.gui.ScrollPanel;
import com.aknoia.crazypiece.client.gui.UiColors;
import com.aknoia.crazypiece.faction.FactionLoyalty;
import com.aknoia.crazypiece.faction.FactionRanks;
import com.aknoia.crazypiece.faction.FactionSync;
import com.aknoia.crazypiece.faction.UnifiedFaction;
import com.aknoia.crazypiece.client.screens.skilltree.CharacterProfilePage;
import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.mmnm.MineMineNoMiBridge;
import com.aknoia.crazypiece.network.ModNetwork;
import com.aknoia.crazypiece.network.packets.PacketSetFaction;
import com.aknoia.crazypiece.network.packets.PacketUpgradeStat;
import com.aknoia.crazypiece.stats.PlayerStats;
import com.aknoia.crazypiece.stats.PlayerStats.Info;
import com.aknoia.crazypiece.stats.PlayerStats.Purchase;
import com.aknoia.crazypiece.stats.PlayerStats.Stat;
import com.aknoia.crazypiece.stats.PlayerStatsConfigs;
import com.aknoia.crazypiece.stats.PlayerStatsProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.PlayerTeam;


/**
 * Main CrazyPiece panel, in the same style as {@link HakiScreen}: level, EXP, bounty and base stats (with
 * upgrade buttons), the faction panel and the character info panel (faction, race, fighting style from
 * Mine Mine no Mi).
 * <p>
 * The tab bar under the window also opens the Haki, Skill Tree and Abilities screens.
 */
public class StatsScreen extends Screen {
    /** Smallest size, in GUI pixels, the screen needs: below it the GUI scale is lowered (see {@link GuiScaleFit}). */
    private static final int MIN_FIT_WIDTH = 440;
    private static final int MIN_FIT_HEIGHT = 290;

    private static final int MAX_WIDTH = 420;
    private static final int MAX_HEIGHT = 250;
    private static final int SCREEN_MARGIN = 4;
    private static final int HEADER_H = 36;
    private static final int PADDING = 8;
    private static final int GAP = 6;

    // Left column (cards or faction list) and tab bar
    private static final int MIN_COLUMN_W = 130;
    private static final int MAX_COLUMN_W = 160;
    private static final int CARD_PADDING = 8;
    private static final int TAB_HEIGHT = 20;
    private static final int TAB_GAP = 4;

    // Faction panel
    private static final UnifiedFaction[] FACTION_CHOICES = {
            UnifiedFaction.PIRATE, UnifiedFaction.MARINE, UnifiedFaction.REVOLUTIONARY, UnifiedFaction.BOUNTY_HUNTER,
            UnifiedFaction.CELESTIAL_DRAGON};
    private static final int FACTION_GAP = 4;
    private static final int MAX_FACTION_BUTTON_H = 30;
    private static final int CONFIRM_BUTTON_H = 20;

    // Stat rows
    private static final int STAT_PADDING = 10;
    private static final int UPGRADE_BUTTON = 18;
    private static final int SHIFT_UPGRADE_AMOUNT = 10;

    private static final int INFO_ROW_H = 34;

    // Colors
    private static final int COLOR_EXP = 0xFF4FB7E8;
    private static final int COLOR_BOUNTY = 0xFFE0564F;
    private static final int COLOR_MONEY = 0xFFE3C14B;
    private static final int COLOR_DORIKI = 0xFFE39A4B;

    private enum PanelType { STATS, FACTION, HAKI, MASTERY, SKILLTREE, ABILITIES, INFO }

    private PanelType currentPanel = PanelType.STATS;

    /** Faction chosen in the faction panel and waiting for confirmation, or null. */
    private UnifiedFaction pendingFaction = null;
    private final ScrollPanel factionDetails = new ScrollPanel();

    /** Ticks after an upgrade request during which the "+" buttons wait for the server (2 s). */
    private static final int SERVER_REPLY_TIMEOUT_TICKS = 40;
    private int awaitingServerTicks = 0;

    public StatsScreen() {
        super(Component.translatable("gui.crazypiece.stats.title"));
    }

    // ------------------------------------------------------------------
    // Layout
    // ------------------------------------------------------------------

    private HitBox frame() {
        int tabs = TAB_GAP + TAB_HEIGHT;
        int w = Math.min(MAX_WIDTH, this.width - 2 * SCREEN_MARGIN);
        int h = Math.min(MAX_HEIGHT, this.height - 2 * SCREEN_MARGIN - tabs);
        return new HitBox((this.width - w) / 2, (this.height - h - tabs) / 2, w, h);
    }

    /** The area below the header. */
    private HitBox body() {
        HitBox f = frame();
        int y = f.y() + HEADER_H + PADDING;
        return new HitBox(f.x() + PADDING, y, f.w() - 2 * PADDING, f.bottom() - PADDING - y);
    }

    private HitBox leftColumn() {
        HitBox b = body();
        return new HitBox(b.x(), b.y(), Mth.clamp(frame().w() * 2 / 5, MIN_COLUMN_W, MAX_COLUMN_W), b.h());
    }

    private HitBox rightColumn() {
        HitBox b = body();
        int x = leftColumn().right() + GAP;
        return new HitBox(x, b.y(), b.right() - x, b.h());
    }

    /** One of {@code count} cards that fill the left column. */
    private HitBox card(int index, int count) {
        HitBox c = leftColumn();
        int h = (c.h() - (count - 1) * GAP) / count;
        return new HitBox(c.x(), c.y() + index * (h + GAP), c.w(), h);
    }

    private HitBox statRow(int index) {
        HitBox r = rightColumn();
        int top = r.y() + GuiDraw.INSPECTOR_HEAD_H + 1;
        int h = (r.bottom() - top) / Stat.values().length;
        return new HitBox(r.x() + STAT_PADDING, top + index * h, r.w() - 2 * STAT_PADDING, h);
    }

    private HitBox infoRow(int index) {
        HitBox b = body();
        return new HitBox(b.x(), b.y() + index * (INFO_ROW_H + GAP), b.w(), INFO_ROW_H);
    }

    private static PlayerStats stats(Player player) {
        return player == null ? null : player.getCapability(PlayerStatsProvider.PLAYER_STATS).orElse(null);
    }

    // ------------------------------------------------------------------
    // Widgets
    // ------------------------------------------------------------------

    @Override
    protected void init() {
        GuiScaleFit.fit(this, MIN_FIT_WIDTH, MIN_FIT_HEIGHT);
        super.init();
        rebuildButtons();
    }

    /** Called when the server has sent the updated stats: re-enables and refreshes the buttons. */
    public void onStatsSynced() {
        awaitingServerTicks = 0;
        rebuildButtons();
    }

    @Override
    public void tick() {
        super.tick();
        // The server sends nothing when it refuses an upgrade: give up waiting after a timeout
        if (awaitingServerTicks > 0 && --awaitingServerTicks == 0) {
            rebuildButtons();
        }
    }

    private void switchPanel(PanelType target) {
        if (target == PanelType.HAKI) {
            Minecraft.getInstance().setScreen(new HakiScreen());
            return;
        }
        if (target == PanelType.MASTERY) {
            Minecraft.getInstance().setScreen(new MasteryScreen());
            return;
        }
        if (target == PanelType.SKILLTREE && MineMineNoMiBridge.isLoaded()) {
            Minecraft.getInstance().setScreen(SkillTreeScreen.forSkillTree());
            return;
        }
        if (target == PanelType.ABILITIES) {
            Minecraft.getInstance().setScreen(new AbilityHotbarScreen());
            return;
        }
        currentPanel = target;
        setPendingFaction(null);
    }

    private void setPendingFaction(UnifiedFaction faction) {
        pendingFaction = faction;
        factionDetails.reset();
        rebuildButtons();
    }

    private void addTab(HitBox box, String labelKey, PanelType target) {
        FlatButton btn = new FlatButton(box, Component.translatable(labelKey), b -> switchPanel(target));
        if (currentPanel == target) {
            btn.selected();
            btn.active = false;
        }
        // The skill tree comes from Mine Mine no Mi; the abilities also from MinePiece and True Prime Piece
        boolean noAbilityMod = !MineMineNoMiBridge.isLoaded() && !Mods.isLoaded(Mods.MINE_PIECE)
                && !Mods.isLoaded(Mods.TRUE_PRIME_PIECE);
        if ((target == PanelType.SKILLTREE && !MineMineNoMiBridge.isLoaded())
                || (target == PanelType.ABILITIES && noAbilityMod)) {
            btn.active = false;
            btn.setTooltip(Tooltip.create(Component.translatable("gui.crazypiece.character_selection.mmnm_not_loaded")));
        }
        // The masteries are True Prime Piece's
        if (target == PanelType.MASTERY && !Mods.isLoaded(Mods.TRUE_PRIME_PIECE)) {
            btn.active = false;
            btn.setTooltip(Tooltip.create(Component.translatable("gui.crazypiece.mastery.no_mod")));
        }
        // The first faction is chosen in the character selection (Info tab); here it can only be changed
        Player player = Minecraft.getInstance().player;
        PlayerStats stats = stats(player);
        if (target == PanelType.FACTION && stats != null && FactionSync.isFirstChoiceMissing(player, stats)) {
            btn.active = false;
            btn.setTooltip(Tooltip.create(Component.translatable("gui.crazypiece.faction.select_first")));
        }
        this.addRenderableWidget(btn);
    }

    private void rebuildButtons() {
        this.clearWidgets();

        // --- Panel tab bar, right below the window ---
        HitBox f = frame();
        PanelType[] tabs = PanelType.values();
        String[] tabKeys = {"stats", "faction", "haki", "mastery", "skill_tree", "abilities", "info"};
        int tabW = (f.w() - (tabs.length - 1) * TAB_GAP) / tabs.length;
        for (int i = 0; i < tabs.length; i++) {
            addTab(new HitBox(f.x() + i * (tabW + TAB_GAP), f.bottom() + TAB_GAP, tabW, TAB_HEIGHT),
                    "gui.crazypiece.stats.tab." + tabKeys[i], tabs[i]);
        }

        Player player = Minecraft.getInstance().player;
        PlayerStats stats = stats(player);
        if (stats == null) return;
        switch (currentPanel) {
            case STATS -> addUpgradeButtons(stats);
            case FACTION -> addFactionButtons(stats);
            case INFO -> addSelectionButton(player);
            default -> { } // The other tabs open their own screens
        }
    }

    /** Mine Mine no Mi selection button, only if something is still missing. */
    private void addSelectionButton(Player player) {
        if (!MineMineNoMiBridge.isLoaded()) return;
        boolean[] missing = MineMineNoMiBridge.getMissing(player);
        if (!missing[0] && !missing[1] && !missing[2]) return;
        HitBox last = infoRow(2);
        this.addRenderableWidget(new FlatButton(new HitBox(last.x(), last.bottom() + GAP, last.w(), CONFIRM_BUTTON_H),
                Component.translatable("gui.crazypiece.stats.selection"),
                b -> Minecraft.getInstance().setScreen(SkillTreeScreen.forSelection())).textColor(UiColors.GOLD_PALE));
    }

    private void addUpgradeButtons(PlayerStats stats) {
        long tp = stats.getInfo(Info.POINTS);
        Stat[] statTypes = Stat.values();
        for (int i = 0; i < statTypes.length; i++) {
            Stat type = statTypes[i];
            HitBox row = statRow(i);

            Purchase p1 = stats.previewPurchase(type, 1);
            Purchase p10 = stats.previewPurchase(type, SHIFT_UPGRADE_AMOUNT);
            Component tip = Component.translatable(type.translationKey())
                    .append(costLine(Component.literal("+1"), 1, p1, tp))
                    .append(costLine(Component.translatable("gui.crazypiece.stats.shift_upgrade", SHIFT_UPGRADE_AMOUNT),
                            SHIFT_UPGRADE_AMOUNT, p10, tp));

            // The stats change only when the server answers with PacketSyncStats (onStatsSynced);
            // until then the buttons stay disabled so the request is not sent twice
            FlatButton btn = new FlatButton(new HitBox(row.right() - UPGRADE_BUTTON,
                    row.y() + (row.h() - UPGRADE_BUTTON) / 2, UPGRADE_BUTTON, UPGRADE_BUTTON), Component.literal("+"), b -> {
                int amount = Screen.hasShiftDown() ? SHIFT_UPGRADE_AMOUNT : 1;
                ModNetwork.sendToServer(new PacketUpgradeStat(type, amount));
                awaitingServerTicks = SERVER_REPLY_TIMEOUT_TICKS;
                rebuildButtons();
            }).textColor(UiColors.UNLOCKED);
            btn.setTooltip(Tooltip.create(tip));
            btn.active = tp > 0 && awaitingServerTicks <= 0;
            this.addRenderableWidget(btn);
        }
    }

    /**
     * One tooltip line with the cost of buying {@code amount} points: green if affordable,
     * red otherwise, with the actual number of points when fewer than requested can be bought.
     */
    private static Component costLine(Component label, int amount, Purchase p, long tp) {
        MutableComponent line = Component.literal("\n");
        if (p.points() <= 0) {
            return line.append(Component.translatable("gui.crazypiece.stats.cost_maxed", label));
        }
        ChatFormatting color = tp >= p.cost() ? ChatFormatting.GREEN : ChatFormatting.RED;
        MutableComponent cost = Component.translatable("gui.crazypiece.stats.cost", p.cost()).withStyle(color);
        if (p.points() < amount) {
            cost.append(Component.translatable("gui.crazypiece.stats.cost_partial", p.points()));
        }
        return line.append(Component.translatable("gui.crazypiece.stats.cost_line", label, cost)
                .withStyle(ChatFormatting.GRAY));
    }

    /** Faction list, plus Confirm / Cancel in the details while a change waits for confirmation. */
    private void addFactionButtons(PlayerStats stats) {
        UnifiedFaction current = stats.getFaction();
        UnifiedFaction shown = pendingFaction != null ? pendingFaction : current;
        List<UnifiedFaction> choices = factionChoices();
        HitBox column = leftColumn();
        int h = Math.min(MAX_FACTION_BUTTON_H,
                (column.h() - (choices.size() - 1) * FACTION_GAP) / choices.size());

        for (int i = 0; i < choices.size(); i++) {
            UnifiedFaction faction = choices.get(i);
            FlatButton btn = new FlatButton(new HitBox(column.x(), column.y() + i * (h + FACTION_GAP), column.w(), h),
                    Component.translatable(faction.translationKey()),
                    // The current faction is clickable only to go back from a pending change
                    b -> setPendingFaction(faction == current ? null : faction)).accent(accent(faction));
            if (faction == shown) btn.selected();
            btn.active = faction != shown && awaitingServerTicks <= 0 && (faction == current || faction.isAvailable());
            if (faction == current) {
                btn.setTooltip(Tooltip.create(Component.translatable("gui.crazypiece.faction.current_tooltip")));
            } else if (!faction.isAvailable()) {
                btn.setTooltip(Tooltip.create(Component.translatable(faction == UnifiedFaction.BOUNTY_HUNTER
                        ? "gui.crazypiece.character_selection.mmnm_not_loaded"
                        : "gui.crazypiece.faction.unavailable")));
            }
            this.addRenderableWidget(btn);
        }

        if (pendingFaction == null) return;
        UnifiedFaction target = pendingFaction;
        HitBox d = rightColumn();
        int y = d.bottom() - PADDING - CONFIRM_BUTTON_H;
        int w = (d.w() - 2 * PADDING - GAP) / 2;
        this.addRenderableWidget(new FlatButton(new HitBox(d.x() + PADDING, y, w, CONFIRM_BUTTON_H),
                Component.translatable("gui.crazypiece.faction.confirm"), b -> {
                    // The panel changes when the server answers with PacketSyncStats (onStatsSynced)
                    ModNetwork.sendToServer(new PacketSetFaction(target.id()));
                    awaitingServerTicks = SERVER_REPLY_TIMEOUT_TICKS;
                    setPendingFaction(null);
                }).textColor(UiColors.UNLOCKED));
        this.addRenderableWidget(new FlatButton(new HitBox(d.right() - PADDING - w, y, w, CONFIRM_BUTTON_H),
                Component.translatable("gui.crazypiece.faction.cancel"), b -> setPendingFaction(null)));
    }

    /** The factions to choose from: Celestial Dragon only when Void Century is installed. */
    private static List<UnifiedFaction> factionChoices() {
        List<UnifiedFaction> choices = new ArrayList<>();
        for (UnifiedFaction faction : FACTION_CHOICES) {
            if (faction != UnifiedFaction.CELESTIAL_DRAGON || Mods.isLoaded(Mods.VOID_CENTURY)) {
                choices.add(faction);
            }
        }
        return choices;
    }

    private static int accent(UnifiedFaction faction) {
        return switch (faction) {
            case NONE -> UiColors.TEXT_MUTED;
            case PIRATE -> 0xFFE0564F;           // red
            case MARINE -> 0xFF4FB7E8;           // light blue
            case REVOLUTIONARY -> 0xFF63B97A;    // green
            case BOUNTY_HUNTER -> 0xFFE39A4B;    // orange
            case CELESTIAL_DRAGON -> 0xFFB58AE0; // purple
        };
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (currentPanel == PanelType.FACTION && factionDetails.mouseScrolled(rightColumn(), mouseX, mouseY, delta)) {
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    // ------------------------------------------------------------------
    // Rendering
    // ------------------------------------------------------------------

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);

        String panelKey = switch (currentPanel) {
            case FACTION -> "gui.crazypiece.stats.header.faction";
            case INFO -> "gui.crazypiece.stats.header.info";
            default -> "gui.crazypiece.stats.header.stats";
        };
        HitBox f = frame();
        GuiDraw.drawFrame(guiGraphics, f.x(), f.y(), f.w(), f.h());
        GuiDraw.drawBrandHeader(guiGraphics, this.font, f.x(), f.y(), f.w(), HEADER_H,
                Component.translatable(panelKey), Component.translatable(panelKey + ".hint"));

        Player player = Minecraft.getInstance().player;
        PlayerStats stats = stats(player);
        if (stats != null) {
            switch (currentPanel) {
                case STATS -> renderStatsPanel(guiGraphics, player, stats);
                case FACTION -> renderFactionPanel(guiGraphics, player, stats);
                case INFO -> renderInfoPanel(guiGraphics, player);
                default -> { } // HAKI, SKILLTREE and ABILITIES open their own screens
            }
        }

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    /** Background of a card with a colored strip on its left side. */
    private static void drawCard(GuiGraphics g, HitBox b, int accent) {
        GuiDraw.box(g, b, UiColors.CARD_BG, UiColors.CARD_BORDER);
        g.fill(b.x() + 1, b.y() + 1, b.x() + 3, b.bottom() - 1, accent);
    }

    /** Card with a small label and its value below it, vertically centered. */
    private void drawValueCard(GuiGraphics g, HitBox b, int accent, Component label, String value) {
        drawCard(g, b, accent);
        int x = b.x() + CARD_PADDING;
        int y = b.y() + (b.h() - 21) / 2;
        g.drawString(this.font, label, x, y, UiColors.TEXT_LABEL);
        g.drawString(this.font, GuiDraw.fit(this.font, value, b.right() - CARD_PADDING - x), x, y + 13, UiColors.TEXT);
    }

    private String bountyText(PlayerStats stats) {
        return Component.translatable("gui.crazypiece.stats.beli",
                ClientNumberFormat.grouped(stats.getBounty())).getString();
    }

    private static String oneDecimal(double value) {
        return String.format(ClientNumberFormat.locale(), "%.1f", value);
    }

    // ------------------------------------------------------------------
    // STATS panel: level, bounty and doriki on the left, stats on the right
    // ------------------------------------------------------------------
    private void renderStatsPanel(GuiGraphics g, Player player, PlayerStats stats) {
        // Doriki come from Mine Mine no Mi, which syncs them to the client
        boolean hasDoriki = MineMineNoMiBridge.isLoaded();
        int cards = hasDoriki ? 4 : 3;

        renderLevelCard(g, card(0, cards), stats);
        drawValueCard(g, card(1, cards), COLOR_BOUNTY, Component.translatable("gui.crazypiece.stats.bounty"),
                bountyText(stats));
        drawValueCard(g, card(2, cards), COLOR_MONEY, Component.translatable("gui.crazypiece.stats.money"),
                Component.translatable("gui.crazypiece.stats.beli", ClientNumberFormat.grouped(stats.getMoney())).getString());
        if (hasDoriki) {
            drawValueCard(g, card(3, cards), COLOR_DORIKI, Component.translatable("gui.crazypiece.stats.doriki"),
                    ClientNumberFormat.grouped(MineMineNoMiBridge.getDoriki(player)));
        }

        HitBox r = rightColumn();
        GuiDraw.drawInspectorFrame(g, this.font, r.x(), r.y(), r.w(), r.h(),
                Component.translatable("gui.crazypiece.stats.base_stats"));
        int points = stats.getInfo(Info.POINTS);
        GuiDraw.drawPill(g, this.font, Component.translatable("gui.crazypiece.stats.points", points).getString(),
                r.right() - 6, r.y() + 5,
                points > 0 ? UiColors.PILL_AVAILABLE_BG : UiColors.BUTTON_DISABLED_BG,
                points > 0 ? UiColors.PILL_AVAILABLE_BORDER : UiColors.BUTTON_DISABLED_BORDER,
                points > 0 ? UiColors.UNLOCKED : UiColors.TEXT_DISABLED);

        Stat[] statTypes = Stat.values();
        for (int i = 0; i < statTypes.length; i++) {
            renderStatRow(g, statRow(i), statTypes[i], stats);
            if (i > 0) GuiDraw.divider(g, r.x() + STAT_PADDING, r.right() - STAT_PADDING, statRow(i).y());
        }
    }

    private void renderLevelCard(GuiGraphics g, HitBox b, PlayerStats stats) {
        drawCard(g, b, COLOR_EXP);
        int x = b.x() + CARD_PADDING;
        int right = b.right() - CARD_PADDING;
        int y = b.y() + (b.h() - 34) / 2;
        int level = stats.getInfo(Info.LEVEL);
        boolean maxed = level >= PlayerStatsConfigs.MAX_LEVEL;
        double ratio = maxed ? 1.0 : Math.min(1.0, (double) stats.getInfo(Info.EXP) / Math.max(1L, stats.getExpNeeded()));

        g.drawString(this.font, Component.translatable("gui.crazypiece.stats.level", level), x, y, UiColors.TEXT);
        GuiDraw.drawRightAligned(g, this.font, (int) (100.0 * ratio) + "%", right, y, COLOR_EXP);
        GuiDraw.drawBar(g, x, y + 13, right - x, 6, ratio, COLOR_EXP);
        Component exp = maxed ? Component.translatable("gui.crazypiece.stats.max_level")
                : Component.translatable("gui.crazypiece.stats.exp", ClientNumberFormat.grouped(stats.getInfo(Info.EXP)),
                        ClientNumberFormat.grouped(stats.getExpNeeded()));
        g.drawString(this.font, exp, x, y + 25, UiColors.TEXT_MUTED);
    }

    /** Name and value, bar towards the cap and what the points give; the "+" button is a widget. */
    private void renderStatRow(GuiGraphics g, HitBox row, Stat type, PlayerStats stats) {
        int value = stats.get(type);
        int right = row.right() - UPGRADE_BUTTON - GAP;
        int y = row.y() + (row.h() - 27) / 2;
        int color = statColor(type);
        g.drawString(this.font, Component.translatable(type.translationKey()), row.x(), y, UiColors.TEXT);
        GuiDraw.drawRightAligned(g, this.font, value + " / " + PlayerStatsConfigs.MAX_PER_STAT, right, y, color);
        GuiDraw.drawBar(g, row.x(), y + 11, right - row.x(), 5,
                (double) value / PlayerStatsConfigs.MAX_PER_STAT, color);
        g.drawString(this.font, statEffect(type, stats), row.x(), y + 19, UiColors.TEXT_MUTED);
    }

    private static Component statEffect(Stat type, PlayerStats stats) {
        double effect = switch (type) {
            case VIT -> stats.getHealthBonus();
            case STR -> stats.getDamageBonus();
            case DEF -> PlayerStats.damageReduction(stats.getDefense()) * 100.0;
            case AGI -> stats.getDodgeChance() * 100.0;
        };
        return Component.translatable(type.translationKey() + ".effect", oneDecimal(effect));
    }

    private static int statColor(Stat type) {
        return switch (type) {
            case VIT -> 0xFF63B97A; // green
            case STR -> 0xFFE0564F; // red
            case DEF -> 0xFFA3AEBB; // steel
            case AGI -> 0xFF4FB7E8; // light blue
        };
    }

    // ------------------------------------------------------------------
    // FACTION panel: shared faction (FactionSync), loyalty, ranks, bounty, crew
    // ------------------------------------------------------------------
    private void renderFactionPanel(GuiGraphics g, Player player, PlayerStats stats) {
        UnifiedFaction current = stats.getFaction();
        ScrollPanel d = factionDetails;
        if (pendingFaction != null) {
            d.begin(g, this.font, rightColumn(), Component.translatable("gui.crazypiece.faction.choose"));
            d.text(Component.translatable("gui.crazypiece.faction.confirm_question",
                    Component.translatable(pendingFaction.translationKey()).withStyle(ChatFormatting.GOLD)), UiColors.TEXT);
            if (FactionLoyalty.usesLoyalty(current)) {
                d.gap();
                d.text(Component.translatable("gui.crazypiece.faction.confirm_loyalty"), UiColors.DANGER_TEXT);
            }
            d.end();
            return;
        }

        d.begin(g, this.font, rightColumn(), Component.translatable(current.translationKey()));
        d.valueLine(Component.translatable("gui.crazypiece.stats.bounty"), bountyText(stats), UiColors.TEXT);
        // MinePiece crew: a vanilla scoreboard team, also known to the client
        if (player.getTeam() instanceof PlayerTeam team) {
            d.valueLine(Component.translatable("gui.crazypiece.faction.crew"), team.getDisplayName().getString(), UiColors.TEXT);
        } else {
            d.valueLine(Component.translatable("gui.crazypiece.faction.crew"),
                    Component.translatable("gui.crazypiece.faction.crew_none").getString(), UiColors.TEXT_DISABLED);
        }
        // Loyalty (CrazyPiece's own, see FactionLoyalty); nothing for the factions without it
        if (FactionLoyalty.usesLoyalty(current)) {
            d.valueLine(Component.translatable("gui.crazypiece.faction.loyalty"),
                    oneDecimal(stats.getLoyalty()) + " / " + (int) PlayerStats.MAX_LOYALTY, UiColors.TEXT);
            d.bar(stats.getLoyalty() / PlayerStats.MAX_LOYALTY, accent(current));
        }
        FactionRanks.Progress rank = FactionRanks.progress(stats);
        if (rank != null) {
            d.gap();
            renderRanks(d, rank, stats, accent(current));
        }
        d.end();
    }

    /**
     * All the ranks of the faction (FactionRanks: Void Century's chains, computed by CrazyPiece): those
     * reached in green, the current one in gold, the next one with its progress and, for some pirate
     * ranks, the raid Void Century also asks for.
     */
    private static void renderRanks(ScrollPanel d, FactionRanks.Progress progress, PlayerStats stats, int accent) {
        boolean byBounty = progress.chain().metric() == FactionRanks.Metric.BOUNTY;
        double value = byBounty ? stats.getBounty() : stats.getLoyalty();

        d.sectionTitle(Component.translatable("gui.crazypiece.faction.ranks"));
        for (FactionRanks.Rank rank : progress.chain().ranks()) {
            Component name = Component.translatable(rank.titleKey());
            if (rank == progress.current()) {
                d.bullet(Component.translatable("gui.crazypiece.faction.rank_current", name), UiColors.GOLD, UiColors.GOLD);
            } else if (value >= rank.requirement()) {
                d.bullet(name, UiColors.UNLOCKED, UiColors.UNLOCKED);
            } else {
                boolean isNext = rank == progress.next();
                d.bullet(Component.translatable(byBounty
                                ? "gui.crazypiece.faction.rank_bounty" : "gui.crazypiece.faction.rank_loyalty",
                                name, ClientNumberFormat.grouped(rank.requirement())),
                        UiColors.LOCKED_BORDER, isNext ? UiColors.TEXT : UiColors.TEXT_FAINT);
                if (isNext) {
                    d.bulletBar(value / rank.requirement(), accent);
                    if (rank.hasExtra()) {
                        d.text(Component.translatable(rank.extraKey()), UiColors.TEXT_MUTED);
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------
    // INFO panel: faction, race, fighting style
    // ------------------------------------------------------------------
    private void renderInfoPanel(GuiGraphics g, Player player) {
        String[] profile = MineMineNoMiBridge.isLoaded()
                ? CharacterProfilePage.readProfile(player)
                : new String[]{"—", "—", "—"};
        String[] labels = {"faction", "race", "fighting_style"};
        int[] accents = {COLOR_BOUNTY, 0xFF63B97A, COLOR_EXP};
        for (int i = 0; i < labels.length; i++) {
            drawValueCard(g, infoRow(i), accents[i],
                    Component.translatable("gui.crazypiece.stats.info." + labels[i]), profile[i]);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void removed() {
        super.removed();
        GuiScaleFit.restore();
    }
}
