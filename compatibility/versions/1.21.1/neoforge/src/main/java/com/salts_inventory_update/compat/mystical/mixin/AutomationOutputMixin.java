package com.salts_inventory_update.compat.mystical.mixin;

import com.blakebr0.cucumber.inventory.BaseItemStackHandler;
import com.salts_inventory_update.compat.nativewindows.AutomationMenus;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.apache.commons.lang3.ArrayUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

/** SlotItemHandler asks isItemValid, but Cucumber 8 checks its output list only
 *  in insertItem. Keep the restriction on the hosted slot, never on the tile. */
@Pseudo
@Mixin(targets = "com.blakebr0.cucumber.inventory.slot.BaseItemStackHandlerSlot", remap = false)
abstract class AutomationOutputMixin extends SlotItemHandler implements AutomationMenus.OutputSlot {
    @Unique private boolean siu$outputOnly;

    private AutomationOutputMixin(IItemHandler inventory, int slot, int x, int y) {
        super(inventory, slot, x, y);
    }

    @Override public void siu$automationHosted(boolean hosted) {
        siu$outputOnly = hosted && getItemHandler() instanceof BaseItemStackHandler handler
                && ArrayUtils.contains(handler.getOutputSlots(), getContainerSlot());
    }

    @Override public boolean mayPlace(ItemStack stack) {
        return !siu$outputOnly && super.mayPlace(stack);
    }
}
