package com.salts_inventory_update.inventory;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class PlayerExtraInventory extends ExtraInventoryStorage {
    public PlayerExtraInventory(Player owner) {
        super(owner);
    }

    @Override protected boolean sameVariant(ItemStack first, ItemStack second) {
        return ItemStack.isSameItemSameComponents(first, second);
    }

    @Override protected int stackLimit(ItemStack stack) {
        return getMaxStackSize(stack);
    }

    @Override protected void drop(ItemStack stack) {
        owner.drop(stack, true);
    }

    public void tick() {
        for (int i = 0; i < this.items.size(); i++) {
            ItemStack stack = this.items.get(i);
            if (!stack.isEmpty()) {
                stack.inventoryTick(this.owner.level(), this.owner, (EquipmentSlot) null);
            }
        }
    }

    public void fillStackedContents(StackedItemContents contents) {
        for (ItemStack stack : this.items) {
            contents.accountSimpleStack(stack);
        }
    }

    public int findSlotMatchingCraftingIngredient(Holder<Item> item, ItemStack existingItem) {
        for (int i = 0; i < this.items.size(); i++) {
            ItemStack stack = this.items.get(i);
            if (!stack.isEmpty()
                && stack.is(item)
                && net.minecraft.world.entity.player.Inventory.isUsableForCrafting(stack)
                && (existingItem.isEmpty() || ItemStack.isSameItemSameComponents(existingItem, stack))) {
                return i;
            }
        }
        return -1;
    }
}
