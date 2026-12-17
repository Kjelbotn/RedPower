package com.kjelbotn.redpower.content.block.entity;

import com.kjelbotn.redpower.content.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Server-authoritative pulse clock. Intervals are selected from a small set
 * of predictable presets; the phase and current pulse are persisted.
 */
public final class TimerBlockEntity extends BlockEntity {
    private static final int[] PERIOD_PRESETS = {10, 20, 40, 80, 160, 320};
    public static final int DEFAULT_PERIOD_TICKS = 40;
    public static final int PULSE_WIDTH_TICKS = 2;

    private int periodTicks = DEFAULT_PERIOD_TICKS;
    private int ticksUntilPulse = DEFAULT_PERIOD_TICKS;
    private int pulseTicksRemaining;

    public TimerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TIMER.get(), pos, state);
    }

    public int getPeriodTicks() {
        return periodTicks;
    }

    public int getTicksUntilPulse() {
        return ticksUntilPulse;
    }

    /** Cycles the period through the supported presets and restarts the phase. */
    public int cyclePeriod() {
        int currentIndex = 0;
        for (int i = 0; i < PERIOD_PRESETS.length; i++) {
            if (PERIOD_PRESETS[i] == periodTicks) {
                currentIndex = i;
                break;
            }
        }
        periodTicks = PERIOD_PRESETS[(currentIndex + 1) % PERIOD_PRESETS.length];
        ticksUntilPulse = periodTicks;
        pulseTicksRemaining = 0;

        if (level != null && !level.isClientSide) {
            BlockState state = level.getBlockState(worldPosition);
            if (state.hasProperty(BlockStateProperties.POWERED)
                    && state.getValue(BlockStateProperties.POWERED)) {
                level.setBlock(worldPosition, state.setValue(BlockStateProperties.POWERED, false), 3);
            }
        }
        setChanged();
        return periodTicks;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (!(blockEntity instanceof TimerBlockEntity timer) || level.isClientSide) {
            return;
        }

        Direction back = state.getValue(com.kjelbotn.redpower.content.block.TimerBlock.FACING).getOpposite();
        boolean stoppedByRedstone = level.getSignal(pos.relative(back), back) > 0;
        if (stoppedByRedstone) {
            boolean wasPulsing = timer.pulseTicksRemaining > 0
                    || state.getValue(BlockStateProperties.POWERED);
            timer.pulseTicksRemaining = 0;
            if (state.getValue(BlockStateProperties.POWERED)) {
                level.setBlock(pos, state.setValue(BlockStateProperties.POWERED, false), 3);
            }
            if (wasPulsing) {
                timer.setChanged();
            }
            return;
        }

        Direction back = state.getValue(com.kjelbotn.redpower.content.block.TimerBlock.FACING).getOpposite();
        boolean stoppedByRedstone = level.getSignal(pos.relative(back), back) > 0;
        if (stoppedByRedstone) {
            boolean wasPulsing = timer.pulseTicksRemaining > 0
                    || state.getValue(BlockStateProperties.POWERED);
            timer.pulseTicksRemaining = 0;
            if (state.getValue(BlockStateProperties.POWERED)) {
                level.setBlock(pos, state.setValue(BlockStateProperties.POWERED, false), 3);
            }
            if (wasPulsing || level.getGameTime() % 20 == 0) {
                timer.setChanged();
            }
            return;
        }

        if (timer.pulseTicksRemaining > 0) {
            timer.pulseTicksRemaining--;
        }

        timer.ticksUntilPulse--;
        if (timer.ticksUntilPulse <= 0) {
            timer.ticksUntilPulse = timer.periodTicks;
            timer.pulseTicksRemaining = PULSE_WIDTH_TICKS;
        }

        boolean powered = timer.pulseTicksRemaining > 0;
        if (state.getValue(BlockStateProperties.POWERED) != powered) {
            level.setBlock(pos, state.setValue(BlockStateProperties.POWERED, powered), 3);
        }

        if (level.getGameTime() % 20 == 0 || timer.ticksUntilPulse == timer.periodTicks) {
            timer.setChanged();
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        int savedPeriod = tag.getInt("PeriodTicks");
        periodTicks = isSupportedPeriod(savedPeriod) ? savedPeriod : DEFAULT_PERIOD_TICKS;
        ticksUntilPulse = Math.max(1, Math.min(periodTicks, tag.getInt("TicksUntilPulse")));
        pulseTicksRemaining = Math.max(0, Math.min(PULSE_WIDTH_TICKS, tag.getInt("PulseTicksRemaining")));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("PeriodTicks", periodTicks);
        tag.putInt("TicksUntilPulse", ticksUntilPulse);
        tag.putInt("PulseTicksRemaining", pulseTicksRemaining);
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
