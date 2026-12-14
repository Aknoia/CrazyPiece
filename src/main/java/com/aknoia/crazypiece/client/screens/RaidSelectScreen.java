package com.aknoia.crazypiece.client.screens;

import com.aknoia.crazypiece.arena.BossSummon;
import com.aknoia.crazypiece.arena.BossSummoner;
import com.aknoia.crazypiece.arena.RaidType;
import com.aknoia.crazypiece.client.gui.GuiScaleFit;
import com.aknoia.crazypiece.network.ModNetwork;
import com.aknoia.crazypiece.network.packets.PacketStartRaid;
import com.aknoia.crazypiece.network.packets.PacketSummonBoss;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Screen opened by the arena key. Left: every {@link RaidType}, played in the arena. Right: every
 * {@link BossSummon}, summoned where the player stands after {@link BossSummoner#DELAY_SECONDS}.
 */
public class RaidSelectScreen extends Screen {
    /** Smallest size, in GUI pixels, the screen needs: below it the GUI scale is lowered (see {@link GuiScaleFit}). */
    private static final int MIN_FIT_WIDTH = 440;
    private static final int MIN_FIT_HEIGHT = 200;

    private static final int BUTTON_WIDTH = 200;
    private static final int BUTTON_HEIGHT = 20;
    private static final int BUTTON_GAP = 4;
    private static final int COLUMN_GAP = 10;
    private static final int TITLE_COLOR = 0xFFFFFF;
    private static final int HEADING_COLOR = 0xFFD37F;
    private static final int HINT_COLOR = 0xA0A0A0;

    private int startY;
    private int leftX;
    private int rightX;

    public RaidSelectScreen() {
        super(Component.translatable("gui.crazypiece.raid_select.title"));
    }

    @Override
    protected void init() {
        GuiScaleFit.fit(this, MIN_FIT_WIDTH, MIN_FIT_HEIGHT);
        RaidType[] raids = RaidType.values();
        BossSummon[] summons = BossSummon.values();
        int rows = Math.max(raids.length, summons.length);
        startY = this.height / 2 - (rows * (BUTTON_HEIGHT + BUTTON_GAP)) / 2 + 10;
        leftX = this.width / 2 - COLUMN_GAP / 2 - BUTTON_WIDTH;
        rightX = this.width / 2 + COLUMN_GAP / 2;

        for (int i = 0; i < raids.length; i++) {
            final int id = i;
            addRenderableWidget(Button.builder(Component.translatable(raids[i].translationKey()), b -> {
                ModNetwork.CHANNEL.sendToServer(new PacketStartRaid(id));
                this.onClose();
            }).bounds(leftX, rowY(i), BUTTON_WIDTH, BUTTON_HEIGHT).build());
        }

        for (int i = 0; i < summons.length; i++) {
            final int id = i;
            Button button = addRenderableWidget(Button.builder(Component.translatable(summons[i].translationKey()), b -> {
                ModNetwork.CHANNEL.sendToServer(new PacketSummonBoss(id));
                this.onClose();
            }).bounds(rightX, rowY(i), BUTTON_WIDTH, BUTTON_HEIGHT).build());
            if (!summons[i].isAvailable()) {
                button.active = false;
                button.setTooltip(Tooltip.create(Component.translatable("gui.crazypiece.raid_select.summon_missing")));
            }
        }
    }

    private int rowY(int row) {
        return startY + row * (BUTTON_HEIGHT + BUTTON_GAP);
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(gfx);
        gfx.drawCenteredString(this.font, this.title, this.width / 2, startY - 34, TITLE_COLOR);
        gfx.drawCenteredString(this.font, Component.translatable("gui.crazypiece.raid_select.arena"),
                leftX + BUTTON_WIDTH / 2, startY - 14, HEADING_COLOR);
        gfx.drawCenteredString(this.font, Component.translatable("gui.crazypiece.raid_select.summon", BossSummoner.DELAY_SECONDS),
                rightX + BUTTON_WIDTH / 2, startY - 14, HEADING_COLOR);
        int rows = Math.max(RaidType.values().length, BossSummon.values().length);
        gfx.drawCenteredString(this.font, Component.translatable("gui.crazypiece.raid_select.summon_hint"),
                this.width / 2, rowY(rows) + 6, HINT_COLOR);
        super.render(gfx, mouseX, mouseY, partialTick);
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