package com.salts_inventory_update.compat.refined.mixin;

import com.refinedmods.refinedstorage.container.CraftingMonitorContainerMenu;
import com.refinedmods.refinedstorage.container.GridContainerMenu;
import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.container.BaseContainerMenu", remap = false)
abstract class ClassicMenuMixin implements DesktopNativeItemSource {
    @Override public ItemStack desktopSourceItem(ServerPlayer owner) {
        int slot = (Object) this instanceof GridContainerMenu grid ? grid.getGrid().getSlotId()
                : (Object) this instanceof CraftingMonitorContainerMenu monitor ? monitor.getCraftingMonitor().getSlotId() : -1;
        return slot >= 0 && slot < owner.getInventory().getContainerSize() ? owner.getInventory().getItem(slot) : ItemStack.EMPTY;
    }
}
