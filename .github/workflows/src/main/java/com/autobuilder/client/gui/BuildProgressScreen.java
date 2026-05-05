package com.autobuilder.client.gui;

import com.autobuilder.common.build.BuildController;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Real-time build progress screen with HUD overlay
 */
public class BuildProgressScreen extends Screen {

    private BuildController buildController;
    private long startTime;

    public BuildProgressScreen() {
        super(Component.literal("Build Progress"));
        this.buildController = BuildController.getInstance();
        this.startTime = System.currentTimeMillis();
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // Semi-transparent background
        fill(guiGraphics, 0, 0, this.width, this.height, 0x00000000);

        // Progress bar at bottom
        int barWidth = 300;
        int barHeight = 40;
        int barX = this.width / 2 - barWidth / 2;
        int barY = this.height - 80;

        float progress = buildController.getProgress();

        // Background
        fill(guiGraphics, barX, barY, barX + barWidth, barY + barHeight, 0xFF1A1F3A);

        // Progress fill
        fill(guiGraphics, barX + 2, barY + 2,
            barX + 2 + (int)((barWidth - 4) * progress), barY + barHeight - 2,
            0xFF00D9FF);

        // Text
        String text = buildController.getBlocksPlaced() + " / " + buildController.getTotalBlocks() + " blocks";
        this.drawCenteredString(guiGraphics, this.font, text, this.width / 2, barY - 20, 0xFFE8F0FF);

        // Buttons
        if (buildController.getState() == BuildController.BuildState.BUILDING) {
            // Pause button
            fill(guiGraphics, barX, barY + barHeight + 20, barX + 90, barY + barHeight + 60, 0xFF7B4EFF);
            this.drawCenteredString(guiGraphics, this.font, "PAUSE", barX + 45, barY + barHeight + 35, 0xFFE8F0FF);

            // Stop button
            fill(guiGraphics, barX + 110, barY + barHeight + 20, barX + 200, barY + barHeight + 60, 0xFFCC0000);
            this.drawCenteredString(guiGraphics, this.font, "STOP", barX + 155, barY + barHeight + 35, 0xFFE8F0FF);
        } else if (buildController.getState() == BuildController.BuildState.PAUSED) {
            // Resume button
            fill(guiGraphics, barX, barY + barHeight + 20, barX + 90, barY + barHeight + 60, 0xFF00D966);
            this.drawCenteredString(guiGraphics, this.font, "RESUME", barX + 45, barY + barHeight + 35, 0xFFE8F0FF);

            // Stop button
            fill(guiGraphics, barX + 110, barY + barHeight + 20, barX + 200, barY + barHeight + 60, 0xFFCC0000);
            this.drawCenteredString(guiGraphics, this.font, "STOP", barX + 155, barY + barHeight + 35, 0xFFE8F0FF);
        }

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int barWidth = 300;
        int barHeight = 40;
        int barX = this.width / 2 - barWidth / 2;
        int barY = this.height - 80;

        // Pause/Resume button
        if (mouseX >= barX && mouseX < barX + 90 && mouseY >= barY + barHeight + 20 && mouseY < barY + barHeight + 60) {
            if (buildController.getState() == BuildController.BuildState.BUILDING) {
                buildController.pauseBuild();
            } else if (buildController.getState() == BuildController.BuildState.PAUSED) {
                buildController.resumeBuild();
            }
            return true;
        }

        // Stop button
        if (mouseX >= barX + 110 && mouseX < barX + 200 && mouseY >= barY + barHeight + 20 && mouseY < barY + barHeight + 60) {
            buildController.stopBuild();
            this.onClose();
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(null);
    }
}
