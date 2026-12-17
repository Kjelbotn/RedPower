package com.kjelbotn.redpower.content.item;

import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import com.kjelbotn.redpower.content.block.SequencerBlock;
import com.kjelbotn.redpower.content.block.entity.SequencerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Reusable RedPower screwdriver for rotating horizontal-facing machines and
 * logic components in place. Sneak-use rotates in the opposite direction, except
 * on the Sequencer where it reverses the sequence direction.
 */
public final class ScrewdriverItem extends Item {
    public ScrewdriverItem(Properties properties) {
        super(properties);
    }

    public static BlockState rotateState(BlockState state, boolean reverse) {
        if (!state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            return state;
        }
        Rotation rotation = reverse ? Rotation.COUNTERCLOCKWISE_90 : Rotation.CLOCKWISE_90;
        Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        return state.setValue(BlockStateProperties.HORIZONTAL_FACING, rotation.rotate(facing));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockState current = level.getBlockState(context.getClickedPos());
        boolean reverse = context.getPlayer() != null && context.getPlayer().isShiftKeyDown();

        if (reverse && current.getBlock() instanceof SequencerBlock) {
            BlockEntity blockEntity = level.getBlockEntity(context.getClickedPos());
            if (blockEntity instanceof SequencerBlockEntity sequencer) {
                if (!level.isClientSide) {
                    sequencer.toggleDirection();
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }
        BlockState rotated = rotateState(current, reverse);
        if (rotated.equals(current)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            level.setBlock(context.getClickedPos(), rotated, 3);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
