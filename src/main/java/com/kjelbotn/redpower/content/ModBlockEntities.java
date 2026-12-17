package com.kjelbotn.redpower.content;

import com.kjelbotn.redpower.RedPowerMod;
import com.kjelbotn.redpower.content.block.entity.AlloyFurnaceBlockEntity;
import com.kjelbotn.redpower.content.block.entity.TimerBlockEntity;
import com.kjelbotn.redpower.content.block.entity.SequencerBlockEntity;
import com.kjelbotn.redpower.content.block.entity.StateCellBlockEntity;
import com.kjelbotn.redpower.content.block.entity.PulseFormerBlockEntity;
import com.kjelbotn.redpower.content.block.entity.SynchronizerBlockEntity;
import com.kjelbotn.redpower.content.block.entity.CounterBlockEntity;
import com.kjelbotn.redpower.content.block.entity.TransposerBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, RedPowerMod.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AlloyFurnaceBlockEntity>> ALLOY_FURNACE =
            TYPES.register("alloy_furnace", () -> BlockEntityType.Builder
                    .of(AlloyFurnaceBlockEntity::new, ModContent.ALLOY_FURNACE.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TimerBlockEntity>> TIMER =
            TYPES.register("timer", () -> BlockEntityType.Builder
                    .of(TimerBlockEntity::new, ModContent.TIMER.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SequencerBlockEntity>> SEQUENCER =
            TYPES.register("sequencer", () -> BlockEntityType.Builder
                    .of(SequencerBlockEntity::new, ModContent.SEQUENCER.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StateCellBlockEntity>> STATE_CELL =
            TYPES.register("state_cell", () -> BlockEntityType.Builder
                    .of(StateCellBlockEntity::new, ModContent.STATE_CELL.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PulseFormerBlockEntity>> PULSE_FORMER =
            TYPES.register("pulse_former", () -> BlockEntityType.Builder
                    .of(PulseFormerBlockEntity::new, ModContent.PULSE_FORMER.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SynchronizerBlockEntity>> SYNCHRONIZER =
            TYPES.register("synchronizer", () -> BlockEntityType.Builder
                    .of(SynchronizerBlockEntity::new, ModContent.SYNCHRONIZER.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CounterBlockEntity>> COUNTER =
            TYPES.register("counter", () -> BlockEntityType.Builder
                    .of(CounterBlockEntity::new, ModContent.COUNTER.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TransposerBlockEntity>> TRANSPOSER =
            TYPES.register("transposer", () -> BlockEntityType.Builder
                    .of(TransposerBlockEntity::new, ModContent.TRANSPOSER.get())
                    .build(null));

    private ModBlockEntities() {
    }

    public static void register(IEventBus modEventBus) {
        TYPES.register(modEventBus);
    }
}
