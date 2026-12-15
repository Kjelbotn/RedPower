package com.kjelbotn.redpower.content.menu;

import com.kjelbotn.redpower.content.ModMenus;
import com.kjelbotn.redpower.content.block.entity.AlloyFurnaceBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

public final class AlloyFurnaceMenu extends AbstractContainerMenu {
    private final Container container;
    private final ContainerData data;

    public AlloyFurnaceMenu(int containerId, Inventory inventory, AlloyFurnaceBlockEntity blockEntity) {
        super(ModMenus.ALLOY_FURNACE.get(), containerId);
        this.container = blockEntity;
        this.data = blockEntity.getDataAccess();
        checkContainerSize(container, AlloyFurnaceBlockEntity.CONTAINER_SIZE);
        checkContainerDataCount(data, 4);

        container.startOpen(inventory.player);
        addDataSlots(data);

        // Fuel — left side.
        addSlot(new Slot(container, AlloyFurnaceBlockEntity.FUEL_SLOT, 8, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getBurnTime(RecipeType.SMELTING) > 0;
            }
        });

        // Nine unordered alloy ingredients — the centre 3x3 grid.
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                int inventorySlot = AlloyFurnaceBlockEntity.INPUT_START + row * 3 + column;
                addSlot(new Slot(container, inventorySlot, 50 + column * 18, 17 + row * 18));
            }
        }

        // Output — right side.
        addSlot(new Slot(container, AlloyFurnaceBlockEntity.OUTPUT_SLOT, 134, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        // Player inventory and hotbar.
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
            }
        }

        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 8 + column * 18, 142));
        }
    }

    public AlloyFurnaceMenu(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory, findBlockEntity(inventory, buffer));
    }

    private static AlloyFurnaceBlockEntity findBlockEntity(Inventory inventory, FriendlyByteBuf buffer) {
        BlockPos pos = buffer.readBlockPos();
        if (inventory.player.level().getBlockEntity(pos) instanceof AlloyFurnaceBlockEntity furnace) {
            return furnace;
        }
        throw new IllegalStateException("Could not find Alloy Furnace block entity at " + pos);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) {
            return ItemStack.EMPTY;
        }
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack source = slot.getItem();
        ItemStack original = source.copy();

        if (index == AlloyFurnaceBlockEntity.OUTPUT_SLOT) {
            if (!moveItemStackTo(source, 11, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (index < AlloyFurnaceBlockEntity.CONTAINER_SIZE) {
            if (!moveItemStackTo(source, 11, slots.size(), false)) {
                return ItemStack.EMPTY;
            }
        } else if (source.getBurnTime(RecipeType.SMELTING) > 0) {
            if (!moveItemStackTo(source, AlloyFurnaceBlockEntity.FUEL_SLOT,
                    AlloyFurnaceBlockEntity.FUEL_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(source, AlloyFurnaceBlockEntity.INPUT_START,
                AlloyFurnaceBlockEntity.OUTPUT_SLOT, false)) {
            return ItemStack.EMPTY;
        }

        if (source.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (source.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, source);
        return original;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        container.stopOpen(player);
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

    public int getBurnProgress(int pixels) {
        int duration = data.get(1);
        if (duration <= 0) {
            return 0;
        }
        return Math.min(pixels, data.get(0) * pixels / duration);
    }

    public int getCookProgress(int pixels) {
        int total = data.get(3);
        if (total <= 0) {
            return 0;
        }
        return Math.min(pixels, data.get(2) * pixels / total);
    }

    public boolean isLit() {
        return data.get(0) > 0;
    }
}
