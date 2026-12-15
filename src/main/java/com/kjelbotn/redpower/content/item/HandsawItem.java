package com.kjelbotn.redpower.content.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * A durable cutting tool. Each crafting operation returns a damaged saw,
 * rather than consuming the tool as an ordinary crafting ingredient.
 */
public final class HandsawItem extends Item {
    public HandsawItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return !stack.isEmpty() && stack.getDamageValue() < stack.getMaxDamage();
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        if (stack.isEmpty() || stack.getDamageValue() + 1 >= stack.getMaxDamage()) {
            return ItemStack.EMPTY;
        }
        ItemStack remainder = stack.copy();
        remainder.setDamageValue(remainder.getDamageValue() + 1);
        return remainder;
    }
}
