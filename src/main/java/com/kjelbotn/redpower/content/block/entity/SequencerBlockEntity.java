package com.kjelbotn.redpower.content.block.entity;

import com.kjelbotn.redpower.content.ModBlockEntities;
import com.kjelbotn.redpower.content.block.SequencerBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Stores the sequencer speed. Its active step is derived from world time,
 * matching RedPower's time-synchronised four-output behaviour.
 */
public final class SequencerBlockEntity extends BlockEntity {
    private static final int[] PERIOD_PRESETS = {5, 10, 20, 40, 80, 160, 320, 600, 1200};
    public static final int DEFAULT_PERIOD_TICKS = 20;

    private int periodTicks = DEFAULT_PERIOD_TICKS;

    public SequencerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SEQUENCER.get(), pos, state);
    }

    public int getPeriodTicks() {
        return periodTicks;
    }

    public int cyclePeriod() {
        int currentIndex = 0;
        for (int i = 0; i < PERIOD_PRESETS.length; i++) {
            if (PERIOD_PRESETS[i] == periodTicks) {
                currentIndex = i;
                break;
            }
        }
        periodTicks = PERIOD_PRESETS[(currentIndex + 1) % PERIOD_PRESETS.length];
        setChanged();
        return periodTicks;
    }

    public void toggleDirection() {
        if (level == null || level.isClientSide) {
            return;
        }
        BlockState state = level.getBlockState(worldPosition);
        if (state.hasProperty(SequencerBlock.REVERSED)) {
            level.setBlock(worldPosition, state.setValue(
                    SequencerBlock.REVERSED, !state.getValue(SequencerBlock.REVERSED)), 3);
            setChanged();
        }
    }

    public static int stepAt(long worldTime, int intervalTicks) {
        int safeInterval = Math.max(1, intervalTicks);
        return (int) Math.floorMod(Math.floorDiv(worldTime, safeInterval), 4L);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (!(blockEntity instanceof SequencerBlockEntity sequencer) || level.isClientSide) {
            return;
        }

        int step = stepAt(level.getDayTime(), sequencer.periodTicks);
        if (state.getValue(SequencerBlock.STEP) != step) {
            level.setBlock(pos, state.setValue(SequencerBlock.STEP, step), 3);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        int savedPeriod = tag.getInt("PeriodTicks");
        periodTicks = isSupportedPeriod(savedPeriod) ? savedPeriod : DEFAULT_PERIOD_TICKS;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("PeriodTicks", periodTicks);
    }

    private static boolean isSupportedPeriod(int value) {
        for (int period : PERIOD_PRESETS) {
            if (period == value) {
                return true;
            }
        }
        return false;
    }
}
