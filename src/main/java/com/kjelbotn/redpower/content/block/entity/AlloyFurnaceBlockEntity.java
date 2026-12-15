package com.kjelbotn.redpower.content.block.entity;

import com.kjelbotn.redpower.content.ModBlockEntities;
import com.kjelbotn.redpower.content.ModContent;
import com.kjelbotn.redpower.content.menu.AlloyFurnaceMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class AlloyFurnaceBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {
    public static final int FUEL_SLOT = 0;
    public static final int INPUT_START = 1;
    public static final int INPUT_COUNT = 9;
    public static final int OUTPUT_SLOT = 10;
    public static final int CONTAINER_SIZE = 11;
    private static final int COOK_TIME = 200;
    private static final int[] TOP_SLOTS = {1, 2, 3, 4, 5, 6, 7, 8, 9};
    private static final int[] SIDE_SLOTS = {FUEL_SLOT};
    private static final int[] BOTTOM_SLOTS = {OUTPUT_SLOT};

    private NonNullList<ItemStack> items = NonNullList.withSize(CONTAINER_SIZE, ItemStack.EMPTY);
    private int litTime;
    private int litDuration;
    private int cookingProgress;

    private final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> litTime;
                case 1 -> litDuration;
                case 2 -> cookingProgress;
                case 3 -> COOK_TIME;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> litTime = value;
                case 1 -> litDuration = value;
                case 2 -> cookingProgress = value;
                default -> {
                }
            }
        }

        @Override
        public int getCount() {
            return 4;
        }
    };

    public AlloyFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ALLOY_FURNACE.get(), pos, state);
    }

    public ContainerData getDataAccess() {
        return dataAccess;
    }

    @Override
    public int getContainerSize() {
        return CONTAINER_SIZE;
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.redpower.alloy_furnace");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new AlloyFurnaceMenu(containerId, inventory, this);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot == FUEL_SLOT) {
            return !stack.isEmpty() && stack.getBurnTime(RecipeType.SMELTING) > 0;
        }
        return slot >= INPUT_START && slot < OUTPUT_SLOT;
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        if (side == Direction.UP) {
            return TOP_SLOTS.clone();
        }
        if (side == Direction.DOWN) {
            return BOTTOM_SLOTS.clone();
        }
        return SIDE_SLOTS.clone();
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
        if (side == Direction.UP) {
            return slot >= INPUT_START && slot < OUTPUT_SLOT;
        }
        return side.getAxis().isHorizontal() && slot == FUEL_SLOT && canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return side == Direction.DOWN && slot == OUTPUT_SLOT;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ContainerHelper.loadAllItems(tag, items, registries);
        litTime = tag.getInt("BurnTime");
        litDuration = tag.getInt("BurnDuration");
        cookingProgress = tag.getInt("CookingProgress");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, registries);
        tag.putInt("BurnTime", litTime);
        tag.putInt("BurnDuration", litDuration);
        tag.putInt("CookingProgress", cookingProgress);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (!(blockEntity instanceof AlloyFurnaceBlockEntity furnace) || level.isClientSide) {
            return;
        }

        boolean wasLit = furnace.litTime > 0;
        if (furnace.litTime > 0) {
            furnace.litTime--;
        }

        Optional<RecipeHolder<CraftingRecipe>> matchingRecipe = Optional.empty();
        if (level instanceof ServerLevel serverLevel) {
            matchingRecipe = furnace.findAlloyRecipe(serverLevel);
        }

        boolean canProcess = matchingRecipe.isPresent()
                && furnace.canAcceptResult(matchingRecipe.get(), level);
        boolean changed = false;

        if (canProcess && furnace.litTime <= 0) {
            ItemStack fuel = furnace.items.get(FUEL_SLOT);
            int burnTime = fuel.getBurnTime(RecipeType.SMELTING);
            if (burnTime > 0) {
                furnace.litTime = burnTime;
                furnace.litDuration = burnTime;
                ItemStack remainder = fuel.getCraftingRemainingItem();
                fuel.shrink(1);
                if (fuel.isEmpty() && !remainder.isEmpty()) {
                    furnace.items.set(FUEL_SLOT, remainder);
                }
                changed = true;
            }
        }

        if (canProcess && furnace.litTime > 0) {
            furnace.cookingProgress++;
            changed = true;
            if (furnace.cookingProgress >= COOK_TIME) {
                furnace.craftRecipe(matchingRecipe.orElseThrow(), (ServerLevel) level);
                furnace.cookingProgress = 0;
                changed = true;
            }
        } else if (!canProcess) {
            if (furnace.cookingProgress != 0) {
                furnace.cookingProgress = 0;
                changed = true;
            }
        }

        boolean isLit = furnace.litTime > 0;
        if (wasLit != isLit && state.hasProperty(BlockStateProperties.LIT)) {
            level.setBlock(pos, state.setValue(BlockStateProperties.LIT, isLit), 3);
        }

        if (changed || wasLit != isLit) {
            furnace.setChanged();
            level.sendBlockUpdated(pos, state, level.getBlockState(pos), 3);
        }
    }

    private Optional<RecipeHolder<CraftingRecipe>> findAlloyRecipe(ServerLevel level) {
        List<ItemStack> grid = new ArrayList<>(INPUT_COUNT);
        for (int index = INPUT_START; index < OUTPUT_SLOT; index++) {
            grid.add(items.get(index));
        }
        CraftingInput input = CraftingInput.of(3, 3, grid);
        return level.getServer().getRecipeManager()
                .getAllMatches(RecipeType.CRAFTING, input, level)
                .stream()
                .filter(holder -> holder.id().getNamespace().equals("redpower"))
                .filter(holder -> holder.id().getPath().startsWith("alloy/"))
                .findFirst();
    }

    private boolean canAcceptResult(RecipeHolder<CraftingRecipe> recipe, Level level) {
        CraftingInput input = createInput();
        ItemStack result = recipe.value().assemble(input, level.registryAccess());
        if (result.isEmpty()) {
            return false;
        }
        ItemStack existing = items.get(OUTPUT_SLOT);
        if (existing.isEmpty()) {
            return result.getCount() <= result.getMaxStackSize();
        }
        return ItemStack.isSameItemSameComponents(existing, result)
                && existing.getCount() + result.getCount() <= existing.getMaxStackSize();
    }

    private CraftingInput createInput() {
        List<ItemStack> grid = new ArrayList<>(INPUT_COUNT);
        for (int index = INPUT_START; index < OUTPUT_SLOT; index++) {
            grid.add(items.get(index));
        }
        return CraftingInput.of(3, 3, grid);
    }

    private void craftRecipe(RecipeHolder<CraftingRecipe> recipe, ServerLevel level) {
        CraftingInput input = createInput();
        if (!recipe.value().matches(input, level)) {
            return;
        }
        ItemStack result = recipe.value().assemble(input, level.registryAccess());
        if (result.isEmpty()) {
            return;
        }
        ItemStack existing = items.get(OUTPUT_SLOT);
        if (!existing.isEmpty() && (!ItemStack.isSameItemSameComponents(existing, result)
                || existing.getCount() + result.getCount() > existing.getMaxStackSize())) {
            return;
        }

        for (int index = INPUT_START; index < OUTPUT_SLOT; index++) {
            ItemStack ingredient = items.get(index);
            if (!ingredient.isEmpty()) {
                ingredient.shrink(1);
            }
        }

        if (existing.isEmpty()) {
            items.set(OUTPUT_SLOT, result.copy());
        } else {
            existing.grow(result.getCount());
        }
    }
}
