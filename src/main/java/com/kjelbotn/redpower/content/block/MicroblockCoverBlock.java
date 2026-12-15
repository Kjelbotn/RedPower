package com.kjelbotn.redpower.content.block;

import com.kjelbotn.redpower.content.ModContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;
import java.util.List;

/**
 * A face-cover microblock cell. Each of the six faces is independently
 * occupied, allowing several cover parts to share one block position.
 *
 * Arbitrary host-block embedding and mixed-material parts remain future work.
 */
public final class MicroblockCoverBlock extends Block {
    public static final BooleanProperty DOWN = BooleanProperty.create("down");
    public static final BooleanProperty UP = BooleanProperty.create("up");
    public static final BooleanProperty NORTH = BooleanProperty.create("north");
    public static final BooleanProperty SOUTH = BooleanProperty.create("south");
    public static final BooleanProperty WEST = BooleanProperty.create("west");
    public static final BooleanProperty EAST = BooleanProperty.create("east");

    private static final Map<Direction, BooleanProperty> FACE_PROPERTIES = new EnumMap<>(Direction.class);
    private static final Map<Direction, VoxelShape> FACE_SHAPES = new EnumMap<>(Direction.class);

    static {
        FACE_PROPERTIES.put(Direction.DOWN, DOWN);
        FACE_PROPERTIES.put(Direction.UP, UP);
        FACE_PROPERTIES.put(Direction.NORTH, NORTH);
        FACE_PROPERTIES.put(Direction.SOUTH, SOUTH);
        FACE_PROPERTIES.put(Direction.WEST, WEST);
        FACE_PROPERTIES.put(Direction.EAST, EAST);
        FACE_SHAPES.put(Direction.DOWN, Block.box(0, 0, 0, 16, 2, 16));
        FACE_SHAPES.put(Direction.UP, Block.box(0, 14, 0, 16, 16, 16));
        FACE_SHAPES.put(Direction.NORTH, Block.box(0, 0, 0, 16, 16, 2));
        FACE_SHAPES.put(Direction.SOUTH, Block.box(0, 0, 14, 16, 16, 16));
        FACE_SHAPES.put(Direction.WEST, Block.box(0, 0, 0, 2, 16, 16));
        FACE_SHAPES.put(Direction.EAST, Block.box(14, 0, 0, 16, 16, 16));
    }

    public MicroblockCoverBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(DOWN, false).setValue(UP, false)
                .setValue(NORTH, false).setValue(SOUTH, false)
                .setValue(WEST, false).setValue(EAST, false));
    }

    @Override
    public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        if (context.getItemInHand().is(ModContent.MICROBLOCK_COVER_ITEM.get())) {
            return !state.getValue(FACE_PROPERTIES.get(context.getClickedFace()));
        }
        return super.canBeReplaced(state, context);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BooleanProperty face = FACE_PROPERTIES.get(context.getClickedFace());
        BlockState existing = context.getLevel().getBlockState(context.getClickedPos());
        if (existing.is(this)) {
            return existing.setValue(face, true);
        }
        return defaultBlockState().setValue(face, true);
    }

    /** Returns how many individual cover pieces occupy this cell. */
    public int getOccupiedFaceCount(BlockState state) {
        int count = 0;
        for (Direction direction : Direction.values()) {
            if (state.getValue(FACE_PROPERTIES.get(direction))) {
                count++;
            }
        }
        return count;
    }

    /** Each stored face is a separate item, so breaking a combined cell must not destroy pieces. */
    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        int count = getOccupiedFaceCount(state);
        return count == 0 ? List.of() : List.of(new ItemStack(ModContent.MICROBLOCK_COVER_ITEM.get(), count));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = Shapes.empty();
        for (Direction direction : Direction.values()) {
            if (state.getValue(FACE_PROPERTIES.get(direction))) {
                shape = Shapes.or(shape, FACE_SHAPES.get(direction));
            }
        }
        return shape;
    }

    public BlockState rotateFaces(BlockState state, Rotation rotation) {
        return rotate(state, rotation);
    }

    public BlockState mirrorFaces(BlockState state, Mirror mirror) {
        return mirror(state, mirror);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        BlockState rotated = defaultBlockState();
        for (Direction direction : Direction.values()) {
            if (state.getValue(FACE_PROPERTIES.get(direction))) {
                rotated = rotated.setValue(FACE_PROPERTIES.get(rotation.rotate(direction)), true);
            }
        }
        return rotated;
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        BlockState mirrored = defaultBlockState();
        for (Direction direction : Direction.values()) {
            if (state.getValue(FACE_PROPERTIES.get(direction))) {
                mirrored = mirrored.setValue(FACE_PROPERTIES.get(mirror.mirror(direction)), true);
            }
        }
        return mirrored;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DOWN, UP, NORTH, SOUTH, WEST, EAST);
    }
}
