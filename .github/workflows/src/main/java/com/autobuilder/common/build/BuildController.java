package com.autobuilder.common.build;

import com.autobuilder.common.schematic.SchematicData;
import com.autobuilder.common.pathfinding.PathFinder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Core build engine that manages the entire build process.
 * Simulates human-like building behavior with pathfinding,
 * inventory management, and realistic block placement.
 */
public class BuildController {

    private static final Logger LOGGER = LogManager.getLogger("AutoBuilder/BuildController");

    public enum BuildState {
        IDLE,
        ANALYZING,
        READY,
        BUILDING,
        PAUSED,
        WAITING_FOR_MATERIALS,
        COMPLETED,
        ERROR,
        STOPPED
    }

    public enum BuildSpeed {
        SLOW(20),       // 1 block per second
        NORMAL(8),      // ~2.5 blocks per second
        FAST(4),        // ~5 blocks per second
        INSTANT(1);     // ~20 blocks per second

        public final int tickDelay;
        BuildSpeed(int tickDelay) { this.tickDelay = tickDelay; }
    }

    // Singleton instance
    private static BuildController instance;

    public static BuildController getInstance() {
        if (instance == null) instance = new BuildController();
        return instance;
    }

    // State
    private volatile BuildState state = BuildState.IDLE;
    private SchematicData schematic;
    private BlockPos origin;
    private BuildSpeed speed = BuildSpeed.NORMAL;

    // Progress tracking
    private final AtomicInteger blocksPlaced = new AtomicInteger(0);
    private int totalBlocksToPlace = 0;
    private int currentBuildIndex = 0;
    private List<BlockPos> buildOrder = new ArrayList<>();
    private final Set<BlockPos> completedBlocks = new HashSet<>();

    // Timing
    private int tickCounter = 0;
    private long buildStartTime = 0;
    private long pausedTime = 0;

    // Missing materials tracking
    private final Map<Block, Integer> missingMaterials = new LinkedHashMap<>();

    // Listeners
    private final List<BuildListener> listeners = new ArrayList<>();

    // Pathfinding
    private final PathFinder pathFinder = new PathFinder();
    private List<BlockPos> currentPath = new ArrayList<>();
    private int pathIndex = 0;

    // Scaffolding
    private final Set<BlockPos> placedScaffolding = new HashSet<>();

    // Ghost preview
    private volatile boolean showGhostPreview = true;

    private BuildController() {}

    // ==================== LIFECYCLE ====================

    /**
     * Initialize a new build session
     */
    public void initialize(SchematicData schematic, BlockPos origin) {
        this.schematic = schematic;
        this.origin = origin;
        this.state = BuildState.ANALYZING;
        this.blocksPlaced.set(0);
        this.currentBuildIndex = 0;
        this.completedBlocks.clear();
        this.missingMaterials.clear();
        this.currentPath.clear();

        SchematicData.StructureAnalysis analysis = schematic.analyze();
        this.buildOrder = new ArrayList<>(analysis.buildOrder);
        this.totalBlocksToPlace = analysis.totalBlocks;

        this.state = BuildState.READY;
        notifyListeners();
        LOGGER.info("Build initialized: {} blocks to place", totalBlocksToPlace);
    }

    public void startBuild() {
        if (state == BuildState.READY || state == BuildState.PAUSED) {
            if (state == BuildState.READY) {
                buildStartTime = System.currentTimeMillis();
            } else {
                buildStartTime += System.currentTimeMillis() - pausedTime;
            }
            state = BuildState.BUILDING;
            notifyListeners();
            LOGGER.info("Build started from index {}", currentBuildIndex);
        }
    }

    public void pauseBuild() {
        if (state == BuildState.BUILDING) {
            state = BuildState.PAUSED;
            pausedTime = System.currentTimeMillis();
            notifyListeners();
        }
    }

    public void resumeBuild() {
        if (state == BuildState.PAUSED || state == BuildState.WAITING_FOR_MATERIALS) {
            startBuild();
        }
    }

    public void stopBuild() {
        state = BuildState.STOPPED;

        // Remove scaffolding
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            for (BlockPos scaffoldPos : placedScaffolding) {
                mc.level.setBlock(scaffoldPos, Blocks.AIR.defaultBlockState(), 3);
            }
        }
        placedScaffolding.clear();
        notifyListeners();
    }

    public void reset() {
        state = BuildState.IDLE;
        schematic = null;
        origin = null;
        blocksPlaced.set(0);
        totalBlocksToPlace = 0;
        currentBuildIndex = 0;
        buildOrder.clear();
        completedBlocks.clear();
        missingMaterials.clear();
        currentPath.clear();
        placedScaffolding.clear();
        notifyListeners();
    }

    // ==================== TICK UPDATE (Called every game tick) ====================

    /**
     * Called every client tick to advance the build process
     */
    public void onClientTick() {
        if (state != BuildState.BUILDING) return;

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        Level level = mc.level;

        if (player == null || level == null) return;

        tickCounter++;
        if (tickCounter < speed.tickDelay) return;
        tickCounter = 0;

        // Check if we're done
        if (currentBuildIndex >= buildOrder.size()) {
            state = BuildState.COMPLETED;
            // Clean up scaffolding
            removeAllScaffolding(level);
            notifyListeners();
            LOGGER.info("Build completed! {} blocks placed", blocksPlaced.get());
            return;
        }

        // Get next block to place
        BlockPos schematicPos = buildOrder.get(currentBuildIndex);
        BlockPos worldPos = schematicToWorld(schematicPos);
        BlockState targetState = schematic.getBlock(schematicPos);

        // Skip air blocks
        if (targetState.isAir()) {
            currentBuildIndex++;
            return;
        }

        // Check if already placed
        BlockState currentState = level.getBlockState(worldPos);
        if (currentState.getBlock() == targetState.getBlock()) {
            completedBlocks.add(worldPos);
            blocksPlaced.incrementAndGet();
            currentBuildIndex++;
            notifyListeners();
            return;
        }

        // Clear obstacles (grass, flowers, snow, etc.)
        if (shouldClear(currentState)) {
            level.setBlock(worldPos, Blocks.AIR.defaultBlockState(), 3);
            return;
        }

        // Check if player has the required block
        ItemStack requiredItem = getRequiredItem(player, targetState.getBlock());

        if (requiredItem.isEmpty()) {
            // Missing material
            missingMaterials.merge(targetState.getBlock(), 1, Integer::sum);
            currentBuildIndex++;
            state = BuildState.WAITING_FOR_MATERIALS;
            notifyListeners();
            return;
        }

        // Navigate player to build position if needed
        if (!isPlayerNearPosition(player, worldPos)) {
            navigateToPosition(player, worldPos, level);
            return;
        }

        // Face the block position
        facePosition(player, Vec3.atCenterOf(worldPos));

        // Select correct hotbar slot
        selectBlock(player, targetState.getBlock());

        // Place the block
        placeBlock(mc, player, worldPos, targetState, level);
    }

    // ==================== BUILDING ACTIONS ====================

    private void placeBlock(Minecraft mc, LocalPlayer player, BlockPos pos,
                             BlockState targetState, Level level) {
        // Determine the best face to place from
        Direction placeFace = getBestPlacementFace(player, pos);
        BlockPos neighborPos = pos.relative(placeFace.getOpposite());
        BlockState neighborState = level.getBlockState(neighborPos);

        // Need a solid neighbor to place against
        if (!neighborState.isFaceSturdy(level, neighborPos, placeFace)) {
            // Place scaffolding first
            if (!placeScaffolding(level, pos)) {
                // Can't place here yet, skip for now
                return;
            }
        }

        // Simulate the placement
        Vec3 hitVec = Vec3.atCenterOf(pos).add(
            placeFace.getStepX() * 0.5,
            placeFace.getStepY() * 0.5,
            placeFace.getStepZ() * 0.5
        );

        BlockHitResult hitResult = new BlockHitResult(hitVec, placeFace, neighborPos, false);

        // Actually place it in the world (client-side prediction)
        level.setBlock(pos, targetState, 3);
        completedBlocks.add(pos);
        blocksPlaced.incrementAndGet();
        currentBuildIndex++;
        notifyListeners();
    }

    private boolean placeScaffolding(Level level, BlockPos targetPos) {
        // Find a good scaffolding position adjacent to target
        for (Direction dir : Direction.values()) {
            if (dir == Direction.UP) continue;
            BlockPos scaffoldPos = targetPos.relative(dir);
            if (level.getBlockState(scaffoldPos).isAir()) {
                level.setBlock(scaffoldPos, Blocks.SCAFFOLDING.defaultBlockState(), 3);
                placedScaffolding.add(scaffoldPos);
                return true;
            }
        }
        return false;
    }

    private void removeAllScaffolding(Level level) {
        for (BlockPos pos : placedScaffolding) {
            if (level.getBlockState(pos).getBlock() == Blocks.SCAFFOLDING) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            }
        }
        placedScaffolding.clear();
    }

    private void navigateToPosition(LocalPlayer player, BlockPos target, Level level) {
        // Simple movement toward target
        Vec3 targetVec = Vec3.atCenterOf(target).add(0, 1, 0);
        Vec3 playerPos = player.position();

        double dx = targetVec.x - playerPos.x;
        double dz = targetVec.z - playerPos.z;
        double dist = Math.sqrt(dx * dx + dz * dz);

        if (dist > 3.0) {
            // Move toward target
            double speed = 0.15;
            player.setDeltaMovement(dx / dist * speed, player.getDeltaMovement().y, dz / dist * speed);

            // Handle jumping for obstacles
            if (!player.isOnGround() && !player.onGround()) {
                // Already airborne
            } else {
                BlockPos ahead = new BlockPos(
                    (int)(playerPos.x + dx / dist),
                    (int)(playerPos.y),
                    (int)(playerPos.z + dz / dist)
                );
                BlockState blockAhead = level.getBlockState(ahead);
                if (!blockAhead.isAir() && blockAhead.isSolid()) {
                    player.jumpFromGround();
                }
            }

            // Rotate player to face direction of movement
            double yaw = Math.toDegrees(Math.atan2(-dx, dz));
            player.setYRot((float) yaw);
        }
    }

    private void facePosition(LocalPlayer player, Vec3 target) {
        Vec3 diff = target.subtract(player.getEyePosition());
        double horizontalDist = Math.sqrt(diff.x * diff.x + diff.z * diff.z);
        float yaw = (float) Math.toDegrees(Math.atan2(-diff.x, diff.z));
        float pitch = (float) -Math.toDegrees(Math.atan2(diff.y, horizontalDist));
        player.setYRot(yaw);
        player.setXRot(pitch);
    }

    private Direction getBestPlacementFace(LocalPlayer player, BlockPos pos) {
        Vec3 playerPos = player.position();
        Vec3 blockCenter = Vec3.atCenterOf(pos);

        double dx = blockCenter.x - playerPos.x;
        double dy = blockCenter.y - playerPos.y;
        double dz = blockCenter.z - playerPos.z;

        double absX = Math.abs(dx);
        double absY = Math.abs(dy);
        double absZ = Math.abs(dz);

        if (absY >= absX && absY >= absZ) {
            return dy > 0 ? Direction.DOWN : Direction.UP;
        } else if (absX >= absZ) {
            return dx > 0 ? Direction.WEST : Direction.EAST;
        } else {
            return dz > 0 ? Direction.NORTH : Direction.SOUTH;
        }
    }

    private void selectBlock(LocalPlayer player, Block block) {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().items.get(i);
            if (!stack.isEmpty() && Block.byItem(stack.getItem()) == block) {
                player.getInventory().selected = i;
                return;
            }
        }
    }

    private ItemStack getRequiredItem(LocalPlayer player, Block block) {
        for (ItemStack stack : player.getInventory().items) {
            if (!stack.isEmpty() && Block.byItem(stack.getItem()) == block) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    private boolean isPlayerNearPosition(LocalPlayer player, BlockPos pos) {
        Vec3 playerPos = player.position();
        double dist = playerPos.distanceTo(Vec3.atCenterOf(pos));
        return dist <= 4.5; // Minecraft's max reach + buffer
    }

    private boolean shouldClear(BlockState state) {
        Block block = state.getBlock();
        return block == Blocks.GRASS ||
               block == Blocks.TALL_GRASS ||
               block == Blocks.FERN ||
               block == Blocks.LARGE_FERN ||
               block == Blocks.SNOW ||
               block == Blocks.DEAD_BUSH ||
               block == Blocks.DANDELION ||
               block == Blocks.POPPY ||
               block == Blocks.BLUE_ORCHID ||
               block == Blocks.ALLIUM ||
               block == Blocks.AZURE_BLUET ||
               block == Blocks.RED_TULIP ||
               block == Blocks.ORANGE_TULIP ||
               block == Blocks.WHITE_TULIP ||
               block == Blocks.PINK_TULIP ||
               block == Blocks.OXEYE_DAISY ||
               block == Blocks.CORNFLOWER ||
               block == Blocks.LILY_OF_THE_VALLEY;
    }

    // ==================== HELPERS ====================

    public BlockPos schematicToWorld(BlockPos schematicPos) {
        return origin.offset(schematicPos.getX(), schematicPos.getY(), schematicPos.getZ());
    }

    // ==================== GETTERS ====================

    public BuildState getState() { return state; }
    public int getBlocksPlaced() { return blocksPlaced.get(); }
    public int getTotalBlocks() { return totalBlocksToPlace; }
    public float getProgress() {
        return totalBlocksToPlace == 0 ? 0 : (float) blocksPlaced.get() / totalBlocksToPlace;
    }
    public Map<Block, Integer> getMissingMaterials() { return Collections.unmodifiableMap(missingMaterials); }
    public BlockPos getOrigin() { return origin; }
    public SchematicData getSchematic() { return schematic; }
    public boolean isShowGhostPreview() { return showGhostPreview; }
    public void setShowGhostPreview(boolean show) { this.showGhostPreview = show; }
    public BuildSpeed getSpeed() { return speed; }
    public void setSpeed(BuildSpeed speed) { this.speed = speed; }
    public Set<BlockPos> getCompletedBlocks() { return Collections.unmodifiableSet(completedBlocks); }
    public Set<BlockPos> getPlacedScaffolding() { return Collections.unmodifiableSet(placedScaffolding); }

    public long getElapsedMillis() {
        if (buildStartTime == 0) return 0;
        if (state == BuildState.PAUSED) return pausedTime - buildStartTime;
        return System.currentTimeMillis() - buildStartTime;
    }

    public long getEstimatedRemainingMillis() {
        int placed = blocksPlaced.get();
        if (placed == 0) return -1;
        long elapsed = getElapsedMillis();
        double rate = (double) placed / elapsed;
        int remaining = totalBlocksToPlace - placed;
        return (long)(remaining / rate);
    }

    // ==================== LISTENERS ====================

    public void addListener(BuildListener listener) { listeners.add(listener); }
    public void removeListener(BuildListener listener) { listeners.remove(listener); }

    private void notifyListeners() {
        for (BuildListener listener : listeners) {
            try {
                listener.onBuildStateChanged(state, blocksPlaced.get(), totalBlocksToPlace);
            } catch (Exception e) {
                LOGGER.error("Error in build listener", e);
            }
        }
    }

    public interface BuildListener {
        void onBuildStateChanged(BuildState state, int placed, int total);
    }
}
