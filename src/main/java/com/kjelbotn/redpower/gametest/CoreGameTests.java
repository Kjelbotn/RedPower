package com.kjelbotn.redpower.gametest;

import com.kjelbotn.redpower.RedPowerMod;
import com.kjelbotn.redpower.content.ModContent;
import com.kjelbotn.redpower.content.item.ScrewdriverItem;
import com.kjelbotn.redpower.content.block.entity.AlloyFurnaceBlockEntity;
import com.kjelbotn.redpower.content.block.entity.TimerBlockEntity;
import com.kjelbotn.redpower.content.block.entity.SequencerBlockEntity;
import com.kjelbotn.redpower.content.block.entity.StateCellBlockEntity;
import com.kjelbotn.redpower.content.block.entity.PulseFormerBlockEntity;
import com.kjelbotn.redpower.content.block.entity.SynchronizerBlockEntity;
import com.kjelbotn.redpower.content.block.entity.CounterBlockEntity;
import com.kjelbotn.redpower.content.block.MicroblockCoverBlock;
import com.kjelbotn.redpower.content.block.LogicGateBlock;
import com.kjelbotn.redpower.content.block.ToggleLatchBlock;
import com.kjelbotn.redpower.content.block.RSLatchBlock;
import com.kjelbotn.redpower.content.block.PulseFormerBlock;
import com.kjelbotn.redpower.content.block.SynchronizerBlock;
import com.kjelbotn.redpower.content.block.CounterBlock;
import com.kjelbotn.redpower.content.block.TransposerBlock;
import com.kjelbotn.redpower.content.block.StateCellBlock;
import com.kjelbotn.redpower.content.block.TimerBlock;
import com.kjelbotn.redpower.content.block.SequencerBlock;
import com.kjelbotn.redpower.content.block.RedAlloyWireBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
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
        helper.assertTrue(((MicroblockCoverBlock) ModContent.MICROBLOCK_COVER.get()).getOccupiedFaceCount(state) == 2,
                "A combined cell must retain the count of its individual cover pieces");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void microblockCoverRotationAndMirrorPreserveFaces(GameTestHelper helper) {
        var block = (MicroblockCoverBlock) ModContent.MICROBLOCK_COVER.get();
        var state = block.defaultBlockState()
                .setValue(MicroblockCoverBlock.UP, true)
                .setValue(MicroblockCoverBlock.NORTH, true);

        var rotated = block.rotateFaces(state, Rotation.CLOCKWISE_90);
        helper.assertTrue(rotated.getValue(MicroblockCoverBlock.UP),
                "Rotating a cover cell must preserve its vertical face");
        helper.assertTrue(rotated.getValue(MicroblockCoverBlock.EAST),
                "A north cover must rotate to the east");
        helper.assertTrue(!rotated.getValue(MicroblockCoverBlock.NORTH),
                "Rotation must clear the original north face when it moves");

        var mirrored = block.mirrorFaces(state, Mirror.FRONT_BACK);
        helper.assertTrue(mirrored.getValue(MicroblockCoverBlock.UP),
                "Mirroring a cover cell must preserve its vertical face");
        helper.assertTrue(mirrored.getValue(MicroblockCoverBlock.SOUTH),
                "Front-back mirroring must move a north cover to the south");
        helper.assertTrue(!mirrored.getValue(MicroblockCoverBlock.NORTH),
                "Mirroring must clear the original north face when it moves");
        helper.succeed();
    }


    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 80)
    public static void insulatedRedAlloyWiresIsolateDifferentColors(GameTestHelper helper) {
        BlockPos sourcePos = new BlockPos(1, 1, 1);
        BlockPos whiteFirst = new BlockPos(2, 1, 1);
        BlockPos whiteSecond = new BlockPos(3, 1, 1);
        BlockPos redWire = new BlockPos(4, 1, 1);
        helper.setBlock(new BlockPos(2, 0, 1), Blocks.STONE);
        helper.setBlock(new BlockPos(3, 0, 1), Blocks.STONE);
        helper.setBlock(new BlockPos(4, 0, 1), Blocks.STONE);
        helper.setBlock(sourcePos, Blocks.REDSTONE_BLOCK);
        helper.setBlock(whiteFirst, ModContent.INSULATED_RED_ALLOY_WIRE_BLOCKS.get(DyeColor.WHITE).get().defaultBlockState());
        helper.setBlock(whiteSecond, ModContent.INSULATED_RED_ALLOY_WIRE_BLOCKS.get(DyeColor.WHITE).get().defaultBlockState());
        helper.setBlock(redWire, ModContent.INSULATED_RED_ALLOY_WIRE_BLOCKS.get(DyeColor.RED).get().defaultBlockState());

        helper.runAfterDelay(5, () -> {
            helper.assertTrue(helper.getBlockState(whiteFirst).getValue(RedAlloyWireBlock.POWER) == 255,
                    "A white insulated wire must receive the adjacent redstone source");
            helper.assertTrue(helper.getBlockState(whiteSecond).getValue(RedAlloyWireBlock.POWER) == 254,
                    "Wires of the same color must transmit and attenuate signal");
            helper.assertTrue(helper.getBlockState(redWire).getValue(RedAlloyWireBlock.POWER) == 0,
                    "A different wire color must not conduct across an insulated crossing");
            helper.succeed();
        });
    }


    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 80)
    public static void logicGatesEvaluateDirectionalInputs(GameTestHelper helper) {
        BlockPos gatePos = new BlockPos(3, 1, 3);
        helper.setBlock(new BlockPos(3, 0, 3), Blocks.STONE);
        helper.setBlock(new BlockPos(2, 1, 3), Blocks.REDSTONE_BLOCK);
        helper.setBlock(gatePos, ModContent.AND_GATE.get().defaultBlockState()
                .setValue(LogicGateBlock.FACING, Direction.NORTH));
        helper.runAfterDelay(3, () -> {
            helper.assertTrue(!helper.getBlockState(gatePos).getValue(BlockStateProperties.POWERED),
                    "An AND gate must remain off with only one active input");
            helper.setBlock(new BlockPos(4, 1, 3), Blocks.REDSTONE_BLOCK);
            helper.runAfterDelay(3, () -> {
                var state = helper.getBlockState(gatePos);
                helper.assertTrue(state.getValue(BlockStateProperties.POWERED),
                        "An AND gate must turn on when both side inputs are powered");
                helper.assertTrue(ModContent.AND_GATE.get().getSignal(state, helper.getLevel(),
                                helper.absolutePos(gatePos), Direction.SOUTH) == 15,
                        "A powered gate must emit full signal toward its front");
                helper.succeed();
            });
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 60)
    public static void orGateActivatesFromEitherInput(GameTestHelper helper) {
        BlockPos gatePos = new BlockPos(3, 1, 3);
        helper.setBlock(new BlockPos(3, 0, 3), Blocks.STONE);
        helper.setBlock(new BlockPos(2, 1, 3), Blocks.REDSTONE_BLOCK);
        helper.setBlock(gatePos, ModContent.OR_GATE.get().defaultBlockState()
                .setValue(LogicGateBlock.FACING, Direction.NORTH));
        helper.runAfterDelay(3, () -> {
            helper.assertTrue(helper.getBlockState(gatePos).getValue(BlockStateProperties.POWERED),
                    "An OR gate must activate when either input is powered");
            helper.succeed();
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 60)
    public static void xorGateActivatesForExactlyOneInput(GameTestHelper helper) {
        BlockPos gatePos = new BlockPos(3, 1, 3);
        helper.setBlock(new BlockPos(3, 0, 3), Blocks.STONE);
        helper.setBlock(new BlockPos(2, 1, 3), Blocks.REDSTONE_BLOCK);
        helper.setBlock(gatePos, ModContent.XOR_GATE.get().defaultBlockState()
                .setValue(LogicGateBlock.FACING, Direction.NORTH));
        helper.runAfterDelay(3, () -> {
            helper.assertTrue(helper.getBlockState(gatePos).getValue(BlockStateProperties.POWERED),
                    "An XOR gate must activate when exactly one input is powered");
            helper.setBlock(new BlockPos(4, 1, 3), Blocks.REDSTONE_BLOCK);
            helper.runAfterDelay(3, () -> {
                helper.assertTrue(!helper.getBlockState(gatePos).getValue(BlockStateProperties.POWERED),
                        "An XOR gate must turn off when both inputs are powered");
                helper.succeed();
            });
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 60)
    public static void notGateInvertsItsLeftInput(GameTestHelper helper) {
        BlockPos gatePos = new BlockPos(3, 1, 3);
        helper.setBlock(new BlockPos(3, 0, 3), Blocks.STONE);
        helper.setBlock(gatePos, ModContent.NOT_GATE.get().defaultBlockState()
                .setValue(LogicGateBlock.FACING, Direction.NORTH));
        helper.runAfterDelay(3, () -> {
            helper.assertTrue(helper.getBlockState(gatePos).getValue(BlockStateProperties.POWERED),
                    "A NOT gate must output power when its left input is off");
            helper.setBlock(new BlockPos(2, 1, 3), Blocks.REDSTONE_BLOCK);
            helper.runAfterDelay(3, () -> {
                helper.assertTrue(!helper.getBlockState(gatePos).getValue(BlockStateProperties.POWERED),
                        "A NOT gate must switch off when its left input is powered");
                helper.succeed();
            });
        });
    }


    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 60)
    public static void nandGateOnlyTurnsOffWhenBothInputsArePowered(GameTestHelper helper) {
        BlockPos gatePos = new BlockPos(3, 1, 3);
        helper.setBlock(new BlockPos(3, 0, 3), Blocks.STONE);
        helper.setBlock(new BlockPos(2, 1, 3), Blocks.REDSTONE_BLOCK);
        helper.setBlock(gatePos, ModContent.NAND_GATE.get().defaultBlockState()
                .setValue(LogicGateBlock.FACING, Direction.NORTH));
        helper.runAfterDelay(3, () -> {
            helper.assertTrue(helper.getBlockState(gatePos).getValue(BlockStateProperties.POWERED),
                    "A NAND gate must remain on when only one input is powered");
            helper.setBlock(new BlockPos(4, 1, 3), Blocks.REDSTONE_BLOCK);
            helper.runAfterDelay(3, () -> {
                helper.assertTrue(!helper.getBlockState(gatePos).getValue(BlockStateProperties.POWERED),
                        "A NAND gate must turn off when both inputs are powered");
                helper.succeed();
            });
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 60)
    public static void norGateTurnsOnOnlyWhenBothInputsAreOff(GameTestHelper helper) {
        BlockPos gatePos = new BlockPos(3, 1, 3);
        helper.setBlock(new BlockPos(3, 0, 3), Blocks.STONE);
        helper.setBlock(gatePos, ModContent.NOR_GATE.get().defaultBlockState()
                .setValue(LogicGateBlock.FACING, Direction.NORTH));
        helper.runAfterDelay(3, () -> {
            helper.assertTrue(helper.getBlockState(gatePos).getValue(BlockStateProperties.POWERED),
                    "A NOR gate must output when both inputs are off");
            helper.setBlock(new BlockPos(2, 1, 3), Blocks.REDSTONE_BLOCK);
            helper.runAfterDelay(3, () -> {
                helper.assertTrue(!helper.getBlockState(gatePos).getValue(BlockStateProperties.POWERED),
                        "A NOR gate must turn off when either input is powered");
                helper.succeed();
            });
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 60)
    public static void xnorGateActivatesWhenInputsMatch(GameTestHelper helper) {
        BlockPos gatePos = new BlockPos(3, 1, 3);
        helper.setBlock(new BlockPos(3, 0, 3), Blocks.STONE);
        helper.setBlock(gatePos, ModContent.XNOR_GATE.get().defaultBlockState()
                .setValue(LogicGateBlock.FACING, Direction.NORTH));
        helper.runAfterDelay(3, () -> {
            helper.assertTrue(helper.getBlockState(gatePos).getValue(BlockStateProperties.POWERED),
                    "An XNOR gate must be on when both inputs are off");
            helper.setBlock(new BlockPos(2, 1, 3), Blocks.REDSTONE_BLOCK);
            helper.runAfterDelay(3, () -> {
                helper.assertTrue(!helper.getBlockState(gatePos).getValue(BlockStateProperties.POWERED),
                        "An XNOR gate must turn off when the inputs differ");
                helper.setBlock(new BlockPos(4, 1, 3), Blocks.REDSTONE_BLOCK);
                helper.runAfterDelay(3, () -> {
                    helper.assertTrue(helper.getBlockState(gatePos).getValue(BlockStateProperties.POWERED),
                            "An XNOR gate must return on when both inputs are powered");
                    helper.succeed();
                });
            });
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 60)
    public static void redAlloyWireProvidesMekanismCompatibleRedstoneInput(GameTestHelper helper) {
        BlockPos wirePos = new BlockPos(2, 1, 2);
        BlockPos machinePos = new BlockPos(3, 1, 2);
        helper.setBlock(new BlockPos(2, 0, 2), Blocks.STONE);
        helper.setBlock(wirePos, ModContent.RED_ALLOY_WIRE.get().defaultBlockState()
                .setValue(RedAlloyWireBlock.POWER, 204));
        helper.setBlock(machinePos, Blocks.IRON_BLOCK);

        helper.runAfterDelay(2, () -> {
            BlockPos absoluteMachinePos = helper.absolutePos(machinePos);
            helper.assertTrue(helper.getLevel().hasNeighborSignal(absoluteMachinePos),
                    "A Mekanism-style machine must detect RedPower wire through vanilla hasNeighborSignal");
            helper.assertTrue(helper.getLevel().getBestNeighborSignal(absoluteMachinePos) == 12,
                    "A Mekanism-style machine must receive the wire actual 0-15 signal strength");
            helper.assertTrue(helper.getLevel().getDirectSignalTo(absoluteMachinePos) == 12,
                    "Red Alloy Wire must also expose its power as a direct signal to adjacent consumers");
            helper.succeed();
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 60)
    public static void logicGateCanControlMekanismCompatibleMachineInput(GameTestHelper helper) {
        BlockPos gatePos = new BlockPos(3, 1, 3);
        BlockPos machinePos = new BlockPos(3, 1, 2);
        helper.setBlock(new BlockPos(3, 0, 3), Blocks.STONE);
        helper.setBlock(new BlockPos(2, 1, 3), Blocks.REDSTONE_BLOCK);
        helper.setBlock(new BlockPos(4, 1, 3), Blocks.REDSTONE_BLOCK);
        helper.setBlock(gatePos, ModContent.AND_GATE.get().defaultBlockState()
                .setValue(LogicGateBlock.FACING, Direction.NORTH));
        helper.setBlock(machinePos, Blocks.IRON_BLOCK);

        helper.runAfterDelay(3, () -> {
            helper.assertTrue(helper.getLevel().hasNeighborSignal(helper.absolutePos(machinePos)),
                    "A powered RedPower logic gate must be visible to Mekanism-style redstone control");
            helper.assertTrue(helper.getLevel().getBestNeighborSignal(helper.absolutePos(machinePos)) == 15,
                    "A logic gate must deliver full-strength control signal toward its output face");
            helper.succeed();
        });
    }


    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 80)
    public static void timerEmitsAdjustableTwoTickRedstonePulse(GameTestHelper helper) {
        BlockPos timerPos = new BlockPos(3, 1, 3);
        BlockPos frontMachinePos = new BlockPos(3, 1, 2);
        BlockPos leftMachinePos = new BlockPos(2, 1, 3);
        BlockPos rightMachinePos = new BlockPos(4, 1, 3);
        BlockPos rearMachinePos = new BlockPos(3, 1, 4);
        helper.setBlock(new BlockPos(3, 0, 3), Blocks.STONE);
        helper.setBlock(timerPos, ModContent.TIMER.get().defaultBlockState()
                .setValue(TimerBlock.FACING, Direction.NORTH));
        helper.setBlock(frontMachinePos, Blocks.IRON_BLOCK);
        helper.setBlock(leftMachinePos, Blocks.IRON_BLOCK);
        helper.setBlock(rightMachinePos, Blocks.IRON_BLOCK);
        helper.setBlock(rearMachinePos, Blocks.IRON_BLOCK);

        BlockEntity blockEntity = helper.getLevel().getBlockEntity(helper.absolutePos(timerPos));
        helper.assertTrue(blockEntity instanceof TimerBlockEntity,
                "The Timer must create its registered block entity");
        TimerBlockEntity timer = (TimerBlockEntity) blockEntity;
        helper.assertTrue(timer.getPeriodTicks() == TimerBlockEntity.DEFAULT_PERIOD_TICKS,
                "The Timer must start with a forty-tick (two-second) interval");

        helper.runAfterDelay(41, () -> {
            var poweredState = helper.getBlockState(timerPos);
            helper.assertTrue(poweredState.getValue(BlockStateProperties.POWERED),
                    "The Timer must enter its pulse state after one period");
            helper.assertTrue(helper.getLevel().hasNeighborSignal(helper.absolutePos(frontMachinePos)),
                    "The Timer front output must be visible to standard redstone consumers");
            helper.assertTrue(helper.getLevel().getBestNeighborSignal(helper.absolutePos(frontMachinePos)) == 15,
                    "The Timer front output must emit a full-strength redstone pulse");
            helper.assertTrue(helper.getLevel().getBestNeighborSignal(helper.absolutePos(leftMachinePos)) == 15
                            && helper.getLevel().getBestNeighborSignal(helper.absolutePos(rightMachinePos)) == 15,
                    "The Timer must also pulse on both horizontal side outputs");
            helper.assertTrue(helper.getLevel().getBestNeighborSignal(helper.absolutePos(rearMachinePos)) == 0,
                    "The Timer rear input must not act as an output");
            helper.runAfterDelay(2, () -> {
                helper.assertTrue(!helper.getBlockState(timerPos).getValue(BlockStateProperties.POWERED),
                        "The Timer pulse must end after two ticks");
                helper.succeed();
            });
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void timerCyclesItsSavedIntervalPresets(GameTestHelper helper) {
        BlockPos timerPos = new BlockPos(2, 1, 2);
        helper.setBlock(new BlockPos(2, 0, 2), Blocks.STONE);
        helper.setBlock(timerPos, ModContent.TIMER.get().defaultBlockState());
        BlockEntity blockEntity = helper.getLevel().getBlockEntity(helper.absolutePos(timerPos));
        helper.assertTrue(blockEntity instanceof TimerBlockEntity,
                "The Timer must create its block entity before interval adjustment");
        TimerBlockEntity timer = (TimerBlockEntity) blockEntity;
        helper.assertTrue(timer.cyclePeriod() == 80,
                "The first interval adjustment must advance from forty to eighty ticks");
        helper.assertTrue(timer.getTicksUntilPulse() == 80,
                "Changing the interval must restart the pulse phase using the new period");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 120)
    public static void timerPausesWhileItsRearInputIsPowered(GameTestHelper helper) {
        BlockPos timerPos = new BlockPos(3, 1, 3);
        BlockPos rearInputPos = new BlockPos(3, 1, 4);
        helper.setBlock(new BlockPos(3, 0, 3), Blocks.STONE);
        helper.setBlock(timerPos, ModContent.TIMER.get().defaultBlockState()
                .setValue(TimerBlock.FACING, Direction.NORTH));
        helper.setBlock(rearInputPos, Blocks.REDSTONE_BLOCK);

        BlockEntity blockEntity = helper.getLevel().getBlockEntity(helper.absolutePos(timerPos));
        helper.assertTrue(blockEntity instanceof TimerBlockEntity,
                "The Timer must create its block entity before testing the stop input");
        TimerBlockEntity timer = (TimerBlockEntity) blockEntity;

        helper.runAfterDelay(45, () -> {
            helper.assertTrue(!helper.getBlockState(timerPos).getValue(BlockStateProperties.POWERED),
                    "A powered rear input must hold the Timer stopped");
            helper.assertTrue(timer.getTicksUntilPulse() == TimerBlockEntity.DEFAULT_PERIOD_TICKS,
                    "The Timer countdown must pause while its stop input is powered");

            helper.setBlock(rearInputPos, Blocks.AIR);
            helper.runAfterDelay(39, () -> {
                helper.assertTrue(!helper.getBlockState(timerPos).getValue(BlockStateProperties.POWERED),
                        "The Timer must resume from its saved remaining interval");
                helper.runAfterDelay(2, () -> {
                    helper.assertTrue(helper.getBlockState(timerPos).getValue(BlockStateProperties.POWERED),
                            "The Timer must pulse after the remaining interval elapses");
                    helper.succeed();
                });
            });
        });
    }


    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void screwdriverRotatesDirectionalMachinesBothWays(GameTestHelper helper) {
        var timerState = ModContent.TIMER.get().defaultBlockState()
                .setValue(TimerBlock.FACING, Direction.NORTH);
        var rotated = ScrewdriverItem.rotateState(timerState, false);
        helper.assertTrue(rotated.getValue(TimerBlock.FACING) == Direction.EAST,
                "A normal screwdriver use must rotate a directional block clockwise");
        var reversed = ScrewdriverItem.rotateState(rotated, true);
        helper.assertTrue(reversed.getValue(TimerBlock.FACING) == Direction.NORTH,
                "Sneak-use must rotate a directional block counter-clockwise");

        var gateState = ModContent.AND_GATE.get().defaultBlockState()
                .setValue(LogicGateBlock.FACING, Direction.WEST);
        var rotatedGate = ScrewdriverItem.rotateState(gateState, false);
        helper.assertTrue(rotatedGate.getValue(LogicGateBlock.FACING) == Direction.NORTH,
                "The screwdriver must rotate logic gates as well as machines");
        helper.succeed();
    }


    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 60)
    public static void sequencerAdvancesThroughFourWorldTimeSteps(GameTestHelper helper) {
        helper.assertTrue(SequencerBlockEntity.stepAt(0, 20) == 0,
                "The sequencer must begin at step zero at the start of a cycle");
        helper.assertTrue(SequencerBlockEntity.stepAt(19, 20) == 0,
                "The sequencer must hold each output for the configured interval");
        helper.assertTrue(SequencerBlockEntity.stepAt(20, 20) == 1
                        && SequencerBlockEntity.stepAt(40, 20) == 2
                        && SequencerBlockEntity.stepAt(60, 20) == 3
                        && SequencerBlockEntity.stepAt(80, 20) == 0,
                "The sequencer must cycle through all four outputs and repeat");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 60)
    public static void sequencerEmitsSignalOnExactlyOneMekanismCompatibleOutput(GameTestHelper helper) {
        BlockPos sequencerPos = new BlockPos(3, 1, 3);
        helper.setBlock(new BlockPos(3, 0, 3), Blocks.STONE);
        helper.getLevel().setDayTime(0L);
        var sequencerState = ModContent.SEQUENCER.get().defaultBlockState()
                .setValue(SequencerBlock.FACING, Direction.NORTH);
        Direction outputDirection = SequencerBlock.getOutputDirection(sequencerState);
        BlockPos outputMachinePos = sequencerPos.relative(outputDirection);
        BlockPos backMachinePos = sequencerPos.relative(outputDirection.getOpposite());
        helper.setBlock(sequencerPos, sequencerState);
        helper.setBlock(outputMachinePos, Blocks.IRON_BLOCK);
        helper.setBlock(backMachinePos, Blocks.IRON_BLOCK);

        helper.runAfterDelay(3, () -> {
            helper.assertTrue(helper.getLevel().hasNeighborSignal(helper.absolutePos(outputMachinePos)),
                    "The active sequencer side must be visible to a Mekanism-style machine");
            helper.assertTrue(helper.getLevel().getBestNeighborSignal(helper.absolutePos(outputMachinePos)) == 15,
                    "The active sequencer output must provide full-strength redstone");
            helper.assertTrue(helper.getLevel().getBestNeighborSignal(helper.absolutePos(backMachinePos)) == 0,
                    "The sequencer must not emit on inactive sides");
            helper.succeed();
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void sequencerSupportsReverseRotationDirection(GameTestHelper helper) {
        var state = ModContent.SEQUENCER.get().defaultBlockState()
                .setValue(SequencerBlock.FACING, Direction.NORTH)
                .setValue(SequencerBlock.STEP, 1)
                .setValue(SequencerBlock.REVERSED, false);
        helper.assertTrue(SequencerBlock.getOutputDirection(state) == Direction.EAST,
                "The default sequencer direction must advance clockwise");
        var reversed = state.setValue(SequencerBlock.REVERSED, true);
        helper.assertTrue(SequencerBlock.getOutputDirection(reversed) == Direction.WEST,
                "Reverse mode must advance counter-clockwise");
        helper.succeed();
    }


    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void sequencerDirectionCanBeReversedInPlace(GameTestHelper helper) {
        BlockPos sequencerPos = new BlockPos(2, 1, 2);
        helper.setBlock(new BlockPos(2, 0, 2), Blocks.STONE);
        helper.setBlock(sequencerPos, ModContent.SEQUENCER.get().defaultBlockState());
        BlockEntity blockEntity = helper.getLevel().getBlockEntity(helper.absolutePos(sequencerPos));
        helper.assertTrue(blockEntity instanceof SequencerBlockEntity,
                "The Sequencer must create its registered block entity");
        SequencerBlockEntity sequencer = (SequencerBlockEntity) blockEntity;
        helper.assertTrue(!helper.getBlockState(sequencerPos).getValue(SequencerBlock.REVERSED),
                "The Sequencer must start in clockwise mode");
        sequencer.toggleDirection();
        helper.assertTrue(helper.getBlockState(sequencerPos).getValue(SequencerBlock.REVERSED),
                "The screwdriver reverse action must persist counter-clockwise mode");
        helper.succeed();
    }


    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 60)
    public static void redPowerLampLightsWhenPoweredAndTurnsOffWhenUnpowered(GameTestHelper helper) {
        BlockPos lampPos = new BlockPos(2, 1, 2);
        BlockPos sourcePos = new BlockPos(3, 1, 2);
        helper.setBlock(lampPos, ModContent.LAMPS.get(DyeColor.RED).get().defaultBlockState());
        helper.setBlock(sourcePos, Blocks.REDSTONE_BLOCK);
        helper.runAfterDelay(3, () -> {
            var litState = helper.getBlockState(lampPos);
            helper.assertTrue(litState.getValue(BlockStateProperties.LIT),
                    "A standard RedPower lamp must turn on when adjacent redstone power is present");
            helper.assertTrue(litState.getLightEmission() == 15,
                    "A lit RedPower lamp must emit maximum white block light");
            helper.setBlock(sourcePos, Blocks.AIR);
            helper.runAfterDelay(3, () -> {
                var unlitState = helper.getBlockState(lampPos);
                helper.assertTrue(!unlitState.getValue(BlockStateProperties.LIT),
                        "A standard RedPower lamp must turn off when redstone power is removed");
                helper.assertTrue(unlitState.getLightEmission() == 0,
                        "An unlit RedPower lamp must emit no block light");
                helper.succeed();
            });
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 60)
    public static void invertedRedPowerLampLightsWithoutPower(GameTestHelper helper) {
        BlockPos lampPos = new BlockPos(2, 1, 2);
        BlockPos sourcePos = new BlockPos(3, 1, 2);
        helper.setBlock(lampPos, ModContent.INVERTED_LAMPS.get(DyeColor.BLUE).get().defaultBlockState());
        helper.runAfterDelay(2, () -> {
            var litState = helper.getBlockState(lampPos);
            helper.assertTrue(litState.getValue(BlockStateProperties.LIT),
                    "An inverted RedPower lamp must start lit when no redstone signal is present");
            helper.setBlock(sourcePos, Blocks.REDSTONE_BLOCK);
            helper.runAfterDelay(3, () -> {
                var unlitState = helper.getBlockState(lampPos);
                helper.assertTrue(!unlitState.getValue(BlockStateProperties.LIT),
                        "An inverted RedPower lamp must turn off when redstone power is applied");
                helper.succeed();
            });
        });
    }


    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 80)
    public static void toggleLatchChangesOnlyOnRisingEdgesAndDrivesMekanismInput(GameTestHelper helper) {
        BlockPos latchPos = new BlockPos(3, 1, 3);
        BlockPos inputPos = new BlockPos(3, 1, 4);
        BlockPos machinePos = new BlockPos(3, 1, 2);
        helper.setBlock(new BlockPos(3, 0, 3), Blocks.STONE);
        helper.setBlock(latchPos, ModContent.TOGGLE_LATCH.get().defaultBlockState()
                .setValue(ToggleLatchBlock.FACING, Direction.NORTH));
        helper.setBlock(machinePos, Blocks.IRON_BLOCK);
        helper.setBlock(inputPos, Blocks.REDSTONE_BLOCK);

        helper.runAfterDelay(3, () -> {
            helper.assertTrue(helper.getBlockState(latchPos).getValue(BlockStateProperties.POWERED),
                    "The first rising input edge must turn the Toggle Latch on");
            helper.assertTrue(helper.getLevel().hasNeighborSignal(helper.absolutePos(machinePos))
                            && helper.getLevel().getBestNeighborSignal(helper.absolutePos(machinePos)) == 15,
                    "The Toggle Latch output must be visible to Mekanism-style machine redstone control");

            helper.setBlock(inputPos, Blocks.AIR);
            helper.runAfterDelay(3, () -> {
                helper.assertTrue(helper.getBlockState(latchPos).getValue(BlockStateProperties.POWERED),
                        "The falling input edge must not change the remembered output state");

                helper.setBlock(inputPos, Blocks.REDSTONE_BLOCK);
                helper.runAfterDelay(3, () -> {
                    helper.assertTrue(!helper.getBlockState(latchPos).getValue(BlockStateProperties.POWERED),
                            "The next rising input edge must toggle the output off");
                    helper.assertTrue(helper.getLevel().getBestNeighborSignal(helper.absolutePos(machinePos)) == 0,
                            "The Mekanism-style machine must stop receiving power when the latch turns off");
                    helper.succeed();
                });
            });
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 100)
    public static void stateCellHoldsPrimaryOutputThenEmitsMekanismCompatibleFinishPulse(GameTestHelper helper) {
        BlockPos cellPos = new BlockPos(3, 1, 3);
        BlockPos inputPos = cellPos.relative(Direction.NORTH);
        BlockPos primaryMachinePos = cellPos.relative(Direction.WEST);
        BlockPos finishMachinePos = cellPos.relative(Direction.SOUTH);
        helper.setBlock(new BlockPos(3, 0, 3), Blocks.STONE);
        helper.setBlock(cellPos, ModContent.STATE_CELL.get().defaultBlockState()
                .setValue(StateCellBlock.FACING, Direction.NORTH));
        helper.setBlock(primaryMachinePos, Blocks.IRON_BLOCK);
        helper.setBlock(finishMachinePos, Blocks.IRON_BLOCK);
        helper.setBlock(inputPos, Blocks.REDSTONE_BLOCK);
        BlockEntity entity = helper.getLevel().getBlockEntity(helper.absolutePos(cellPos));
        helper.assertTrue(entity instanceof StateCellBlockEntity, "The State Cell must create its block entity");
        helper.runAfterDelay(3, () -> {
            helper.assertTrue(helper.getBlockState(cellPos).getValue(BlockStateProperties.POWERED),
                    "The primary output must stay active while the input is powered");
            helper.assertTrue(helper.getLevel().hasNeighborSignal(helper.absolutePos(primaryMachinePos))
                            && helper.getLevel().getBestNeighborSignal(helper.absolutePos(primaryMachinePos)) == 15,
                    "The primary output must be visible to Mekanism-style redstone control");
            helper.assertTrue(helper.getLevel().getBestNeighborSignal(helper.absolutePos(finishMachinePos)) == 0,
                    "The completion output must remain off while the input is active");
            helper.setBlock(inputPos, Blocks.AIR);
            helper.runAfterDelay(StateCellBlockEntity.DEFAULT_PERIOD_TICKS + 1, () -> {
                helper.assertTrue(!helper.getBlockState(cellPos).getValue(BlockStateProperties.POWERED),
                        "The primary output must switch off after the trailing hold interval");
                helper.assertTrue(helper.getBlockState(cellPos).getValue(StateCellBlock.FINISH_PULSE),
                        "The State Cell must emit a completion pulse when the hold interval expires");
                helper.assertTrue(helper.getLevel().getBestNeighborSignal(helper.absolutePos(finishMachinePos)) == 15,
                        "The completion pulse must use vanilla redstone signal APIs for machine compatibility");
                helper.runAfterDelay(StateCellBlockEntity.FINISH_PULSE_TICKS + 1, () -> {
                    helper.assertTrue(!helper.getBlockState(cellPos).getValue(StateCellBlock.FINISH_PULSE),
                            "The completion pulse must return off after two ticks");
                    helper.succeed();
                });
            });
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void stateCellCyclesItsSavedHoldInterval(GameTestHelper helper) {
        BlockPos cellPos = new BlockPos(2, 1, 2);
        helper.setBlock(new BlockPos(2, 0, 2), Blocks.STONE);
        helper.setBlock(cellPos, ModContent.STATE_CELL.get().defaultBlockState());
        BlockEntity entity = helper.getLevel().getBlockEntity(helper.absolutePos(cellPos));
        helper.assertTrue(entity instanceof StateCellBlockEntity, "The State Cell must create its block entity");
        StateCellBlockEntity cell = (StateCellBlockEntity) entity;
        helper.assertTrue(cell.getPeriodTicks() == StateCellBlockEntity.DEFAULT_PERIOD_TICKS,
                "The State Cell must start with its forty-tick default hold interval");
        helper.assertTrue(cell.cyclePeriod() == 80, "The interval control must advance to the next preset");
        helper.assertTrue(cell.getTicksRemaining() == 0, "Changing an idle interval must not start its countdown");
        helper.succeed();
    }
    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 80)
    public static void rsLatchRemembersSetStateAndResetHasPriority(GameTestHelper helper) {
        BlockPos latchPos = new BlockPos(3, 1, 3);
        BlockPos setPos = latchPos.relative(Direction.WEST);
        BlockPos resetPos = latchPos.relative(Direction.EAST);
        BlockPos machinePos = latchPos.relative(Direction.NORTH);
        helper.setBlock(new BlockPos(3, 0, 3), Blocks.STONE);
        helper.setBlock(latchPos, ModContent.RS_LATCH.get().defaultBlockState()
                .setValue(RSLatchBlock.FACING, Direction.NORTH));
        helper.setBlock(machinePos, Blocks.IRON_BLOCK);
        helper.setBlock(setPos, Blocks.REDSTONE_BLOCK);
        helper.runAfterDelay(3, () -> {
            helper.assertTrue(helper.getBlockState(latchPos).getValue(BlockStateProperties.POWERED),
                    "The Set input must latch the output on");
            helper.assertTrue(helper.getLevel().hasNeighborSignal(helper.absolutePos(machinePos))
                            && helper.getLevel().getBestNeighborSignal(helper.absolutePos(machinePos)) == 15,
                    "The RS Latch output must be visible to Mekanism-style redstone control");
            helper.setBlock(setPos, Blocks.AIR);
            helper.runAfterDelay(3, () -> {
                helper.assertTrue(helper.getBlockState(latchPos).getValue(BlockStateProperties.POWERED),
                        "The latch must retain its set state after the Set input is removed");
                helper.setBlock(resetPos, Blocks.REDSTONE_BLOCK);
                helper.runAfterDelay(3, () -> {
                    helper.assertTrue(!helper.getBlockState(latchPos).getValue(BlockStateProperties.POWERED),
                            "The Reset input must clear the remembered output");
                    helper.setBlock(setPos, Blocks.REDSTONE_BLOCK);
                    helper.runAfterDelay(3, () -> {
                        helper.assertTrue(!helper.getBlockState(latchPos).getValue(BlockStateProperties.POWERED),
                                "Reset must have priority when Set and Reset are both powered");
                        helper.succeed();
                    });
                });
            });
        });
    }
    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 80)
    public static void pulseFormerSendsOneMekanismCompatiblePulsePerInputEdge(GameTestHelper helper) {
        BlockPos pulsePos = new BlockPos(3, 1, 3);
        BlockPos inputPos = pulsePos.relative(Direction.NORTH);
        BlockPos machinePos = pulsePos.relative(Direction.SOUTH);
        helper.setBlock(new BlockPos(3, 0, 3), Blocks.STONE);
        helper.setBlock(pulsePos, ModContent.PULSE_FORMER.get().defaultBlockState()
                .setValue(PulseFormerBlock.FACING, Direction.NORTH));
        helper.setBlock(machinePos, Blocks.IRON_BLOCK);
        helper.setBlock(inputPos, Blocks.REDSTONE_BLOCK);
        BlockEntity entity = helper.getLevel().getBlockEntity(helper.absolutePos(pulsePos));
        helper.assertTrue(entity instanceof PulseFormerBlockEntity, "The Pulse Former must create its block entity");
        helper.runAfterDelay(2, () -> {
            helper.assertTrue(helper.getBlockState(pulsePos).getValue(BlockStateProperties.POWERED),
                    "A rising input edge must start a two-tick output pulse");
            helper.assertTrue(helper.getLevel().hasNeighborSignal(helper.absolutePos(machinePos))
                            && helper.getLevel().getBestNeighborSignal(helper.absolutePos(machinePos)) == 15,
                    "The Pulse Former output must be visible to Mekanism-style redstone control");
            helper.runAfterDelay(3, () -> {
                helper.assertTrue(!helper.getBlockState(pulsePos).getValue(BlockStateProperties.POWERED),
                        "The output pulse must end even while the input remains high");
                helper.setBlock(inputPos, Blocks.AIR);
                helper.runAfterDelay(3, () -> {
                    helper.setBlock(inputPos, Blocks.REDSTONE_BLOCK);
                    helper.runAfterDelay(2, () -> {
                        helper.assertTrue(helper.getBlockState(pulsePos).getValue(BlockStateProperties.POWERED),
                                "A new rising edge after an input reset must trigger another pulse");
                        helper.succeed();
                    });
                });
            });
        });
    }
    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 80)
    public static void synchronizerPulsesWhenBothInputsHaveFired(GameTestHelper helper) {
        BlockPos syncPos = new BlockPos(3, 1, 3);
        BlockPos leftPos = syncPos.relative(Direction.WEST);
        BlockPos rightPos = syncPos.relative(Direction.EAST);
        BlockPos outputMachinePos = syncPos.relative(Direction.NORTH);
        helper.setBlock(new BlockPos(3, 0, 3), Blocks.STONE);
        helper.setBlock(syncPos, ModContent.SYNCHRONIZER.get().defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
        helper.setBlock(outputMachinePos, Blocks.IRON_BLOCK);
        helper.setBlock(leftPos, Blocks.REDSTONE_BLOCK);
        BlockEntity entity = helper.getLevel().getBlockEntity(helper.absolutePos(syncPos));
        helper.assertTrue(entity instanceof SynchronizerBlockEntity, "The Synchronizer must create its block entity");
        helper.runAfterDelay(2, () -> {
            var state = helper.getBlockState(syncPos);
            helper.assertTrue(state.getValue(SynchronizerBlock.LEFT_SEEN) && !state.getValue(SynchronizerBlock.RIGHT_SEEN),
                    "The first input must be remembered without producing an output pulse");
            helper.assertTrue(!state.getValue(BlockStateProperties.POWERED),
                    "The Synchronizer must wait for its second input");
            helper.setBlock(leftPos, Blocks.AIR);
            helper.runAfterDelay(2, () -> {
                helper.setBlock(rightPos, Blocks.REDSTONE_BLOCK);
                helper.runAfterDelay(2, () -> {
                    var pulsingState = helper.getBlockState(syncPos);
                    helper.assertTrue(pulsingState.getValue(BlockStateProperties.POWERED),
                            "The second input event must trigger a short output pulse");
                    helper.assertTrue(!pulsingState.getValue(SynchronizerBlock.LEFT_SEEN)
                                    && !pulsingState.getValue(SynchronizerBlock.RIGHT_SEEN),
                            "Both remembered input states must clear when the pulse is triggered");
                    helper.assertTrue(helper.getLevel().hasNeighborSignal(helper.absolutePos(outputMachinePos))
                                    && helper.getLevel().getBestNeighborSignal(helper.absolutePos(outputMachinePos)) == 15,
                            "The output pulse must be visible to Mekanism-style machine redstone control");
                    helper.runAfterDelay(3, () -> {
                        helper.assertTrue(!helper.getBlockState(syncPos).getValue(BlockStateProperties.POWERED),
                                "The Synchronizer output pulse must finish after two ticks");
                        helper.succeed();
                    });
                });
            });
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 80)
    public static void synchronizerBackInputLocksAndClearsRememberedEvents(GameTestHelper helper) {
        BlockPos syncPos = new BlockPos(3, 1, 3);
        BlockPos leftPos = syncPos.relative(Direction.WEST);
        BlockPos rightPos = syncPos.relative(Direction.EAST);
        BlockPos lockPos = syncPos.relative(Direction.SOUTH);
        helper.setBlock(new BlockPos(3, 0, 3), Blocks.STONE);
        helper.setBlock(syncPos, ModContent.SYNCHRONIZER.get().defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
        helper.setBlock(leftPos, Blocks.REDSTONE_BLOCK);
        helper.runAfterDelay(2, () -> {
            helper.assertTrue(helper.getBlockState(syncPos).getValue(SynchronizerBlock.LEFT_SEEN),
                    "The first input should be remembered before locking");
            helper.setBlock(lockPos, Blocks.REDSTONE_BLOCK);
            helper.setBlock(rightPos, Blocks.REDSTONE_BLOCK);
            helper.runAfterDelay(3, () -> {
                var lockedState = helper.getBlockState(syncPos);
                helper.assertTrue(!lockedState.getValue(SynchronizerBlock.LEFT_SEEN)
                                && !lockedState.getValue(SynchronizerBlock.RIGHT_SEEN)
                                && !lockedState.getValue(BlockStateProperties.POWERED),
                        "The rear Lock input must clear both remembered events and suppress output");
                helper.setBlock(lockPos, Blocks.AIR);
                helper.runAfterDelay(2, () -> {
                    helper.assertTrue(!helper.getBlockState(syncPos).getValue(SynchronizerBlock.RIGHT_SEEN),
                            "An input held high during Lock must not be counted on unlock");
                    helper.succeed();
                });
            });
        });
    }
    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 100)
    public static void counterCountsPlusAndMinusEdgesAndDrivesMekanismOutputs(GameTestHelper helper) {
        BlockPos counterPos = new BlockPos(3, 1, 3);
        BlockPos plusPos = counterPos.relative(Direction.WEST);
        BlockPos minusPos = counterPos.relative(Direction.EAST);
        BlockPos positiveMachinePos = counterPos.relative(Direction.NORTH);
        BlockPos negativeMachinePos = counterPos.relative(Direction.SOUTH);
        helper.setBlock(new BlockPos(3, 0, 3), Blocks.STONE);
        helper.setBlock(counterPos, ModContent.COUNTER.get().defaultBlockState().setValue(CounterBlock.FACING, Direction.NORTH));
        helper.setBlock(positiveMachinePos, Blocks.IRON_BLOCK);
        helper.setBlock(negativeMachinePos, Blocks.IRON_BLOCK);
        BlockEntity entity = helper.getLevel().getBlockEntity(helper.absolutePos(counterPos));
        helper.assertTrue(entity instanceof CounterBlockEntity, "The Counter must create its block entity");
        CounterBlockEntity counter = (CounterBlockEntity) entity;
        counter.setMaximum(2);
        helper.setBlock(plusPos, Blocks.REDSTONE_BLOCK);
        helper.runAfterDelay(2, () -> {
            helper.assertTrue(counter.getCount() == 1, "A rising plus input must increase the count by the increment");
            helper.setBlock(plusPos, Blocks.AIR);
            helper.runAfterDelay(2, () -> {
                helper.setBlock(plusPos, Blocks.REDSTONE_BLOCK);
                helper.runAfterDelay(2, () -> {
                    helper.assertTrue(counter.getCount() == 2, "A second plus pulse must reach the positive maximum");
                    helper.assertTrue(helper.getBlockState(counterPos).getValue(CounterBlock.POSITIVE_ACTIVE),
                            "The positive output must turn on at the positive maximum");
                    helper.assertTrue(helper.getLevel().hasNeighborSignal(helper.absolutePos(positiveMachinePos))
                                    && helper.getLevel().getBestNeighborSignal(helper.absolutePos(positiveMachinePos)) == 15,
                            "The positive output must be visible to Mekanism-style redstone control");
                    helper.setBlock(plusPos, Blocks.AIR);
                    helper.runAfterDelay(2, () -> {
                        helper.setBlock(minusPos, Blocks.REDSTONE_BLOCK);
                        helper.runAfterDelay(2, () -> {
                            helper.assertTrue(counter.getCount() == 1, "A rising minus input must decrease the count");
                            helper.assertTrue(!helper.getBlockState(counterPos).getValue(CounterBlock.POSITIVE_ACTIVE),
                                    "The positive output must clear when the count leaves its positive limit");
                            counter.setCount(-2);
                            helper.assertTrue(helper.getBlockState(counterPos).getValue(CounterBlock.NEGATIVE_ACTIVE),
                                    "The negative output must activate at the negative maximum");
                            helper.assertTrue(helper.getLevel().hasNeighborSignal(helper.absolutePos(negativeMachinePos))
                                            && helper.getLevel().getBestNeighborSignal(helper.absolutePos(negativeMachinePos)) == 15,
                                    "The negative output must be visible to Mekanism-style redstone control");
                            helper.succeed();
                        });
                    });
                });
            });
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void counterSettingsCycleAndRemainWithinValidRanges(GameTestHelper helper) {
        BlockPos counterPos = new BlockPos(2, 1, 2);
        helper.setBlock(new BlockPos(2, 0, 2), Blocks.STONE);
        helper.setBlock(counterPos, ModContent.COUNTER.get().defaultBlockState());
        BlockEntity entity = helper.getLevel().getBlockEntity(helper.absolutePos(counterPos));
        helper.assertTrue(entity instanceof CounterBlockEntity, "The Counter must create its block entity");
        CounterBlockEntity counter = (CounterBlockEntity) entity;
        helper.assertTrue(counter.getMaximum() == 10 && counter.getIncrement() == 1 && counter.getDecrement() == 1,
                "The Counter must start with maximum ten and unit step sizes");
        counter.cycleSetting();
        counter.adjustSelectedSetting();
        helper.assertTrue(counter.getIncrement() == 2, "The increment setting must be adjustable");
        counter.cycleSetting();
        counter.adjustSelectedSetting();
        helper.assertTrue(counter.getDecrement() == 2, "The decrement setting must be adjustable independently");
        helper.succeed();
    }
    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 120)
    public static void transposerWaitsForRedstonePulseAndSkipsFullInventories(GameTestHelper helper) {
        BlockPos sourcePos = new BlockPos(1, 1, 2);
        BlockPos transposerPos = new BlockPos(2, 1, 2);
        BlockPos firstTubePos = new BlockPos(3, 1, 2);
        BlockPos secondTubePos = new BlockPos(4, 1, 2);
        BlockPos fullDestinationPos = new BlockPos(3, 1, 1);
        BlockPos openDestinationPos = new BlockPos(4, 1, 3);
        for (int x = 1; x <= 4; x++) helper.setBlock(new BlockPos(x, 0, 2), Blocks.STONE);
        helper.setBlock(sourcePos, Blocks.CHEST);
        helper.setBlock(transposerPos, ModContent.TRANSPOSER.get().defaultBlockState()
                .setValue(TransposerBlock.FACING, Direction.EAST));
        helper.setBlock(firstTubePos, ModContent.PNEUMATIC_TUBE.get().defaultBlockState());
        helper.setBlock(secondTubePos, ModContent.PNEUMATIC_TUBE.get().defaultBlockState());
        helper.setBlock(fullDestinationPos, Blocks.CHEST);
        helper.setBlock(openDestinationPos, Blocks.CHEST);
        BlockEntity sourceEntity = helper.getLevel().getBlockEntity(helper.absolutePos(sourcePos));
        BlockEntity fullEntity = helper.getLevel().getBlockEntity(helper.absolutePos(fullDestinationPos));
        BlockEntity openEntity = helper.getLevel().getBlockEntity(helper.absolutePos(openDestinationPos));
        helper.assertTrue(sourceEntity instanceof Container && fullEntity instanceof Container && openEntity instanceof Container,
                "Source and destination chests must create inventories");
        Container source = (Container) sourceEntity;
        Container fullDestination = (Container) fullEntity;
        Container openDestination = (Container) openEntity;
        source.setItem(0, new ItemStack(Items.DIAMOND, 5));
        source.setChanged();
        for (int slot = 0; slot < fullDestination.getContainerSize(); slot++) {
            fullDestination.setItem(slot, new ItemStack(Items.COBBLESTONE, 64));
        }
        fullDestination.setChanged();

        helper.runAfterDelay(8, () -> {
            helper.assertTrue(source.getItem(0).getCount() == 5,
                    "The Transposer must not transfer items without a redstone pulse");
            helper.assertTrue(openDestination.getItem(0).isEmpty(),
                    "The destination must stay empty until the Transposer is pulsed");
            helper.setBlock(new BlockPos(2, 2, 2), Blocks.REDSTONE_BLOCK);
            helper.runAfterDelay(8, () -> {
                helper.assertTrue(source.getItem(0).isEmpty(),
                        "One rising redstone edge must extract the source stack");
                helper.assertTrue(fullDestination.getItem(0).is(Items.COBBLESTONE),
                        "A full inventory must not be selected as a valid destination");
                helper.assertTrue(openDestination.getItem(0).is(Items.DIAMOND)
                                && openDestination.getItem(0).getCount() == 5,
                        "The Transposer must continue routing to the next reachable inventory with space");
                helper.succeed();
            });
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void alloyFurnaceExposesSidedItemHandlerCapability(GameTestHelper helper) {
        BlockPos furnacePos = new BlockPos(2, 1, 2);
        helper.setBlock(furnacePos, ModContent.ALLOY_FURNACE.get().defaultBlockState());
        IItemHandler topHandler = helper.getLevel().getCapability(
                Capabilities.ItemHandler.BLOCK, helper.absolutePos(furnacePos), Direction.UP);
        helper.assertTrue(topHandler != null && topHandler.getSlots() == AlloyFurnaceBlockEntity.CONTAINER_SIZE,
                "The Alloy Furnace must expose its eleven slots through the standard NeoForge item-handler capability");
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
