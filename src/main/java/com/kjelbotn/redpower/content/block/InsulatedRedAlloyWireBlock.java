package com.kjelbotn.redpower.content.block;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A color-coded Red Alloy Wire. Insulated wires only propagate through wire
 * blocks of the same dye color, allowing independent circuits to cross.
 */
public final class InsulatedRedAlloyWireBlock extends RedAlloyWireBlock {
    private final DyeColor color;

    public InsulatedRedAlloyWireBlock(Properties properties, DyeColor color) {
        super(properties);
        this.color = color;
    }

    public DyeColor getColor() {
        return color;
    }

    @Override
    protected boolean connectsTo(BlockState otherState) {
        return otherState.getBlock() instanceof InsulatedRedAlloyWireBlock other
                && other.color == color;
    }
}
