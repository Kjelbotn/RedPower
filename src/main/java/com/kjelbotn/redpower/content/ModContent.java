package com.kjelbotn.redpower.content;

import com.kjelbotn.redpower.RedPowerMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Central registration for the first RedPower Core content.
 *
 * Keep registration declarative: game objects are created only by DeferredRegister
 * while registries are open, never from gameplay code.
 */
public final class ModContent {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(RedPowerMod.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(RedPowerMod.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, RedPowerMod.MOD_ID);

    // Raw materials and processed resources.
    public static final DeferredItem<Item> RAW_TIN = item("raw_tin");
    public static final DeferredItem<Item> TIN_INGOT = item("tin_ingot");
    public static final DeferredItem<Item> RAW_SILVER = item("raw_silver");
    public static final DeferredItem<Item> SILVER_INGOT = item("silver_ingot");
    public static final DeferredItem<Item> RAW_LEAD = item("raw_lead");
    public static final DeferredItem<Item> LEAD_INGOT = item("lead_ingot");
    public static final DeferredItem<Item> NIKOLITE_DUST = item("nikolite_dust");
    public static final DeferredItem<Item> RED_ALLOY_INGOT = item("red_alloy_ingot");
    public static final DeferredItem<Item> BLUE_ALLOY_INGOT = item("blue_alloy_ingot");
    public static final DeferredItem<Item> RUBY = item("ruby");
    public static final DeferredItem<Item> SAPPHIRE = item("sapphire");
    public static final DeferredItem<Item> PERIDOT = item("peridot");

    // Ore blocks. World generation is added in the world-content milestone.
    public static final DeferredBlock<Block> TIN_ORE = ore("tin_ore", MapColor.STONE, 3.0F);
    public static final DeferredBlock<Block> DEEPSLATE_TIN_ORE = ore("deepslate_tin_ore", MapColor.DEEPSLATE, 4.5F);
    public static final DeferredBlock<Block> SILVER_ORE = ore("silver_ore", MapColor.STONE, 3.0F);
    public static final DeferredBlock<Block> DEEPSLATE_SILVER_ORE = ore("deepslate_silver_ore", MapColor.DEEPSLATE, 4.5F);
    public static final DeferredBlock<Block> LEAD_ORE = ore("lead_ore", MapColor.STONE, 3.0F);
    public static final DeferredBlock<Block> DEEPSLATE_LEAD_ORE = ore("deepslate_lead_ore", MapColor.DEEPSLATE, 4.5F);
    public static final DeferredBlock<Block> NIKOLITE_ORE = ore("nikolite_ore", MapColor.STONE, 3.0F);
    public static final DeferredBlock<Block> DEEPSLATE_NIKOLITE_ORE = ore("deepslate_nikolite_ore", MapColor.DEEPSLATE, 4.5F);

    // Resource storage blocks.
    public static final DeferredBlock<Block> TIN_BLOCK = storage("tin_block", MapColor.METAL);
    public static final DeferredBlock<Block> SILVER_BLOCK = storage("silver_block", MapColor.METAL);
    public static final DeferredBlock<Block> LEAD_BLOCK = storage("lead_block", MapColor.METAL);
    public static final DeferredBlock<Block> RED_ALLOY_BLOCK = storage("red_alloy_block", MapColor.COLOR_RED);
    public static final DeferredBlock<Block> BLUE_ALLOY_BLOCK = storage("blue_alloy_block", MapColor.COLOR_BLUE);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> REDPOWER_TAB =
            TABS.register("main", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.redpower"))
                    .withTabsBefore(CreativeModeTabs.REDSTONE_BLOCKS)
                    .icon(() -> BLUE_ALLOY_INGOT.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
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

                        output.accept(RAW_LEAD.get());
                        output.accept(LEAD_INGOT.get());
                        output.accept(LEAD_ORE.get());
                        output.accept(DEEPSLATE_LEAD_ORE.get());
                        output.accept(LEAD_BLOCK.get());

                        output.accept(NIKOLITE_DUST.get());
                        output.accept(NIKOLITE_ORE.get());
                        output.accept(DEEPSLATE_NIKOLITE_ORE.get());

                        output.accept(RED_ALLOY_INGOT.get());
                        output.accept(RED_ALLOY_BLOCK.get());
                        output.accept(BLUE_ALLOY_INGOT.get());
                        output.accept(BLUE_ALLOY_BLOCK.get());
                        output.accept(RUBY.get());
                        output.accept(SAPPHIRE.get());
                        output.accept(PERIDOT.get());
                    })
                    .build());

    private ModContent() {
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

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        TABS.register(modEventBus);
    }
}
