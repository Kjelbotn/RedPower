package com.kjelbotn.redpower.gametest;

import com.kjelbotn.redpower.RedPowerMod;
import com.kjelbotn.redpower.content.ModContent;
import com.kjelbotn.redpower.content.block.entity.AlloyFurnaceBlockEntity;
import com.kjelbotn.redpower.content.block.MicroblockCoverBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RedPowerMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CoreGameTests {
    private CoreGameTests() {
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void alloyFurnaceCreatesItsBlockEntity(GameTestHelper helper) {
        BlockPos relativePos = new BlockPos(1, 1, 1);
        helper.setBlock(relativePos, ModContent.ALLOY_FURNACE.get().defaultBlockState());

        BlockEntity blockEntity = helper.getLevel().getBlockEntity(helper.absolutePos(relativePos));
        helper.assertTrue(
                blockEntity instanceof AlloyFurnaceBlockEntity,
                "Alloy Furnace must create its registered block entity");

        AlloyFurnaceBlockEntity furnace = (AlloyFurnaceBlockEntity) blockEntity;
        helper.assertTrue(
                furnace.getContainerSize() == AlloyFurnaceBlockEntity.CONTAINER_SIZE,
                "Alloy Furnace must expose exactly eleven slots");

        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void handsawWearsWhenUsedInCrafting(GameTestHelper helper) {
        ItemStack saw = new ItemStack(ModContent.HANDSAW.get());
        ItemStack remainder = ModContent.HANDSAW.get().getCraftingRemainingItem(saw);
        helper.assertTrue(!remainder.isEmpty(), "A usable handsaw must remain after crafting");
        helper.assertTrue(remainder.getDamageValue() == 1, "A handsaw must lose one durability per cut");

        ItemStack nearlyBroken = new ItemStack(ModContent.HANDSAW.get());
        nearlyBroken.setDamageValue(nearlyBroken.getMaxDamage() - 1);
        ItemStack brokenRemainder = ModContent.HANDSAW.get().getCraftingRemainingItem(nearlyBroken);
        helper.assertTrue(brokenRemainder.isEmpty(), "A handsaw must break after its final cut");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void microblockCoverUsesOneEighthThickness(GameTestHelper helper) {
        BlockPos relativePos = new BlockPos(1, 1, 1);
        var state = ModContent.MICROBLOCK_COVER.get().defaultBlockState()
                .setValue(MicroblockCoverBlock.UP, true)
                .setValue(MicroblockCoverBlock.DOWN, true);
        helper.setBlock(relativePos, state);

        VoxelShape shape = state.getShape(helper.getLevel(), helper.absolutePos(relativePos));
        helper.assertTrue(
                Math.abs(shape.bounds().minY - 0.0D) < 0.0001D
                        && Math.abs(shape.bounds().maxY - 1.0D) < 0.0001D,
                "Opposing covers must occupy both outer one-eighth faces");
        helper.assertTrue(shape.toAabbs().size() == 2,
                "Two covers must coexist as separate collision components in one cell");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 300)
    public static void alloyFurnaceProcessesBrassRecipe(GameTestHelper helper) {
        BlockPos relativePos = new BlockPos(1, 1, 1);
        helper.setBlock(relativePos, ModContent.ALLOY_FURNACE.get().defaultBlockState());

        BlockEntity blockEntity = helper.getLevel().getBlockEntity(helper.absolutePos(relativePos));
        helper.assertTrue(
                blockEntity instanceof AlloyFurnaceBlockEntity,
                "Alloy Furnace must create its block entity before processing");

        AlloyFurnaceBlockEntity furnace = (AlloyFurnaceBlockEntity) blockEntity;

        // Shapeless alloy recipes use one ingredient per grid slot, like a crafting grid.
        furnace.setItem(AlloyFurnaceBlockEntity.FUEL_SLOT, new ItemStack(Items.COAL));
        furnace.setItem(1, new ItemStack(ModContent.COPPER_INGOT.get()));
        furnace.setItem(2, new ItemStack(ModContent.COPPER_INGOT.get()));
        furnace.setItem(3, new ItemStack(ModContent.COPPER_INGOT.get()));
        furnace.setItem(4, new ItemStack(ModContent.TIN_INGOT.get()));
        furnace.setChanged();

        helper.runAfterDelay(220, () -> {
            ItemStack output = furnace.getItem(AlloyFurnaceBlockEntity.OUTPUT_SLOT);
            helper.assertTrue(
                    output.is(ModContent.BRASS_INGOT.get()),
                    "Three copper and one tin must produce brass in the Alloy Furnace");
            helper.assertTrue(
                    output.getCount() == 8,
                    "One brass recipe must produce eight brass ingots");
            helper.assertTrue(
                    furnace.getItem(1).isEmpty()
                            && furnace.getItem(2).isEmpty()
                            && furnace.getItem(3).isEmpty()
                            && furnace.getItem(4).isEmpty(),
                    "The four consumed alloy ingredients must be removed");
            helper.succeed();
        });
    }
}
