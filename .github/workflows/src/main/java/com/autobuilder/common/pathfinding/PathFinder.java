package com.autobuilder.common.pathfinding;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.*;

/**
 * A* pathfinding algorithm for navigation around obstacles
 */
public class PathFinder {

    private static final int MAX_ITERATIONS = 5000;

    public List<BlockPos> findPath(BlockPos start, BlockPos goal, Level level) {
        if (level == null) return new ArrayList<>();

        PriorityQueue<Node> openSet = new PriorityQueue<>(Comparator.comparingDouble(n -> n.fCost));
        Map<BlockPos, Node> allNodes = new HashMap<>();
        Set<BlockPos> closedSet = new HashSet<>();

        Node startNode = new Node(start, null, 0, heuristic(start, goal));
        allNodes.put(start, startNode);
        openSet.add(startNode);

        int iterations = 0;
        while (!openSet.isEmpty() && iterations++ < MAX_ITERATIONS) {
            Node current = openSet.poll();

            if (current.pos.equals(goal)) {
                return reconstructPath(current);
            }

            closedSet.add(current.pos);

            for (BlockPos neighbor : getNeighbors(current.pos, level)) {
                if (closedSet.contains(neighbor)) continue;

                double tentativeGCost = current.gCost + current.pos.distManhattan(neighbor);

                Node neighborNode = allNodes.computeIfAbsent(neighbor,
                    pos -> new Node(pos, null, Double.MAX_VALUE, heuristic(pos, goal)));

                if (tentativeGCost < neighborNode.gCost) {
                    neighborNode.parent = current;
                    neighborNode.gCost = tentativeGCost;
                    neighborNode.fCost = neighborNode.gCost + neighborNode.hCost;

                    if (!openSet.contains(neighborNode)) {
                        openSet.add(neighborNode);
                    }
                }
            }
        }

        return new ArrayList<>(); // No path found
    }

    private List<BlockPos> getNeighbors(BlockPos pos, Level level) {
        List<BlockPos> neighbors = new ArrayList<>();
        int[][] offsets = {
            {1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1},
            {1, 1, 0}, {-1, 1, 0}, {1, -1, 0}, {-1, -1, 0},
            {0, 1, 0}, {0, -1, 0}
        };

        for (int[] off : offsets) {
            BlockPos neighbor = pos.offset(off[0], off[1], off[2]);
            if (isWalkable(neighbor, level)) {
                neighbors.add(neighbor);
            }
        }

        return neighbors;
    }

    private boolean isWalkable(BlockPos pos, Level level) {
        if (!level.isLoaded(pos)) return false;

        BlockState state = level.getBlockState(pos);
        BlockState below = level.getBlockState(pos.below());

        // Can't walk through solid blocks (except water)
        if (state.isSolid() && state.getBlock() != Blocks.WATER) return false;

        // Must have solid ground below
        if (!below.isSolid() && below.getBlock() != Blocks.WATER) return false;

        // Avoid lava
        if (state.getBlock() == Blocks.LAVA) return false;

        return true;
    }

    private double heuristic(BlockPos a, BlockPos b) {
        return a.distManhattan(b);
    }

    private List<BlockPos> reconstructPath(Node node) {
        List<BlockPos> path = new ArrayList<>();
        while (node != null) {
            path.add(0, node.pos);
            node = node.parent;
        }
        return path;
    }

    private static class Node {
        BlockPos pos;
        Node parent;
        double gCost;
        double hCost;
        double fCost;

        Node(BlockPos pos, Node parent, double gCost, double hCost) {
            this.pos = pos;
            this.parent = parent;
            this.gCost = gCost;
            this.hCost = hCost;
            this.fCost = gCost + hCost;
        }
    }
}
