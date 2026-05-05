package com.autobuilder.client.gui;

import com.autobuilder.common.schematic.SchematicData;
import com.autobuilder.common.schematic.SchematicParser;
import com.autobuilder.common.schematic.SchematicParseException;
import com.autobuilder.common.build.BuildController;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/**
 * Premium GUI for AutoBuilder with modern, futuristic design
 */
public class AutoBuilderScreen extends Screen {

    private static final Logger LOGGER = LogManager.getLogger("AutoBuilder/GUI");

    private enum ScreenMode {
        HOMEPAGE,
        UPLOAD,
        ANALYSIS,
        PLACEMENT,
        BUILDING
    }

    private ScreenMode currentMode = ScreenMode.HOMEPAGE;
    private SchematicData loadedSchematic;
    private SchematicData.StructureAnalysis analysis;
    private BuildController buildController = BuildController.getInstance();

    // File upload
    private File selectedFile;
    private String uploadStatus = "Drag & drop a schematic file or click to browse";

    // Placement coordinates
    private CoordinateField corner1X, corner1Y, corner1Z;
    private CoordinateField corner2X, corner2Y, corner2Z;

    // Colors (premium dark theme)
    private static final int COLOR_BG = 0xFF0A0E27;
    private static final int COLOR_ACCENT = 0xFF00D9FF;
    private static final int COLOR_SECONDARY = 0xFF7B4EFF;
    private static final int COLOR_SUCCESS = 0xFF00D966;
    private static final int COLOR_TEXT = 0xFFE8F0FF;
    private static final int COLOR_TEXT_DARK = 0xFF8AA1C7;

    public AutoBuilderScreen() {
        super(Component.literal("AutoBuilder"));
    }

    @Override
    protected void init() {
        super.init();
        this.clearWidgets();
        this.clearFocus();

        switch (currentMode) {
            case HOMEPAGE -> initHomepage();
            case UPLOAD -> initUpload();
            case ANALYSIS -> initAnalysis();
            case PLACEMENT -> initPlacement();
            case BUILDING -> initBuilding();
        }
    }

    private void initHomepage() {
        // Title
        // Upload button
        this.addRenderableWidget(new ModernButton(
            this.width / 2 - 100, this.height / 2 - 20,
            200, 50, Component.literal("📂 Upload Schematic"),
            btn -> currentMode = ScreenMode.UPLOAD,
            COLOR_ACCENT, COLOR_SECONDARY
        ));

        // Recent files button (placeholder)
        this.addRenderableWidget(new ModernButton(
            this.width / 2 - 100, this.height / 2 + 50,
            200, 50, Component.literal("Recent Files"),
            btn -> {}, COLOR_SECONDARY, 0xFF5A3A8C
        ));
    }

    private void initUpload() {
        // Back button
        this.addRenderableWidget(new ModernButton(
            20, 20, 100, 40, Component.literal("← Back"),
            btn -> currentMode = ScreenMode.HOMEPAGE,
            COLOR_TEXT_DARK, COLOR_TEXT
        ));

        // Upload area
        this.addRenderableWidget(new ModernButton(
            this.width / 2 - 150, this.height / 2 - 80,
            300, 160, Component.literal("📥 Drag & Drop\nSchematic File"),
            btn -> {
                // Open file browser
                openFileDialog();
            },
            COLOR_ACCENT, COLOR_SECONDARY
        ));

        // File path display
        if (selectedFile != null) {
            this.addRenderableWidget(new ModernButton(
                this.width / 2 - 150, this.height / 2 + 100,
                300, 60, Component.literal("✓ " + selectedFile.getName() + "\n\nAnalyzing..."),
                btn -> {}, COLOR_SUCCESS, COLOR_ACCENT
            ));

            // Auto-proceed to analysis
            analyzeSchematic();
        }
    }

    private void initAnalysis() {
        if (analysis == null) return;

        // Back button
        this.addRenderableWidget(new ModernButton(
            20, 20, 100, 40, Component.literal("← Back"),
            btn -> {
                currentMode = ScreenMode.UPLOAD;
                loadedSchematic = null;
                analysis = null;
            },
            COLOR_TEXT_DARK, COLOR_TEXT
        ));

        // Analysis info display (centered)
        int x = this.width / 2 - 200;
        int y = 100;

        this.addRenderableWidget(new AnalysisPanel(
            x, y, 400, 250,
            analysis
        ));

        // Build button
        this.addRenderableWidget(new ModernButton(
            this.width / 2 - 100, this.height - 100,
            200, 50, Component.literal("▶ BUILD"),
            btn -> currentMode = ScreenMode.PLACEMENT,
            COLOR_SUCCESS, COLOR_ACCENT
        ));
    }

    private void initPlacement() {
        // Back button
        this.addRenderableWidget(new ModernButton(
            20, 20, 100, 40, Component.literal("← Back"),
            btn -> currentMode = ScreenMode.ANALYSIS,
            COLOR_TEXT_DARK, COLOR_TEXT
        ));

        // Coordinate input title
        this.drawCenteredString(this.font, "Define Build Area", this.width / 2, 80, COLOR_ACCENT);

        // Corner 1
        int startX = this.width / 2 - 250;
        int y = 130;

        this.drawString(this.font, "Corner 1", startX, y, COLOR_TEXT);
        corner1X = new CoordinateField(startX, y + 25, 60, 30, "X");
        corner1Y = new CoordinateField(startX + 70, y + 25, 60, 30, "Y");
        corner1Z = new CoordinateField(startX + 140, y + 25, 60, 30, "Z");

        this.addRenderableWidget(corner1X);
        this.addRenderableWidget(corner1Y);
        this.addRenderableWidget(corner1Z);

        // Corner 2
        y += 80;
        this.drawString(this.font, "Corner 2", startX, y, COLOR_TEXT);
        corner2X = new CoordinateField(startX, y + 25, 60, 30, "X");
        corner2Y = new CoordinateField(startX + 70, y + 25, 60, 30, "Y");
        corner2Z = new CoordinateField(startX + 140, y + 25, 60, 30, "Z");

        this.addRenderableWidget(corner2X);
        this.addRenderableWidget(corner2Y);
        this.addRenderableWidget(corner2Z);

        // Start button
        this.addRenderableWidget(new ModernButton(
            this.width / 2 - 100, this.height - 100,
            200, 50, Component.literal("▶ START BUILD"),
            btn -> {
                if (corner1X.getValue() != null && corner1Y.getValue() != null) {
                    net.minecraft.core.BlockPos origin = new net.minecraft.core.BlockPos(
                        corner1X.getValue(), corner1Y.getValue(), corner1Z.getValue()
                    );
                    buildController.initialize(loadedSchematic, origin);
                    buildController.startBuild();
                    currentMode = ScreenMode.BUILDING;
                }
            },
            COLOR_SUCCESS, COLOR_ACCENT
        ));
    }

    private void initBuilding() {
        // This will be shown via the BuildingProgressScreen
        this.onClose();
    }

    private void openFileDialog() {
        // Simplified: In a real mod, this would open a file browser
        // For now, we'll look for schematics in the world saves folder
        File schematicsDir = new File("schematics");
        if (schematicsDir.exists() && schematicsDir.isDirectory()) {
            File[] files = schematicsDir.listFiles((dir, name) ->
                name.endsWith(".schem") || name.endsWith(".litematic") || name.endsWith(".schematic")
            );
            if (files != null && files.length > 0) {
                selectedFile = files[0];
            }
        }
    }

    private void analyzeSchematic() {
        if (selectedFile == null) return;

        try {
            byte[] data = Files.readAllBytes(selectedFile.toPath());
            loadedSchematic = SchematicParser.parseBytes(data, selectedFile.getName());
            analysis = loadedSchematic.analyze();

            // Auto-transition to analysis screen
            this.init();
            currentMode = ScreenMode.ANALYSIS;

            LOGGER.info("Schematic loaded: {} blocks", analysis.totalBlocks);
        } catch (SchematicParseException | IOException e) {
            LOGGER.error("Failed to load schematic", e);
            uploadStatus = "Error: " + e.getMessage();
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // Background with gradient
        fill(guiGraphics, 0, 0, this.width, this.height, COLOR_BG);

        // Decorative accent line at top
        fill(guiGraphics, 0, 0, this.width, 2, COLOR_ACCENT);

        // Title
        this.drawCenteredString(guiGraphics.pose().last().pose(), this.font,
            "✨ AutoBuilder", this.width / 2, 40, COLOR_ACCENT);

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(null);
    }

    // ==================== CUSTOM WIDGETS ====================

    private static class ModernButton extends net.minecraft.client.gui.components.Button {
        private final int accentColor;
        private final int secondaryColor;
        private boolean hovered = false;

        public ModernButton(int x, int y, int width, int height, Component message,
                           OnPress onPress, int accentColor, int secondaryColor) {
            super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
            this.accentColor = accentColor;
            this.secondaryColor = secondaryColor;
        }

        @Override
        public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            hovered = this.isHovered();

            // Background with gradient effect
            int bgColor = hovered ? accentColor : secondaryColor;
            fill(guiGraphics, this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height, bgColor);

            // Border
            int borderColor = accentColor;
            fill(guiGraphics, this.getX(), this.getY(), this.getX() + this.width, this.getY() + 2, borderColor);

            // Text
            int textColor = hovered ? COLOR_BG : COLOR_TEXT;
            this.drawCenteredString(guiGraphics, this.getFont(), this.getMessage(),
                this.getX() + this.width / 2, this.getY() + this.height / 2 - 4, textColor);
        }
    }

    private static class CoordinateField extends net.minecraft.client.gui.components.EditBox {
        private final String label;
        private Integer value;

        public CoordinateField(int x, int y, int width, int height, String label) {
            super(null, x, y, width, height, Component.literal(label));
            this.label = label;
            this.setMaxLength(6);
        }

        public Integer getValue() {
            try {
                if (!this.getValue().isEmpty()) {
                    return Integer.parseInt(this.getValue());
                }
            } catch (NumberFormatException e) {
                // Invalid input
            }
            return null;
        }
    }

    private static class AnalysisPanel extends net.minecraft.client.gui.components.AbstractWidget {
        private final SchematicData.StructureAnalysis analysis;

        public AnalysisPanel(int x, int y, int width, int height, SchematicData.StructureAnalysis analysis) {
            super(x, y, width, height, Component.literal("Analysis"));
            this.analysis = analysis;
        }

        @Override
        protected void updateWidgetNarration(net.minecraft.client.gui.narration.NarrationElementOutput output) {}

        @Override
        public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            // Panel background
            fill(guiGraphics, this.getX(), this.getY(), this.getX() + this.width, this.getY() + this.height, 0xFF1A1F3A);

            // Border
            fill(guiGraphics, this.getX(), this.getY(), this.getX() + this.width, this.getY() + 2, COLOR_ACCENT);

            // Text content (simplified)
            int textY = this.getY() + 20;
            int textX = this.getX() + 20;

            guiGraphics.drawString(null, "📦 Total Blocks: " + analysis.totalBlocks, textX, textY, COLOR_TEXT);
            textY += 30;
            guiGraphics.drawString(null, "📐 Dimensions: " + analysis.getFormattedDimensions(), textX, textY, COLOR_TEXT);
            textY += 30;
            guiGraphics.drawString(null, "🧱 Block Types: " + analysis.getUniqueBlockTypes(), textX, textY, COLOR_TEXT);
            textY += 30;
            guiGraphics.drawString(null, "⏱️ Est. Time: " + analysis.getFormattedBuildTime(), textX, textY, COLOR_SUCCESS);
        }
    }
}
