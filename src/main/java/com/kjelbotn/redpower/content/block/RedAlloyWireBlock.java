package com.kjelbotn.redpower.content.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;
import java.util.List;

/**
 * Red Alloy Wire carries a diminishing redstone signal through connected wire
 * cells. Internal power is stored from 0–255 and mapped to vanilla 0–15 when\n * exposed to ordinary redstone consumers.
 *
 * This first pass supports floor-mounted horizontal runs. Insulated crossings,
 * bundled cables and side-mounted routing are separate systems.
 */
public class RedAlloyWireBlock extends Block {
    public static final IntegerProperty POWER = IntegerProperty.create("power", 0, 255);
    public static final BooleanProperty NORTH = BooleanProperty.create("north");
    public static final BooleanProperty EAST = BooleanProperty.create("east");
    public static final BooleanProperty SOUTH = BooleanProperty.create("south");
    public static final BooleanProperty WEST = BooleanProperty.create("west");

    private static final Map<Direction, BooleanProperty> CONNECTIONS = new EnumMap<>(Direction.class);
    private static final Map<Direction, VoxelShape> ARMS = new EnumMap<>(Direction.class);
    private static final VoxelShape CENTER = Block.box(6, 0, 6, 10, 1, 10);
    static {
        CONNECTIONS.put(Direction.NORTH, NORTH);
        CONNECTIONS.put(Direction.EAST, EAST);
        CONNECTIONS.put(Direction.SOUTH, SOUTH);
        CONNECTIONS.put(Direction.WEST, WEST);
        ARMS.put(Direction.NORTH, Block.box(7, 0, 0, 9, 1, 8));
        ARMS.put(Direction.EAST, Block.box(8, 0, 7, 16, 1, 9));
        ARMS.put(Direction.SOUTH, Block.box(7, 0, 8, 9, 1, 16));
        ARMS.put(Direction.WEST, Block.box(0, 0, 7, 8, 1, 9));
    }

    public RedAlloyWireBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(NORTH, false).setValue(EAST, false)
                .setValue(SOUTH, false).setValue(WEST, false)
                .setValue(POWER, 0));
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        if (!canSurvive(defaultBlockState(), context.getLevel(), pos)) {
            return null;
        }
        BlockState state = defaultBlockState();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            state = state.setValue(CONNECTIONS.get(direction),
                    connectsTo(context.getLevel().getBlockState(pos.relative(direction))));
        }
        return state;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos support = pos.below();
        return level.getBlockState(support).isFaceSturdy(level, support, Direction.UP);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.DOWN && !canSurvive(state, level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        BooleanProperty connection = CONNECTIONS.get(direction);
        return connection == null ? state : state.setValue(connection, connectsTo(neighborState));
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide && oldState.getBlock() != this) {
            updatePower(level, pos);
        }
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
                                BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        if (!level.isClientSide) {
            updatePower(level, pos);
        }
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return toVanillaSignal(state.getValue(POWER));
    }

    /** Maps internal cable strength 0–255 to vanilla redstone strength 0–15. */
    public static int toVanillaSignal(int internalPower) {
        int clamped = Math.max(0, Math.min(255, internalPower));
        return clamped == 0 ? 0 : Math.min(15, (clamped + 16) / 17);
    }

    /** Each wire cell consumes one internal signal level. */
    public static int attenuate(int internalPower) {
        return Math.max(0, Math.min(255, internalPower) - 1);
    }
    /**
     * Expose the same strength as a direct signal as well as a neighbor signal.
     * This keeps Red Alloy Wire usable by vanilla redstone consumers and
     * machines (including Mekanism) that query neighboring block power.
     */
    @Override
    public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return getSignal(state, level, pos, direction);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = CENTER;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (state.getValue(CONNECTIONS.get(direction))) {
                shape = Shapes.or(shape, ARMS.get(direction));
            }
        }
        return shape;
    }

    protected boolean connectsTo(BlockState otherState) {
        return otherState.getBlock() instanceof RedAlloyWireBlock;
    }

    private void updatePower(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!state.is(this)) {
            return;
        }
        int strongest = 0;
        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.relative(direction);
            BlockState neighbor = level.getBlockState(neighborPos);
            int candidate;
            if (neighbor.getBlock() instanceof RedAlloyWireBlock neighborWire) {
                candidate = connectsTo(neighbor) && neighborWire.connectsTo(state)
                        ? attenuate(neighbor.getValue(POWER))
                        : 0;
            } else {
                candidate = level.getSignal(neighborPos, direction) * 17;
            }
            strongest = Math.max(strongest, candidate);
        }
        int next = Math.max(0, Math.min(255, strongest));
        if (state.getValue(POWER) != next) {
            level.setBlock(pos, state.setValue(POWER, next), 3);
        }
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        return List.of(new ItemStack(this));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, POWER);
    }
}
