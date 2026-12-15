package com.kjelbotn.redpower.content.menu;

import com.kjelbotn.redpower.content.ModContent;
import com.kjelbotn.redpower.content.ModMenus;
import com.kjelbotn.redpower.content.block.entity.AlloyFurnaceBlockEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Container;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainer;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

public final class AlloyFurnaceMenu extends AbstractContainerMenu {
    private final Container container;
    private final ContainerData data;

    public AlloyFurnaceMenu(int containerId, Inventory inventory, AlloyFurnaceBlockEntity blockEntity) {
        this(containerId, inventory, blockEntity, blockEntity.getDataAccess());
    }

    public AlloyFurnaceMenu(int containerId, Inventory inventory, FriendlyByteBuf buffer) {
        this(containerId, inventory,
                findContainer(inventory, buffer),
                new SimpleContainerData(4));
    }

    private AlloyFurnaceMenu(int containerId, Inventory inventory, Container container, ContainerData data) {
        super(ModMenus.ALLOY_FURNACE.get(), containerId);
        checkContainerSize(container, AlloyFurnaceBlockEntity.CONTAINER_SIZE);
        checkContainerDataCount(data, 4);
        this.container = container;
        this.data = data;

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

        // Player inventory.
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
            }
        }

        // Hotbar.
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 8 + column * 18, 142));
        }
    }

    private static Container findContainer(Inventory inventory, FriendlyByteBuf buffer) {
        var pos = buffer.readBlockPos();
        if (inventory.player.level().getBlockEntity(pos) instanceof AlloyFurnaceBlockEntity entity) {
            return entity;
        }
        return new SimpleContainer(AlloyFurnaceBlockEntity.CONTAINER_SIZE);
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

        if (index == 10) {
            if (!moveItemStackTo(source, 11, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (index < AlloyFurnaceBlockEntity.CONTAINER_SIZE) {
            if (!moveItemStackTo(source, 11, slots.size(), false)) {
                return ItemStack.EMPTY;
            }
        } else if (source.getBurnTime(RecipeType.SMELTING) > 0) {
            if (!moveItemStackTo(source, 0, 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(source, 1, 10, false)) {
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
