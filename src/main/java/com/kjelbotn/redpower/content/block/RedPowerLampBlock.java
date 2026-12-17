package com.kjelbotn.redpower.content.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.loot.LootParams;
import java.util.List;

/** Colored RedPower lamp; inverted variants illuminate while unpowered. */
public final class RedPowerLampBlock extends Block {
    private final DyeColor color;
    private final boolean inverted;

    public RedPowerLampBlock(Properties properties, DyeColor color, boolean inverted) {
        super(properties);
        this.color = color;
        this.inverted = inverted;
        registerDefaultState(stateDefinition.any().setValue(BlockStateProperties.LIT, false));
    }
    public DyeColor getColor() { return color; }
    public boolean isInverted() { return inverted; }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide && oldState.getBlock() != this) updateLitState(level, pos);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
                                BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        if (!level.isClientSide) updateLitState(level, pos);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        return List.of(new ItemStack(this));
    }

    private void updateLitState(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!state.is(this)) return;
        boolean powered = level.hasNeighborSignal(pos);
        boolean shouldBeLit = inverted ? !powered : powered;
        if (state.getValue(BlockStateProperties.LIT) != shouldBeLit) {
            level.setBlock(pos, state.setValue(BlockStateProperties.LIT, shouldBeLit), 3);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlockStateProperties.LIT);
    }
}
