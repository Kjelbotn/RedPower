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
import org.jetbrains.annotations.Nullable;

/** Server-side item extraction and delivery through a bounded pneumatic network. */
public final class TransposerBlockEntity extends BlockEntity {
    public static final int TRANSFER_INTERVAL_TICKS = 4;
    public static final int MAX_ITEMS_PER_TRANSFER = 8;
    private int cooldown;
    private int activeTicks;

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

        if (transposer.cooldown > 0) {
            transposer.cooldown--;
            return;
        }
        transposer.cooldown = TRANSFER_INTERVAL_TICKS;

        Direction facing = state.getValue(TransposerBlock.FACING);
        Direction sourceSide = facing.getOpposite();
        BlockPos sourcePos = pos.relative(sourceSide);
        BlockPos firstTube = pos.relative(facing);
        IItemHandler source = level.getCapability(
                Capabilities.ItemHandler.BLOCK, sourcePos, facing);
        if (source == null || !level.hasChunkAt(firstTube)) {
            return;
        }

        PneumaticTubeNetwork.Destination destination =
                PneumaticTubeNetwork.findDestination(level, firstTube, sourcePos, pos);
        if (destination == null) {
            return;
        }

        if (transposer.transferOneBatch(level, pos, source, destination.handler())) {
            transposer.activeTicks = TRANSFER_INTERVAL_TICKS;
            BlockState current = level.getBlockState(pos);
            if (!current.getValue(TransposerBlock.ACTIVE)) {
                level.setBlock(pos, current.setValue(TransposerBlock.ACTIVE, true), 3);
            }
        }
    }

    private boolean transferOneBatch(
            Level level, BlockPos pos, IItemHandler source, IItemHandler destination) {
        for (int sourceSlot = 0; sourceSlot < source.getSlots(); sourceSlot++) {
            ItemStack preview = source.extractItem(sourceSlot, MAX_ITEMS_PER_TRANSFER, true);
            if (preview.isEmpty()) {
                continue;
            }

            for (int destinationSlot = 0; destinationSlot < destination.getSlots(); destinationSlot++) {
                ItemStack simulatedRemainder = destination.insertItem(destinationSlot, preview, true);
                int accepted = preview.getCount() - simulatedRemainder.getCount();
                if (accepted <= 0) {
                    continue;
                }

                ItemStack extracted = source.extractItem(sourceSlot, accepted, false);
                if (extracted.isEmpty()) {
                    return false;
                }

                ItemStack remainder = destination.insertItem(destinationSlot, extracted, false);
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
        return false;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        cooldown = Math.max(0, Math.min(TRANSFER_INTERVAL_TICKS, tag.getInt("Cooldown")));
        activeTicks = Math.max(0, Math.min(TRANSFER_INTERVAL_TICKS, tag.getInt("ActiveTicks")));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Cooldown", cooldown);
        tag.putInt("ActiveTicks", activeTicks);
    }
}
