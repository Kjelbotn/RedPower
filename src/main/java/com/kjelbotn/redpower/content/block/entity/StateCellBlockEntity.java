package com.kjelbotn.redpower.content.block.entity;

import com.kjelbotn.redpower.content.ModBlockEntities;
import com.kjelbotn.redpower.content.block.StateCellBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Server-authoritative delayed-off memory cell with a separate completion pulse.
 */
public final class StateCellBlockEntity extends BlockEntity {
    private static final int[] PERIOD_PRESETS = {20, 40, 80, 160, 320, 640};
    public static final int DEFAULT_PERIOD_TICKS = 40;
    public static final int FINISH_PULSE_TICKS = 2;

    private int periodTicks = DEFAULT_PERIOD_TICKS;
    private int ticksRemaining;
    private int finishPulseTicks;
    private boolean inputPowered;

    public StateCellBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STATE_CELL.get(), pos, state);
    }

    public int getPeriodTicks() {
        return periodTicks;
    }

    public int getTicksRemaining() {
        return ticksRemaining;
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
        if (inputPowered || ticksRemaining > 0) {
            ticksRemaining = periodTicks;
        }
        finishPulseTicks = 0;
        updateOutputs();
        setChanged();
        return periodTicks;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (!(blockEntity instanceof StateCellBlockEntity cell) || level.isClientSide) {
            return;
        }

        Direction inputDirection = state.getValue(StateCellBlock.FACING);
        BlockPos inputPos = pos.relative(inputDirection);
        boolean inputNow = level.getSignal(inputPos, inputDirection) > 0;

        if (cell.finishPulseTicks > 0) {
            cell.finishPulseTicks--;
        }

        if (inputNow) {
            cell.inputPowered = true;
            cell.ticksRemaining = cell.periodTicks;
            cell.finishPulseTicks = 0;
        } else {
            if (cell.inputPowered) {
                cell.inputPowered = false;
                cell.ticksRemaining = cell.periodTicks;
            }
            if (cell.ticksRemaining > 0) {
                cell.ticksRemaining--;
                if (cell.ticksRemaining == 0) {
                    cell.finishPulseTicks = FINISH_PULSE_TICKS;
                }
            }
        }

        cell.updateOutputs();
        if (cell.inputPowered || cell.ticksRemaining > 0 || cell.finishPulseTicks > 0 || level.getGameTime() % 20 == 0) {
            cell.setChanged();
        }
    }

    private void updateOutputs() {
        if (level == null || level.isClientSide) {
            return;
        }
        BlockState state = level.getBlockState(worldPosition);
        if (!state.is(com.kjelbotn.redpower.content.ModContent.STATE_CELL.get())) {
            return;
        }
        boolean primaryPowered = inputPowered || ticksRemaining > 0;
        boolean finishPowered = finishPulseTicks > 0;
        if (state.getValue(BlockStateProperties.POWERED) != primaryPowered
                || state.getValue(StateCellBlock.FINISH_PULSE) != finishPowered) {
            BlockState updated = state
                    .setValue(BlockStateProperties.POWERED, primaryPowered)
                    .setValue(StateCellBlock.FINISH_PULSE, finishPowered);
            level.setBlock(worldPosition, updated, 3);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        int savedPeriod = tag.getInt("PeriodTicks");
        periodTicks = isSupportedPeriod(savedPeriod) ? savedPeriod : DEFAULT_PERIOD_TICKS;
        ticksRemaining = Math.max(0, Math.min(periodTicks, tag.getInt("TicksRemaining")));
        finishPulseTicks = Math.max(0, Math.min(FINISH_PULSE_TICKS, tag.getInt("FinishPulseTicks")));
        inputPowered = tag.getBoolean("InputPowered");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("PeriodTicks", periodTicks);
        tag.putInt("TicksRemaining", ticksRemaining);
        tag.putInt("FinishPulseTicks", finishPulseTicks);
        tag.putBoolean("InputPowered", inputPowered);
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