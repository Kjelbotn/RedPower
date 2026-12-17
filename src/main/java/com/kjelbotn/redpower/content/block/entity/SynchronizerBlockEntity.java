package com.kjelbotn.redpower.content.block.entity;

import com.kjelbotn.redpower.content.ModBlockEntities;
import com.kjelbotn.redpower.content.ModContent;
import com.kjelbotn.redpower.content.block.SynchronizerBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Stores which side inputs have fired and the remaining two-tick output pulse. */
public final class SynchronizerBlockEntity extends BlockEntity {
    public static final int PULSE_TICKS = 2;
    private boolean leftSeen;
    private boolean rightSeen;
    private boolean leftInputPreviouslyPowered;
    private boolean rightInputPreviouslyPowered;
    private int pulseTicksRemaining;

    public SynchronizerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SYNCHRONIZER.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (!(blockEntity instanceof SynchronizerBlockEntity synchronizer) || level.isClientSide) {
            return;
        }

        Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        Direction leftDirection = facing.getCounterClockWise();
        Direction rightDirection = facing.getClockWise();
        Direction resetDirection = facing.getOpposite();
        boolean leftPowered = level.getSignal(pos.relative(leftDirection), leftDirection) > 0;
        boolean rightPowered = level.getSignal(pos.relative(rightDirection), rightDirection) > 0;
        boolean resetPowered = level.getSignal(pos.relative(resetDirection), resetDirection) > 0;
        boolean inputStateChanged = leftPowered != synchronizer.leftInputPreviouslyPowered
                || rightPowered != synchronizer.rightInputPreviouslyPowered;

        if (resetPowered) {
            synchronizer.leftSeen = false;
            synchronizer.rightSeen = false;
            synchronizer.pulseTicksRemaining = 0;
        } else {
            if (leftPowered && !synchronizer.leftInputPreviouslyPowered) {
                synchronizer.leftSeen = true;
            }
            if (rightPowered && !synchronizer.rightInputPreviouslyPowered) {
                synchronizer.rightSeen = true;
            }
            if (synchronizer.pulseTicksRemaining > 0) {
                synchronizer.pulseTicksRemaining--;
            }
            if (synchronizer.pulseTicksRemaining == 0 && synchronizer.leftSeen && synchronizer.rightSeen) {
                synchronizer.pulseTicksRemaining = PULSE_TICKS;
                synchronizer.leftSeen = false;
                synchronizer.rightSeen = false;
            }
        }

        synchronizer.leftInputPreviouslyPowered = leftPowered;
        synchronizer.rightInputPreviouslyPowered = rightPowered;
        synchronizer.updateOutputs();
        if (inputStateChanged || resetPowered || leftPowered || rightPowered || synchronizer.leftSeen || synchronizer.rightSeen
                || synchronizer.pulseTicksRemaining > 0 || level.getGameTime() % 20 == 0) {
            synchronizer.setChanged();
        }
    }

    private void updateOutputs() {
        if (level == null || level.isClientSide) {
            return;
        }
        BlockState state = level.getBlockState(worldPosition);
        if (!state.is(ModContent.SYNCHRONIZER.get())) {
            return;
        }
        boolean powered = pulseTicksRemaining > 0;
        if (state.getValue(SynchronizerBlock.LEFT_SEEN) != leftSeen
                || state.getValue(SynchronizerBlock.RIGHT_SEEN) != rightSeen
                || state.getValue(BlockStateProperties.POWERED) != powered) {
            BlockState updated = state
                    .setValue(SynchronizerBlock.LEFT_SEEN, leftSeen)
                    .setValue(SynchronizerBlock.RIGHT_SEEN, rightSeen)
                    .setValue(BlockStateProperties.POWERED, powered);
            level.setBlock(worldPosition, updated, 3);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        leftSeen = tag.getBoolean("LeftSeen");
        rightSeen = tag.getBoolean("RightSeen");
        leftInputPreviouslyPowered = tag.getBoolean("LeftInputPreviouslyPowered");
        rightInputPreviouslyPowered = tag.getBoolean("RightInputPreviouslyPowered");
        pulseTicksRemaining = Math.max(0, Math.min(PULSE_TICKS, tag.getInt("PulseTicksRemaining")));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("LeftSeen", leftSeen);
        tag.putBoolean("RightSeen", rightSeen);
        tag.putBoolean("LeftInputPreviouslyPowered", leftInputPreviouslyPowered);
        tag.putBoolean("RightInputPreviouslyPowered", rightInputPreviouslyPowered);
        tag.putInt("PulseTicksRemaining", pulseTicksRemaining);
    }
}
