package com.kjelbotn.redpower.content.transport;

import com.kjelbotn.redpower.content.ModContent;
import com.kjelbotn.redpower.content.block.PneumaticTubeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

/** Bounded, loaded-chunk-only traversal of a pneumatic tube network. */
public final class PneumaticTubeNetwork {
    public static final int MAX_NETWORK_NODES = 256;

    public record Destination(BlockPos pos, Direction inventorySide, IItemHandler handler) {
    }

    private PneumaticTubeNetwork() {
    }

    public static @Nullable Destination findDestination(
            Level level, BlockPos firstTube, BlockPos excludedSource, BlockPos transposerPos) {
        if (!level.hasChunkAt(firstTube)
                || !level.getBlockState(firstTube).is(ModContent.PNEUMATIC_TUBE.get())) {
            return null;
        }

        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<Long> visited = new HashSet<>();
        BlockPos start = firstTube.immutable();
        queue.add(start);
        visited.add(start.asLong());

        while (!queue.isEmpty() && visited.size() <= MAX_NETWORK_NODES) {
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
                    if (visited.add(key) && visited.size() <= MAX_NETWORK_NODES) {
                        queue.addLast(neighborPos.immutable());
                    }
                    continue;
                }

                IItemHandler handler = level.getCapability(
                        Capabilities.ItemHandler.BLOCK, neighborPos, direction.getOpposite());
                if (handler != null) {
                    return new Destination(neighborPos.immutable(), direction.getOpposite(), handler);
                }
            }
        }
        return null;
    }
}
