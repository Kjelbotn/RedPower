package com.kjelbotn.redpower.content.block.entity;

import com.kjelbotn.redpower.content.ModBlockEntities;
import com.kjelbotn.redpower.content.block.TransposerBlock;
import com.kjelbotn.redpower.content.transport.PneumaticTubeNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Redstone-pulse-activated item extractor. One rising redstone edge extracts
 * at most one source stack and routes it to the first reachable inventory
 * which can actually accept items.
 */
public final class TransposerBlockEntity extends BlockEntity {
    public static final int ACTIVE_TICKS = 4;
    public static final int MAX_ITEMS_PER_TRANSFER = 64;
    private int activeTicks;
    private boolean redstonePreviouslyPowered;

    public TransposerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TRANSPOSER.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (!(blockEntity instanceof TransposerBlockEntity transposer) || level.isClientSide) {
            return;
        }

        if (transposer.activeTicks > 0) {
            transposer.activeTicks--;
            if (transposer.activeTicks == 0 && state.getValue(TransposerBlock.ACTIVE)) {
                level.setBlock(pos, state.setValue(TransposerBlock.ACTIVE, false), 3);
                state = level.getBlockState(pos);
            }
        }

        boolean redstonePowered = level.hasNeighborSignal(pos);
        boolean inputChanged = redstonePowered != transposer.redstonePreviouslyPowered;
        boolean risingEdge = redstonePowered && !transposer.redstonePreviouslyPowered;
        transposer.redstonePreviouslyPowered = redstonePowered;
        if (inputChanged) {
            transposer.setChanged();
        }
        if (!risingEdge) {
            return;
        }

        Direction facing = state.getValue(TransposerBlock.FACING);
        Direction sourceSide = facing.getOpposite();
        BlockPos sourcePos = pos.relative(sourceSide);
        BlockPos firstTube = pos.relative(facing);
        if (!level.hasChunkAt(firstTube)) {
            return;
        }

        IItemHandler source = level.getCapability(
                Capabilities.ItemHandler.BLOCK, sourcePos, facing);
        if (source == null) {
            return;
        }

        var destinations = PneumaticTubeNetwork.findDestinations(level, firstTube, sourcePos, pos);
        if (destinations.isEmpty() || !transposer.transferOneBatch(level, pos, source, destinations)) {
            return;
        }

        transposer.activeTicks = ACTIVE_TICKS;
        BlockState current = level.getBlockState(pos);
        if (!current.getValue(TransposerBlock.ACTIVE)) {
            level.setBlock(pos, current.setValue(TransposerBlock.ACTIVE, true), 3);
        }
        transposer.setChanged();
    }

    private boolean transferOneBatch(
            Level level, BlockPos pos, IItemHandler source, java.util.List<PneumaticTubeNetwork.Destination> destinations) {
        for (int sourceSlot = 0; sourceSlot < source.getSlots(); sourceSlot++) {
            ItemStack preview = source.extractItem(sourceSlot, MAX_ITEMS_PER_TRANSFER, true);
            if (preview.isEmpty()) {
                continue;
            }

            for (PneumaticTubeNetwork.Destination destination : destinations) {
                IItemHandler target = destination.handler();
                for (int targetSlot = 0; targetSlot < target.getSlots(); targetSlot++) {
                    ItemStack simulatedRemainder = target.insertItem(targetSlot, preview, true);
                    int accepted = preview.getCount() - simulatedRemainder.getCount();
                    if (accepted <= 0) {
                        continue;
                    }

                    ItemStack extracted = source.extractItem(sourceSlot, accepted, false);
                    if (extracted.isEmpty()) {
                        return false;
                    }

                    ItemStack remainder = target.insertItem(targetSlot, extracted, false);
                    if (!remainder.isEmpty()) {
                        ItemStack returned = source.insertItem(sourceSlot, remainder, false);
                        if (!returned.isEmpty()) {
                            level.addFreshEntity(new ItemEntity(
                                    level, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, returned));
                        }
                    }
                    setChanged();
                    return extracted.getCount() > remainder.getCount();
                }
            }
        }
        return false;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        activeTicks = Math.max(0, Math.min(ACTIVE_TICKS, tag.getInt("ActiveTicks")));
        redstonePreviouslyPowered = tag.getBoolean("RedstonePreviouslyPowered");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("ActiveTicks", activeTicks);
        tag.putBoolean("RedstonePreviouslyPowered", redstonePreviouslyPowered);
    }
}
