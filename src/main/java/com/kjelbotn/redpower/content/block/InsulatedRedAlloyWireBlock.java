package com.kjelbotn.redpower.content.block;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A color-coded Red Alloy Wire. Insulated wires connect to matching insulated
 * colors and to uninsulated wire, but never bridge two different insulated colors.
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
        if (!(otherState.getBlock() instanceof RedAlloyWireBlock)) {
            return false;
        }
        if (otherState.getBlock() instanceof InsulatedRedAlloyWireBlock other) {
            return other.color == color;
        }
        return true;
    }
}
