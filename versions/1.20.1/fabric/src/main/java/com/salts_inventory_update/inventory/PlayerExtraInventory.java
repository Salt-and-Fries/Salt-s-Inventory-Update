package com.salts_inventory_update.inventory;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.item.ItemStack;

public final class PlayerExtraInventory extends ExtraInventoryStorage {
    // Entity IDs can be shared by the client and integrated server or reused after respawn.
    boolean topologyEnabled;
    boolean gameplayEnabled;

    public PlayerExtraInventory(Player owner) {
        super(owner);
    }

    @Override protected boolean sameVariant(ItemStack first, ItemStack second) {
        return ItemStack.isSameItemSameTags(first, second);
    }

    @Override protected int stackLimit(ItemStack stack) {
        return Math.min(getMaxStackSize(), stack.getMaxStackSize());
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
            contents.accountSimpleStack(stack);
        }
    }
}
