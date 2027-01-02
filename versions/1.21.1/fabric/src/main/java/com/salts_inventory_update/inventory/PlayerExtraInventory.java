package com.salts_inventory_update.inventory;

import com.salts_inventory_update.internal.desktop.DesktopFavorites;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedContents;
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
        int logicalSlotBase = this.owner.getInventory().getContainerSize();
        for (int i = 0; i < this.items.size(); i++) {
            ItemStack stack = this.items.get(i);
            if (!stack.isEmpty()) {
                stack.inventoryTick(this.owner.level(), this.owner, logicalSlotBase + i, false);
            }
        }
    }

    public void fillStackedContents(StackedContents contents) {
        for (ItemStack stack : this.items) {
            if (!DesktopFavorites.isFavorite(stack)) contents.accountSimpleStack(stack);
        }
    }

    public int findSlotMatchingUnusedItem(ItemStack template) {
        for (int i = 0; i < this.items.size(); i++) {
            ItemStack stack = this.items.get(i);
            if (!stack.isEmpty()
                && ItemStack.isSameItemSameComponents(template, stack)
                && !stack.isDamaged()
                && !stack.isEnchanted()
                && !stack.has(net.minecraft.core.component.DataComponents.CUSTOM_NAME)) {
                return i;
            }
        }
        return -1;
    }
}
