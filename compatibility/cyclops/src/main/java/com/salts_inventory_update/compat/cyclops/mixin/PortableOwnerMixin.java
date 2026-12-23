package com.salts_inventory_update.compat.cyclops.mixin;

import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.cyclops.cyclopscore.inventory.ItemLocation;
import org.cyclops.integratedterminals.inventory.container.ContainerTerminalStorageCraftingOptionAmountBase;
import org.cyclops.integratedterminals.inventory.container.ContainerTerminalStorageCraftingPlanItem;
import org.cyclops.integratedterminals.inventory.container.ContainerTerminalStorageItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = {
        "org.cyclops.integratedterminals.inventory.container.ContainerTerminalStorageItem",
        "org.cyclops.integratedterminals.inventory.container.ContainerTerminalStorageCraftingOptionAmountItem",
        "org.cyclops.integratedterminals.inventory.container.ContainerTerminalStorageCraftingPlanItem"
}, remap = false)
abstract class PortableOwnerMixin implements DesktopNativeItemSource {
    @Override public ItemStack desktopSourceItem(ServerPlayer owner) {
        Object menu = this;
        if (menu instanceof ContainerTerminalStorageItem terminal) return terminal.getItemStack(owner);
        if (menu instanceof ContainerTerminalStorageCraftingPlanItem plan) return plan.getItemStack(owner);
        var amount = (ContainerTerminalStorageCraftingOptionAmountBase<?>) menu;
        return amount.getCraftingOptionGuiData().getLocationInstance() instanceof ItemLocation item
                ? item.getItemStack(owner) : ItemStack.EMPTY;
    }
}
