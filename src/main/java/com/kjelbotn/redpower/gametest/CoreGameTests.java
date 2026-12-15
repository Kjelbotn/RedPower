package com.kjelbotn.redpower.gametest;

import com.kjelbotn.redpower.RedPowerMod;
import com.kjelbotn.redpower.content.ModContent;
import com.kjelbotn.redpower.content.block.entity.AlloyFurnaceBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestHolder;
import net.minecraft.gametest.framework.PrefixGameTestTemplate;
import net.minecraft.world.level.block.entity.BlockEntity;

@GameTestHolder(RedPowerMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CoreGameTests {
    private CoreGameTests() {
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void alloyFurnaceCreatesItsBlockEntity(GameTestHelper helper) {
        BlockPos relativePos = new BlockPos(1, 1, 1);
        helper.setBlock(relativePos, ModContent.ALLOY_FURNACE.get().defaultBlockState());

        BlockPos absolutePos = helper.absolutePos(relativePos);
        BlockEntity blockEntity = helper.getLevel().getBlockEntity(absolutePos);

        helper.assertTrue(
                blockEntity instanceof AlloyFurnaceBlockEntity,
                "Alloy Furnace must create its registered block entity");

        AlloyFurnaceBlockEntity furnace = (AlloyFurnaceBlockEntity) blockEntity;
        helper.assertTrue(
                furnace.getContainerSize() == AlloyFurnaceBlockEntity.CONTAINER_SIZE,
                "Alloy Furnace must expose exactly eleven slots");

        helper.succeed();
    }
}
