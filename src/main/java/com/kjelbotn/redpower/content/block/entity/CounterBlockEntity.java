package com.kjelbotn.redpower.content.block.entity;

import com.kjelbotn.redpower.content.ModBlockEntities;
import com.kjelbotn.redpower.content.ModContent;
import com.kjelbotn.redpower.content.block.CounterBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Saves signed count, limits, step sizes, settings selection and input edges. */
public final class CounterBlockEntity extends BlockEntity {
    public enum Setting {
        MAXIMUM, INCREMENT, DECREMENT
    }

    public static final int DEFAULT_MAXIMUM = 10;
    public static final int DEFAULT_STEP = 1;
    private int count;
    private int maximum = DEFAULT_MAXIMUM;
    private int increment = DEFAULT_STEP;
    private int decrement = DEFAULT_STEP;
    private Setting selectedSetting = Setting.MAXIMUM;
    private boolean plusInputPreviouslyPowered;
    private boolean minusInputPreviouslyPowered;

    public CounterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COUNTER.get(), pos, state);
    }

    public int getCount() {
        return count;
    }

    public int getMaximum() {
        return maximum;
    }

    public int getIncrement() {
        return increment;
    }

    public int getDecrement() {
        return decrement;
    }

    public void setMaximum(int value) {
        maximum = clamp(value, 1, 64);
        count = clamp(count, -maximum, maximum);
        updateOutputs();
        setChanged();
    }

    public void setCount(int value) {
        count = clamp(value, -maximum, maximum);
        updateOutputs();
        setChanged();
    }

    public void cycleSetting() {
        selectedSetting = Setting.values()[(selectedSetting.ordinal() + 1) % Setting.values().length];
        setChanged();
    }

    public void adjustSelectedSetting() {
        switch (selectedSetting) {
            case MAXIMUM -> maximum = maximum == 64 ? 1 : maximum + 1;
            case INCREMENT -> increment = increment == 16 ? 1 : increment + 1;
            case DECREMENT -> decrement = decrement == 16 ? 1 : decrement + 1;
        }
        count = clamp(count, -maximum, maximum);
        updateOutputs();
        setChanged();
    }

    public Component getSettingMessage() {
        Component label = switch (selectedSetting) {
            case MAXIMUM -> Component.translatable("message.redpower.counter.maximum");
            case INCREMENT -> Component.translatable("message.redpower.counter.increment");
            case DECREMENT -> Component.translatable("message.redpower.counter.decrement");
        };
        int value = switch (selectedSetting) {
            case MAXIMUM -> maximum;
            case INCREMENT -> increment;
            case DECREMENT -> decrement;
        };
        return Component.translatable("message.redpower.counter.setting", label, value, count);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (!(blockEntity instanceof CounterBlockEntity counter) || level.isClientSide) {
            return;
        }
        Direction facing = state.getValue(CounterBlock.FACING);
        Direction plusDirection = facing.getCounterClockWise();
        Direction minusDirection = facing.getClockWise();
        boolean plusPowered = level.getSignal(pos.relative(plusDirection), plusDirection) > 0;
        boolean minusPowered = level.getSignal(pos.relative(minusDirection), minusDirection) > 0;
        boolean inputChanged = plusPowered != counter.plusInputPreviouslyPowered
                || minusPowered != counter.minusInputPreviouslyPowered;
        boolean plusRising = plusPowered && !counter.plusInputPreviouslyPowered;
        boolean minusRising = minusPowered && !counter.minusInputPreviouslyPowered;
        counter.plusInputPreviouslyPowered = plusPowered;
        counter.minusInputPreviouslyPowered = minusPowered;

        if (plusRising || minusRising) {
            int delta = (plusRising ? counter.increment : 0) - (minusRising ? counter.decrement : 0);
            counter.count = clamp(counter.count + delta, -counter.maximum, counter.maximum);
            counter.updateOutputs();
        }
        if (inputChanged) {
            counter.setChanged();
        }
    }

    private void updateOutputs() {
        if (level == null || level.isClientSide) {
            return;
        }
        BlockState state = level.getBlockState(worldPosition);
        if (!state.is(ModContent.COUNTER.get())) {
            return;
        }
        boolean positive = count >= maximum;
        boolean negative = count <= -maximum;
        if (state.getValue(CounterBlock.POSITIVE_ACTIVE) != positive
                || state.getValue(CounterBlock.NEGATIVE_ACTIVE) != negative) {
            BlockState updated = state
                    .setValue(CounterBlock.POSITIVE_ACTIVE, positive)
                    .setValue(CounterBlock.NEGATIVE_ACTIVE, negative);
            level.setBlock(worldPosition, updated, 3);
        }
    }

    private static int clamp(int value, int minimum, int maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        maximum = tag.contains("Maximum") ? clamp(tag.getInt("Maximum"), 1, 64) : DEFAULT_MAXIMUM;
        increment = tag.contains("Increment") ? clamp(tag.getInt("Increment"), 1, 16) : DEFAULT_STEP;
        decrement = tag.contains("Decrement") ? clamp(tag.getInt("Decrement"), 1, 16) : DEFAULT_STEP;
        count = clamp(tag.getInt("Count"), -maximum, maximum);
        int settingOrdinal = tag.getInt("SelectedSetting");
        selectedSetting = settingOrdinal >= 0 && settingOrdinal < Setting.values().length
                ? Setting.values()[settingOrdinal] : Setting.MAXIMUM;
        plusInputPreviouslyPowered = tag.getBoolean("PlusInputPreviouslyPowered");
        minusInputPreviouslyPowered = tag.getBoolean("MinusInputPreviouslyPowered");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Maximum", maximum);
        tag.putInt("Increment", increment);
        tag.putInt("Decrement", decrement);
        tag.putInt("Count", count);
        tag.putInt("SelectedSetting", selectedSetting.ordinal());
        tag.putBoolean("PlusInputPreviouslyPowered", plusInputPreviouslyPowered);
        tag.putBoolean("MinusInputPreviouslyPowered", minusInputPreviouslyPowered);
    }
}
