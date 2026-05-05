package com.autobuilder.common.schematic;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.*;

/**
 * Immutable data container for a parsed schematic structure.
 * Contains all block data, analysis results, and build metadata.
 */
public class SchematicData {

    private final int width;
    private final int height;
    private final int length;
    private final BlockState[][][] blocks;
    private final List<BlockEntityData> blockEntities;
    private final String format;

    // Analysis cache
    private StructureAnalysis cachedAnalysis;

    public SchematicData(int width, int height, int length, BlockState[][][] blocks,
                         List<BlockEntityData> blockEntities, String format) {
        this.width = width;
        this.height = height;
        this.length = length;
        this.blocks = blocks;
        this.blockEntities = Collections.unmodifiableList(blockEntities);
        this.format = format;
    }

    // ==================== ANALYSIS ====================

    /**
     * Perform comprehensive structure analysis (cached)
     */
    public StructureAnalysis analyze() {
        if (cachedAnalysis == null) {
            cachedAnalysis = performAnalysis();
        }
        return cachedAnalysis;
    }

    private StructureAnalysis performAnalysis() {
        int totalBlocks = 0;
        int airBlocks = 0;
        Map<BlockState, Integer> blockCounts = new LinkedHashMap<>();
        List<BlockPos> buildOrder = new ArrayList<>();

        // Count blocks and determine build order (bottom-up, gravity-aware)
        // Layer 0 first, then layer 1, etc.
        for (int y = 0; y < height; y++) {
            for (int z = 0; z < length; z++) {
                for (int x = 0; x < width; x++) {
                    BlockState state = getBlock(x, y, z);
                    if (state == null || state.isAir()) {
                        airBlocks++;
                        continue;
                    }
                    totalBlocks++;
                    blockCounts.merge(state, 1, Integer::sum);
                    buildOrder.add(new BlockPos(x, y, z));
                }
            }
        }

        // Sort build order - gravity-affected blocks (sand, gravel) last within each layer
        buildOrder.sort((a, b) -> {
            int yComp = Integer.compare(a.getY(), b.getY());
            if (yComp != 0) return yComp;
            BlockState stateA = getBlock(a.getX(), a.getY(), a.getZ());
            BlockState stateB = getBlock(b.getX(), b.getY(), b.getZ());
            boolean aGravity = isGravityBlock(stateA);
            boolean bGravity = isGravityBlock(stateB);
            if (aGravity != bGravity) return aGravity ? 1 : -1;
            return 0;
        });

        // Estimate build time (roughly 1 second per 2 blocks at normal speed)
        long estimatedSeconds = totalBlocks / 2L;

        return new StructureAnalysis(
            totalBlocks,
            airBlocks,
            width, height, length,
            Collections.unmodifiableMap(blockCounts),
            Collections.unmodifiableList(buildOrder),
            estimatedSeconds,
            format
        );
    }

    private boolean isGravityBlock(BlockState state) {
        if (state == null) return false;
        return state.getBlock() == Blocks.SAND ||
               state.getBlock() == Blocks.RED_SAND ||
               state.getBlock() == Blocks.GRAVEL ||
               state.getBlock() == Blocks.ANVIL ||
               state.getBlock() == Blocks.CHIPPED_ANVIL ||
               state.getBlock() == Blocks.DAMAGED_ANVIL;
    }

    // ==================== TRANSFORMATION ====================

    /**
     * Rotate the structure 90 degrees clockwise (viewed from above)
     */
    public SchematicData rotate90() {
        int newWidth = length;
        int newLength = width;
        BlockState[][][] rotated = new BlockState[newWidth][height][newLength];

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                for (int z = 0; z < length; z++) {
                    rotated[z][y][newLength - 1 - x] = getBlock(x, y, z);
                }
            }
        }

        cachedAnalysis = null; // Invalidate cache
        return new SchematicData(newWidth, height, newLength, rotated, blockEntities, format);
    }

    /**
     * Mirror the structure along the X axis
     */
    public SchematicData mirrorX() {
        BlockState[][][] mirrored = new BlockState[width][height][length];

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                for (int z = 0; z < length; z++) {
                    mirrored[width - 1 - x][y][z] = getBlock(x, y, z);
                }
            }
        }

        cachedAnalysis = null;
        return new SchematicData(width, height, length, mirrored, blockEntities, format);
    }

    /**
     * Mirror the structure along the Z axis
     */
    public SchematicData mirrorZ() {
        BlockState[][][] mirrored = new BlockState[width][height][length];

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                for (int z = 0; z < length; z++) {
                    mirrored[x][y][length - 1 - z] = getBlock(x, y, z);
                }
            }
        }

        cachedAnalysis = null;
        return new SchematicData(width, height, length, mirrored, blockEntities, format);
    }

    // ==================== GETTERS ====================

    public BlockState getBlock(int x, int y, int z) {
        if (x < 0 || x >= width || y < 0 || y >= height || z < 0 || z >= length) {
            return Blocks.AIR.defaultBlockState();
        }
        BlockState state = blocks[x][y][z];
        return state != null ? state : Blocks.AIR.defaultBlockState();
    }

    public BlockState getBlock(BlockPos pos) {
        return getBlock(pos.getX(), pos.getY(), pos.getZ());
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public int getLength() { return length; }
    public List<BlockEntityData> getBlockEntities() { return blockEntities; }
    public String getFormat() { return format; }

    // ==================== NESTED CLASSES ====================

    public static class BlockEntityData {
        public final BlockPos pos;
        public final CompoundTag nbt;

        public BlockEntityData(BlockPos pos, CompoundTag nbt) {
            this.pos = pos;
            this.nbt = nbt;
        }
    }

    public static class StructureAnalysis {
        public final int totalBlocks;
        public final int airBlocks;
        public final int width;
        public final int height;
        public final int length;
        public final Map<BlockState, Integer> blockCounts;
        public final List<BlockPos> buildOrder;
        public final long estimatedBuildSeconds;
        public final String format;

        public StructureAnalysis(int totalBlocks, int airBlocks, int width, int height, int length,
                                  Map<BlockState, Integer> blockCounts, List<BlockPos> buildOrder,
                                  long estimatedBuildSeconds, String format) {
            this.totalBlocks = totalBlocks;
            this.airBlocks = airBlocks;
            this.width = width;
            this.height = height;
            this.length = length;
            this.blockCounts = blockCounts;
            this.buildOrder = buildOrder;
            this.estimatedBuildSeconds = estimatedBuildSeconds;
            this.format = format;
        }

        public String getFormattedDimensions() {
            return width + "W × " + height + "H × " + length + "L";
        }

        public String getFormattedBuildTime() {
            if (estimatedBuildSeconds < 60) return estimatedBuildSeconds + "s";
            if (estimatedBuildSeconds < 3600) return (estimatedBuildSeconds / 60) + "m " + (estimatedBuildSeconds % 60) + "s";
            return (estimatedBuildSeconds / 3600) + "h " + ((estimatedBuildSeconds % 3600) / 60) + "m";
        }

        public int getUniqueBlockTypes() {
            return blockCounts.size();
        }
    }
}
