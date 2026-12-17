package com.kjelbotn.redpower.content;

import com.kjelbotn.redpower.RedPowerMod;
import com.kjelbotn.redpower.content.block.AlloyFurnaceBlock;
import com.kjelbotn.redpower.content.block.MicroblockCoverBlock;
import com.kjelbotn.redpower.content.block.InsulatedRedAlloyWireBlock;
import com.kjelbotn.redpower.content.block.RedAlloyWireBlock;
import com.kjelbotn.redpower.content.block.LogicGateBlock;
import com.kjelbotn.redpower.content.block.TimerBlock;
import com.kjelbotn.redpower.content.block.SequencerBlock;
import com.kjelbotn.redpower.content.block.RedPowerLampBlock;
import com.kjelbotn.redpower.content.block.ToggleLatchBlock;
import com.kjelbotn.redpower.content.block.RSLatchBlock;
import com.kjelbotn.redpower.content.block.PulseFormerBlock;
import com.kjelbotn.redpower.content.block.SynchronizerBlock;
import com.kjelbotn.redpower.content.block.CounterBlock;
import com.kjelbotn.redpower.content.block.PneumaticTubeBlock;
import com.kjelbotn.redpower.content.block.TransposerBlock;
import com.kjelbotn.redpower.content.block.StateCellBlock;
import com.kjelbotn.redpower.content.item.HandsawItem;
import com.kjelbotn.redpower.content.item.ScrewdriverItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * Central registration for RedPower Core content.
 *
 * Keep registration declarative: game objects are created by DeferredRegister
 * while registries are open, never from gameplay code.
 */
public final class ModContent {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(RedPowerMod.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(RedPowerMod.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, RedPowerMod.MOD_ID);

    // Base metals and mineral resources.
    public static final DeferredItem<Item> RAW_COPPER = item("raw_copper");
    public static final DeferredItem<Item> COPPER_INGOT = item("copper_ingot");
    public static final DeferredItem<Item> RAW_TIN = item("raw_tin");
    public static final DeferredItem<Item> TIN_INGOT = item("tin_ingot");
    public static final DeferredItem<Item> RAW_SILVER = item("raw_silver");
    public static final DeferredItem<Item> SILVER_INGOT = item("silver_ingot");
    public static final DeferredItem<Item> RAW_TUNGSTEN = item("raw_tungsten");
    public static final DeferredItem<Item> TUNGSTEN_INGOT = item("tungsten_ingot");
    public static final DeferredItem<Item> NIKOLITE = item("nikolite");

    // Gems and alloy products.
    public static final DeferredItem<Item> RUBY = item("ruby");
    public static final DeferredItem<Item> GREEN_SAPPHIRE = item("green_sapphire");
    public static final DeferredItem<Item> SAPPHIRE = item("sapphire");
    public static final DeferredItem<Item> RED_ALLOY_INGOT = item("red_alloy_ingot");
    public static final DeferredItem<Item> BLUE_ALLOY_INGOT = item("blue_alloy_ingot");
    public static final DeferredItem<Item> BRASS_INGOT = item("brass_ingot");
    public static final DeferredItem<Item> TINPLATE = item("tinplate");
    public static final DeferredItem<Item> HANDSAW = ITEMS.register("handsaw", () -> new HandsawItem(new Item.Properties().durability(128)));
    public static final DeferredItem<Item> SCREWDRIVER = ITEMS.register(
            "screwdriver", () -> new ScrewdriverItem(new Item.Properties().stacksTo(1)));

    // Ores. Deepslate variants are a 1.21.1 world-generation adaptation.
    public static final DeferredBlock<Block> COPPER_ORE = ore("copper_ore", MapColor.STONE, 3.0F);
    public static final DeferredBlock<Block> DEEPSLATE_COPPER_ORE = ore("deepslate_copper_ore", MapColor.DEEPSLATE, 4.5F);
    public static final DeferredBlock<Block> TIN_ORE = ore("tin_ore", MapColor.STONE, 3.0F);
    public static final DeferredBlock<Block> DEEPSLATE_TIN_ORE = ore("deepslate_tin_ore", MapColor.DEEPSLATE, 4.5F);
    public static final DeferredBlock<Block> SILVER_ORE = ore("silver_ore", MapColor.STONE, 3.0F);
    public static final DeferredBlock<Block> DEEPSLATE_SILVER_ORE = ore("deepslate_silver_ore", MapColor.DEEPSLATE, 4.5F);
    public static final DeferredBlock<Block> RUBY_ORE = ore("ruby_ore", MapColor.STONE, 3.0F);
    public static final DeferredBlock<Block> DEEPSLATE_RUBY_ORE = ore("deepslate_ruby_ore", MapColor.DEEPSLATE, 4.5F);
    public static final DeferredBlock<Block> GREEN_SAPPHIRE_ORE = ore("green_sapphire_ore", MapColor.STONE, 3.0F);
    public static final DeferredBlock<Block> DEEPSLATE_GREEN_SAPPHIRE_ORE = ore("deepslate_green_sapphire_ore", MapColor.DEEPSLATE, 4.5F);
    public static final DeferredBlock<Block> SAPPHIRE_ORE = ore("sapphire_ore", MapColor.STONE, 3.0F);
    public static final DeferredBlock<Block> DEEPSLATE_SAPPHIRE_ORE = ore("deepslate_sapphire_ore", MapColor.DEEPSLATE, 4.5F);
    public static final DeferredBlock<Block> NIKOLITE_ORE = ore("nikolite_ore", MapColor.STONE, 3.0F);
    public static final DeferredBlock<Block> DEEPSLATE_NIKOLITE_ORE = ore("deepslate_nikolite_ore", MapColor.DEEPSLATE, 4.5F);
    public static final DeferredBlock<Block> TUNGSTEN_ORE = ore("tungsten_ore", MapColor.STONE, 3.0F);
    public static final DeferredBlock<Block> DEEPSLATE_TUNGSTEN_ORE = ore("deepslate_tungsten_ore", MapColor.DEEPSLATE, 4.5F);

    // Resource storage blocks documented for the original Core module.
    public static final DeferredBlock<Block> COPPER_BLOCK = storage("copper_block", MapColor.METAL);
    public static final DeferredBlock<Block> TIN_BLOCK = storage("tin_block", MapColor.METAL);
    public static final DeferredBlock<Block> SILVER_BLOCK = storage("silver_block", MapColor.METAL);
    public static final DeferredBlock<Block> RUBY_BLOCK = storage("ruby_block", MapColor.COLOR_RED);
    public static final DeferredBlock<Block> GREEN_SAPPHIRE_BLOCK = storage("green_sapphire_block", MapColor.COLOR_GREEN);
    public static final DeferredBlock<Block> SAPPHIRE_BLOCK = storage("sapphire_block", MapColor.COLOR_BLUE);
    public static final DeferredBlock<Block> ALLOY_FURNACE = BLOCKS.registerBlock(
            "alloy_furnace", AlloyFurnaceBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.5F, 6.0F).requiresCorrectToolForDrops());
    public static final DeferredItem<BlockItem> ALLOY_FURNACE_ITEM = ITEMS.registerSimpleBlockItem("alloy_furnace", ALLOY_FURNACE);
    public static final DeferredBlock<Block> MICROBLOCK_COVER = BLOCKS.registerBlock(
            "microblock_cover", MicroblockCoverBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(0.5F, 0.5F).noOcclusion());
    public static final DeferredItem<BlockItem> MICROBLOCK_COVER_ITEM = ITEMS.registerSimpleBlockItem("microblock_cover", MICROBLOCK_COVER);
    public static final DeferredBlock<Block> RED_ALLOY_WIRE = BLOCKS.registerBlock(
            "red_alloy_wire", RedAlloyWireBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.2F).noCollission().noOcclusion());
    public static final DeferredItem<BlockItem> RED_ALLOY_WIRE_ITEM = ITEMS.registerSimpleBlockItem("red_alloy_wire", RED_ALLOY_WIRE);
    public static final DeferredBlock<LogicGateBlock> AND_GATE = registerGate("and_gate", LogicGateBlock.GateType.AND);
    public static final DeferredBlock<LogicGateBlock> OR_GATE = registerGate("or_gate", LogicGateBlock.GateType.OR);
    public static final DeferredBlock<LogicGateBlock> XOR_GATE = registerGate("xor_gate", LogicGateBlock.GateType.XOR);
    public static final DeferredBlock<LogicGateBlock> XNOR_GATE = registerGate("xnor_gate", LogicGateBlock.GateType.XNOR);
    public static final DeferredBlock<LogicGateBlock> NAND_GATE = registerGate("nand_gate", LogicGateBlock.GateType.NAND);
    public static final DeferredBlock<LogicGateBlock> NOR_GATE = registerGate("nor_gate", LogicGateBlock.GateType.NOR);
    public static final DeferredBlock<LogicGateBlock> NOT_GATE = registerGate("not_gate", LogicGateBlock.GateType.NOT);
    public static final DeferredItem<BlockItem> AND_GATE_ITEM = ITEMS.registerSimpleBlockItem("and_gate", AND_GATE);
    public static final DeferredItem<BlockItem> OR_GATE_ITEM = ITEMS.registerSimpleBlockItem("or_gate", OR_GATE);
    public static final DeferredItem<BlockItem> XOR_GATE_ITEM = ITEMS.registerSimpleBlockItem("xor_gate", XOR_GATE);
    public static final DeferredItem<BlockItem> XNOR_GATE_ITEM = ITEMS.registerSimpleBlockItem("xnor_gate", XNOR_GATE);
    public static final DeferredItem<BlockItem> NAND_GATE_ITEM = ITEMS.registerSimpleBlockItem("nand_gate", NAND_GATE);
    public static final DeferredItem<BlockItem> NOR_GATE_ITEM = ITEMS.registerSimpleBlockItem("nor_gate", NOR_GATE);
    public static final DeferredItem<BlockItem> NOT_GATE_ITEM = ITEMS.registerSimpleBlockItem("not_gate", NOT_GATE);
    public static final DeferredBlock<PneumaticTubeBlock> PNEUMATIC_TUBE = BLOCKS.registerBlock(
            "pneumatic_tube", PneumaticTubeBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(0.3F).noOcclusion());
    public static final DeferredItem<BlockItem> PNEUMATIC_TUBE_ITEM = ITEMS.registerSimpleBlockItem("pneumatic_tube", PNEUMATIC_TUBE);
    public static final DeferredBlock<TransposerBlock> TRANSPOSER = BLOCKS.registerBlock(
            "transposer", TransposerBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.5F, 4.0F).noOcclusion());
    public static final DeferredItem<BlockItem> TRANSPOSER_ITEM = ITEMS.registerSimpleBlockItem("transposer", TRANSPOSER);
    public static final DeferredBlock<CounterBlock> COUNTER = BLOCKS.registerBlock(
            "counter", CounterBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.0F).noOcclusion());
    public static final DeferredItem<BlockItem> COUNTER_ITEM = ITEMS.registerSimpleBlockItem("counter", COUNTER);
    public static final DeferredBlock<SynchronizerBlock> SYNCHRONIZER = BLOCKS.registerBlock(
            "synchronizer", SynchronizerBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.0F).noOcclusion());
    public static final DeferredItem<BlockItem> SYNCHRONIZER_ITEM = ITEMS.registerSimpleBlockItem("synchronizer", SYNCHRONIZER);
    public static final DeferredBlock<PulseFormerBlock> PULSE_FORMER = BLOCKS.registerBlock(
            "pulse_former", PulseFormerBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.0F).noOcclusion());
    public static final DeferredItem<BlockItem> PULSE_FORMER_ITEM = ITEMS.registerSimpleBlockItem("pulse_former", PULSE_FORMER);
    public static final DeferredBlock<RSLatchBlock> RS_LATCH = BLOCKS.registerBlock(
            "rs_latch", RSLatchBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(0.5F).noOcclusion());
    public static final DeferredItem<BlockItem> RS_LATCH_ITEM = ITEMS.registerSimpleBlockItem("rs_latch", RS_LATCH);
    public static final DeferredBlock<ToggleLatchBlock> TOGGLE_LATCH = BLOCKS.registerBlock(
            "toggle_latch", ToggleLatchBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(0.5F).noOcclusion());
    public static final DeferredItem<BlockItem> TOGGLE_LATCH_ITEM = ITEMS.registerSimpleBlockItem("toggle_latch", TOGGLE_LATCH);
    public static final DeferredBlock<TimerBlock> TIMER = BLOCKS.registerBlock(
            "timer", TimerBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.0F).noOcclusion());
    public static final DeferredItem<BlockItem> TIMER_ITEM = ITEMS.registerSimpleBlockItem("timer", TIMER);
    public static final DeferredBlock<StateCellBlock> STATE_CELL = BLOCKS.registerBlock(
            "state_cell", StateCellBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.0F).noOcclusion());
    public static final DeferredItem<BlockItem> STATE_CELL_ITEM = ITEMS.registerSimpleBlockItem("state_cell", STATE_CELL);
    public static final DeferredBlock<SequencerBlock> SEQUENCER = BLOCKS.registerBlock(
            "sequencer", SequencerBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.0F).noOcclusion());
    public static final DeferredItem<BlockItem> SEQUENCER_ITEM = ITEMS.registerSimpleBlockItem("sequencer", SEQUENCER);
    public static final Map<DyeColor, DeferredItem<Item>> LUMAR_ITEMS;
    public static final Map<DyeColor, DeferredBlock<RedPowerLampBlock>> LAMPS;
    public static final Map<DyeColor, DeferredBlock<RedPowerLampBlock>> INVERTED_LAMPS;
    static {
        EnumMap<DyeColor, DeferredItem<Item>> lumarItems = new EnumMap<>(DyeColor.class);
        EnumMap<DyeColor, DeferredBlock<RedPowerLampBlock>> lamps = new EnumMap<>(DyeColor.class);
        EnumMap<DyeColor, DeferredBlock<RedPowerLampBlock>> invertedLamps = new EnumMap<>(DyeColor.class);
        for (DyeColor color : DyeColor.values()) {
            String suffix = color.getName();
            lumarItems.put(color, ITEMS.registerSimpleItem("lumar_" + suffix));
            DeferredBlock<RedPowerLampBlock> lamp = BLOCKS.registerBlock(
                    "lamp_" + suffix, p -> new RedPowerLampBlock(p, color, false), lampProperties());
            ITEMS.registerSimpleBlockItem("lamp_" + suffix, lamp);
            lamps.put(color, lamp);
            DeferredBlock<RedPowerLampBlock> invertedLamp = BLOCKS.registerBlock(
                    "inverted_lamp_" + suffix, p -> new RedPowerLampBlock(p, color, true), lampProperties());
            ITEMS.registerSimpleBlockItem("inverted_lamp_" + suffix, invertedLamp);
            invertedLamps.put(color, invertedLamp);
        }
        LUMAR_ITEMS = Collections.unmodifiableMap(lumarItems);
        LAMPS = Collections.unmodifiableMap(lamps);
        INVERTED_LAMPS = Collections.unmodifiableMap(invertedLamps);
    }
    public static final Map<DyeColor, DeferredBlock<InsulatedRedAlloyWireBlock>> INSULATED_RED_ALLOY_WIRE_BLOCKS;
    public static final Map<DyeColor, DeferredItem<BlockItem>> INSULATED_RED_ALLOY_WIRE_ITEMS;

    static {
        EnumMap<DyeColor, DeferredBlock<InsulatedRedAlloyWireBlock>> blocks = new EnumMap<>(DyeColor.class);
        EnumMap<DyeColor, DeferredItem<BlockItem>> items = new EnumMap<>(DyeColor.class);
        for (DyeColor color : DyeColor.values()) {
            String name = "insulated_red_alloy_wire_" + color.getName();
            DeferredBlock<InsulatedRedAlloyWireBlock> block = BLOCKS.registerBlock(
                    name, properties -> new InsulatedRedAlloyWireBlock(properties, color),
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED)
                            .strength(0.2F).noCollission().noOcclusion());
            DeferredItem<BlockItem> item = ITEMS.registerSimpleBlockItem(name, block);
            blocks.put(color, block);
            items.put(color, item);
        }
        INSULATED_RED_ALLOY_WIRE_BLOCKS = Collections.unmodifiableMap(blocks);
        INSULATED_RED_ALLOY_WIRE_ITEMS = Collections.unmodifiableMap(items);
    }

    // Decorative stone families.
    public static final DeferredBlock<Block> MARBLE = solid("marble", MapColor.QUARTZ, 1.5F);
    public static final DeferredBlock<Block> MARBLE_BRICK = solid("marble_brick", MapColor.QUARTZ, 1.5F);
    public static final DeferredBlock<Block> BASALT = solid("basalt", MapColor.STONE, 1.5F);
    public static final DeferredBlock<Block> BASALT_COBBLESTONE = solid("basalt_cobblestone", MapColor.STONE, 2.0F);
    public static final DeferredBlock<Block> BASALT_BRICK = solid("basalt_brick", MapColor.STONE, 1.5F);
    public static final DeferredBlock<Block> CHISELED_BASALT_BRICK = solid("chiseled_basalt_brick", MapColor.STONE, 1.5F);
    public static final DeferredBlock<Block> BASALT_PAVER = solid("basalt_paver", MapColor.STONE, 1.5F);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> REDPOWER_TAB =
            TABS.register("main", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.redpower"))
                    .withTabsBefore(CreativeModeTabs.REDSTONE_BLOCKS)
                    .icon(() -> BLUE_ALLOY_INGOT.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(RAW_COPPER.get());
                        output.accept(COPPER_INGOT.get());
                        output.accept(COPPER_ORE.get());
                        output.accept(DEEPSLATE_COPPER_ORE.get());
                        output.accept(COPPER_BLOCK.get());

                        output.accept(RAW_TIN.get());
                        output.accept(TIN_INGOT.get());
                        output.accept(TIN_ORE.get());
                        output.accept(DEEPSLATE_TIN_ORE.get());
                        output.accept(TIN_BLOCK.get());

                        output.accept(RAW_SILVER.get());
                        output.accept(SILVER_INGOT.get());
                        output.accept(SILVER_ORE.get());
                        output.accept(DEEPSLATE_SILVER_ORE.get());
                        output.accept(SILVER_BLOCK.get());

                        output.accept(RUBY.get());
                        output.accept(RUBY_ORE.get());
                        output.accept(DEEPSLATE_RUBY_ORE.get());
                        output.accept(RUBY_BLOCK.get());
                        output.accept(GREEN_SAPPHIRE.get());
                        output.accept(GREEN_SAPPHIRE_ORE.get());
                        output.accept(DEEPSLATE_GREEN_SAPPHIRE_ORE.get());
                        output.accept(GREEN_SAPPHIRE_BLOCK.get());
                        output.accept(SAPPHIRE.get());
                        output.accept(SAPPHIRE_ORE.get());
                        output.accept(DEEPSLATE_SAPPHIRE_ORE.get());
                        output.accept(SAPPHIRE_BLOCK.get());
                        output.accept(ALLOY_FURNACE_ITEM.get());
                        output.accept(HANDSAW.get());
                        output.accept(SCREWDRIVER.get());
                        output.accept(MICROBLOCK_COVER_ITEM.get());
                        output.accept(RED_ALLOY_WIRE_ITEM.get());
                        output.accept(AND_GATE_ITEM.get());
                        output.accept(OR_GATE_ITEM.get());
                        output.accept(XOR_GATE_ITEM.get());
                        output.accept(XNOR_GATE_ITEM.get());
                        output.accept(NAND_GATE_ITEM.get());
                        output.accept(NOR_GATE_ITEM.get());
                        output.accept(NOT_GATE_ITEM.get());
                        output.accept(TOGGLE_LATCH_ITEM.get());
                        output.accept(RS_LATCH_ITEM.get());
                        output.accept(PULSE_FORMER_ITEM.get());
                        output.accept(SYNCHRONIZER_ITEM.get());
                        output.accept(COUNTER_ITEM.get());
                        output.accept(PNEUMATIC_TUBE_ITEM.get());
                        output.accept(TRANSPOSER_ITEM.get());
                        output.accept(TIMER_ITEM.get());
                        output.accept(SEQUENCER_ITEM.get());
                        output.accept(STATE_CELL_ITEM.get());
                        LUMAR_ITEMS.values().forEach(item -> output.accept(item.get()));
                        LAMPS.values().forEach(item -> output.accept(item.get()));
                        INVERTED_LAMPS.values().forEach(item -> output.accept(item.get()));
                        INSULATED_RED_ALLOY_WIRE_ITEMS.values().forEach(item -> output.accept(item.get()));

                        output.accept(NIKOLITE.get());
                        output.accept(NIKOLITE_ORE.get());
                        output.accept(DEEPSLATE_NIKOLITE_ORE.get());
                        output.accept(RAW_TUNGSTEN.get());
                        output.accept(TUNGSTEN_INGOT.get());
                        output.accept(TUNGSTEN_ORE.get());
                        output.accept(DEEPSLATE_TUNGSTEN_ORE.get());

                        output.accept(RED_ALLOY_INGOT.get());
                        output.accept(BLUE_ALLOY_INGOT.get());
                        output.accept(BRASS_INGOT.get());
                        output.accept(TINPLATE.get());

                        output.accept(MARBLE.get());
                        output.accept(MARBLE_BRICK.get());
                        output.accept(BASALT.get());
                        output.accept(BASALT_COBBLESTONE.get());
                        output.accept(BASALT_BRICK.get());
                        output.accept(CHISELED_BASALT_BRICK.get());
                        output.accept(BASALT_PAVER.get());
                    })
                    .build());

    private ModContent() {
    }

    private static BlockBehaviour.Properties lampProperties() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.3F, 0.3F)
                .lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? 15 : 0);
    }

    private static DeferredBlock<LogicGateBlock> registerGate(String name, LogicGateBlock.GateType type) {
        return BLOCKS.registerBlock(name, properties -> new LogicGateBlock(properties, type),
                BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(0.5F).noOcclusion());
    }

    private static DeferredItem<Item> item(String name) {
        return ITEMS.registerSimpleItem(name);
    }

    private static DeferredBlock<Block> ore(String name, MapColor mapColor, float hardness) {
        DeferredBlock<Block> block = BLOCKS.registerBlock(
                name,
                Block::new,
                BlockBehaviour.Properties.of()
                        .mapColor(mapColor)
                        .strength(hardness, 3.0F)
                        .requiresCorrectToolForDrops());
        ITEMS.registerSimpleBlockItem(name, block);
        return block;
    }

    private static DeferredBlock<Block> storage(String name, MapColor mapColor) {
        DeferredBlock<Block> block = BLOCKS.registerBlock(
                name,
                Block::new,
                BlockBehaviour.Properties.of()
                        .mapColor(mapColor)
                        .strength(5.0F, 6.0F)
                        .requiresCorrectToolForDrops());
        ITEMS.registerSimpleBlockItem(name, block);
        return block;
    }

    private static DeferredBlock<Block> solid(String name, MapColor mapColor, float hardness) {
        DeferredBlock<Block> block = BLOCKS.registerBlock(
                name,
                Block::new,
                BlockBehaviour.Properties.of()
                        .mapColor(mapColor)
                        .strength(hardness, 6.0F)
                        .requiresCorrectToolForDrops());
        ITEMS.registerSimpleBlockItem(name, block);
        return block;
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        TABS.register(modEventBus);
    }
}
