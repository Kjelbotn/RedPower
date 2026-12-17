package com.kjelbotn.redpower.content.block.entity;

import com.kjelbotn.redpower.content.ModBlockEntities;
import com.kjelbotn.redpower.content.block.PulseFormerBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Persists the previous input state and the remaining duration of the pulse. */
public final class PulseFormerBlockEntity extends BlockEntity {
    public static final int PULSE_TICKS = 2;
    private int pulseTicksRemaining;
    private boolean inputPreviouslyPowered;

    public PulseFormerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PULSE_FORMER.get(), pos, state);
    }

    public int getPulseTicksRemaining() {
        return pulseTicksRemaining;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (!(blockEntity instanceof PulseFormerBlockEntity pulseFormer) || level.isClientSide) {
            return;
        }

        Direction inputDirection = state.getValue(PulseFormerBlock.FACING);
        BlockPos inputPos = pos.relative(inputDirection);
        boolean inputPowered = level.getSignal(inputPos, inputDirection) > 0;
        boolean inputChanged = inputPowered != pulseFormer.inputPreviouslyPowered;
        boolean risingEdge = inputPowered && !pulseFormer.inputPreviouslyPowered;
        pulseFormer.inputPreviouslyPowered = inputPowered;

        if (risingEdge) {
            pulseFormer.pulseTicksRemaining = PULSE_TICKS;
        } else if (pulseFormer.pulseTicksRemaining > 0) {
            pulseFormer.pulseTicksRemaining--;
        }

        boolean powered = pulseFormer.pulseTicksRemaining > 0;
        if (state.getValue(BlockStateProperties.POWERED) != powered) {
            level.setBlock(pos, state.setValue(BlockStateProperties.POWERED, powered), 3);
        }

        if (inputChanged || pulseFormer.pulseTicksRemaining > 0 || level.getGameTime() % 20 == 0) {
            pulseFormer.setChanged();
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        pulseTicksRemaining = Math.max(0, Math.min(PULSE_TICKS, tag.getInt("PulseTicksRemaining")));
        inputPreviouslyPowered = tag.getBoolean("InputPreviouslyPowered");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("PulseTicksRemaining", pulseTicksRemaining);
        tag.putBoolean("InputPreviouslyPowered", inputPreviouslyPowered);
    }
}
