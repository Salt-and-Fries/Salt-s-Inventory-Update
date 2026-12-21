package com.salts_inventory_update.api.client.recipebrowser;

import java.util.List;

import net.minecraft.world.item.ItemStack;

public record RecipeBrowserTransferSlot(int inputIndex, int targetSlotId, List<ItemStack> alternatives) {
    public RecipeBrowserTransferSlot {
        alternatives = List.copyOf(alternatives);
    }

    // Count is supply or demand, never part of the item variant's identity.
    record Variant(ItemStack stack) {
        @Override public boolean equals(Object other) {
            return other instanceof Variant variant && ItemStack.isSameItemSameTags(stack, variant.stack);
        }

        @Override public int hashCode() {
            return 31 * stack.getItem().hashCode() + java.util.Objects.hashCode(stack.getTag());
        }
    }
}
