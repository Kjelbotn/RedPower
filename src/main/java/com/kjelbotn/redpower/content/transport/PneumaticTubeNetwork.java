package com.kjelbotn.redpower.content.transport;

import com.kjelbotn.redpower.content.ModContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Bounded, loaded-chunk-only traversal of a pneumatic tube network.
 * Destinations are returned in deterministic breadth-first order; callers
 * can skip inventories that cannot accept the current item stack.
 */
public final class PneumaticTubeNetwork {
    public static final int MAX_NETWORK_NODES = 256;

    public record Destination(BlockPos pos, Direction inventorySide, IItemHandler handler) {
    }

    private PneumaticTubeNetwork() {
    }

    public static List<Destination> findDestinations(
            Level level, BlockPos firstTube, BlockPos excludedSource, BlockPos transposerPos) {
        if (!level.hasChunkAt(firstTube)
                || !level.getBlockState(firstTube).is(ModContent.PNEUMATIC_TUBE.get())) {
            return List.of();
        }

        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<Long> visitedTubes = new HashSet<>();
        Set<Long> visitedInventories = new HashSet<>();
        List<Destination> destinations = new ArrayList<>();
        BlockPos start = firstTube.immutable();
        queue.add(start);
        visitedTubes.add(start.asLong());

        while (!queue.isEmpty() && visitedTubes.size() <= MAX_NETWORK_NODES) {
            BlockPos current = queue.removeFirst();

            for (Direction direction : Direction.values()) {
                BlockPos neighborPos = current.relative(direction);
                if (!level.hasChunkAt(neighborPos)
                        || neighborPos.equals(excludedSource)
                        || neighborPos.equals(transposerPos)) {
                    continue;
                }

                BlockState neighborState = level.getBlockState(neighborPos);
                if (neighborState.is(ModContent.PNEUMATIC_TUBE.get())) {
                    long key = neighborPos.asLong();
                    if (visitedTubes.add(key) && visitedTubes.size() <= MAX_NETWORK_NODES) {
                        queue.addLast(neighborPos.immutable());
                    }
                    continue;
                }

                long inventoryKey = neighborPos.asLong();
                if (visitedInventories.contains(inventoryKey)) {
                    continue;
                }
                IItemHandler handler = level.getCapability(
                        Capabilities.ItemHandler.BLOCK, neighborPos, direction.getOpposite());
                if (handler != null) {
                    visitedInventories.add(inventoryKey);
                    destinations.add(new Destination(neighborPos.immutable(), direction.getOpposite(), handler));
                }
            }
        }
        return List.copyOf(destinations);
    }
}
