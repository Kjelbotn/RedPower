package com.kjelbotn.redpower.content.block;

import com.mojang.serialization.MapCodec;
import com.kjelbotn.redpower.content.ModContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.storage.loot.LootParams;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Six-way pneumatic tube segment. It connects to other tube segments and to
 * adjacent item-handler inventories; the Transposer routes items through the
 * connected tube graph without loading unloaded chunks.
 */
public final class PneumaticTubeBlock extends Block {
    public static final MapCodec<PneumaticTubeBlock> CODEC = simpleCodec(PneumaticTubeBlock::new);
    public static final BooleanProperty DOWN = BooleanProperty.create("down");
    public static final BooleanProperty UP = BooleanProperty.create("up");
    public static final BooleanProperty NORTH = BooleanProperty.create("north");
    public static final BooleanProperty SOUTH = BooleanProperty.create("south");
    public static final BooleanProperty WEST = BooleanProperty.create("west");
    public static final BooleanProperty EAST = BooleanProperty.create("east");

    private static final Map<Direction, BooleanProperty> CONNECTIONS = new EnumMap<>(Direction.class);
    private static final VoxelShape CORE = Block.box(6, 6, 6, 10, 10, 10);
    private static final Map<Direction, VoxelShape> ARMS = new EnumMap<>(Direction.class);

    static {
        CONNECTIONS.put(Direction.DOWN, DOWN);
        CONNECTIONS.put(Direction.UP, UP);
        CONNECTIONS.put(Direction.NORTH, NORTH);
        CONNECTIONS.put(Direction.SOUTH, SOUTH);
        CONNECTIONS.put(Direction.WEST, WEST);
        CONNECTIONS.put(Direction.EAST, EAST);
        ARMS.put(Direction.DOWN, Block.box(6, 0, 6, 10, 8, 10));
        ARMS.put(Direction.UP, Block.box(6, 8, 6, 10, 16, 10));
        ARMS.put(Direction.NORTH, Block.box(6, 6, 0, 10, 10, 8));
        ARMS.put(Direction.SOUTH, Block.box(6, 6, 8, 10, 10, 16));
        ARMS.put(Direction.WEST, Block.box(0, 6, 6, 8, 10, 10));
        ARMS.put(Direction.EAST, Block.box(8, 6, 6, 16, 10, 10));
    }

    public PneumaticTubeBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(DOWN, false).setValue(UP, false)
                .setValue(NORTH, false).setValue(SOUTH, false)
                .setValue(WEST, false).setValue(EAST, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return updateConnections(defaultBlockState(), context.getLevel(), context.getClickedPos());
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        BooleanProperty property = CONNECTIONS.get(direction);
        if (property == null) {
            return state;
        }
        return state.setValue(property, canConnect(level, neighborPos, neighborState, direction));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = CORE;
        for (Direction direction : Direction.values()) {
            if (state.getValue(CONNECTIONS.get(direction))) {
                shape = Shapes.or(shape, ARMS.get(direction));
            }
        }
        return shape;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getShape(state, level, pos, context);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        return List.of(new ItemStack(this));
    }

    public static boolean canConnect(LevelReader level, BlockPos neighborPos, BlockState neighborState, Direction directionFromTube) {
        if (neighborState.is(ModContent.PNEUMATIC_TUBE.get())) {
            return true;
        }
        if (neighborState.getBlock() instanceof TransposerBlock) {
            return neighborState.getValue(TransposerBlock.FACING) == directionFromTube.getOpposite();
        }
        if (level instanceof net.minecraft.world.level.Level actualLevel) {
            return actualLevel.getCapability(
                    net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK,
                    neighborPos, directionFromTube.getOpposite()) != null;
        }
        return false;
    }

    private BlockState updateConnections(BlockState state, LevelReader level, BlockPos pos) {
        BlockState updated = state;
        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.relative(direction);
            if (!level.hasChunkAt(neighborPos)) {
                continue;
            }
            updated = updated.setValue(CONNECTIONS.get(direction),
                    canConnect(level, neighborPos, level.getBlockState(neighborPos), direction));
        }
        return updated;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DOWN, UP, NORTH, SOUTH, WEST, EAST);
    }
}
