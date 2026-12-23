package com.salts_inventory_update.compat.refined.mixin;

import com.refinedmods.refinedstorage.blockentity.data.BlockEntitySynchronizationManager;
import com.refinedmods.refinedstorage.blockentity.data.BlockEntitySynchronizationWatcher;
import com.refinedmods.refinedstorage.container.BaseContainerMenu;
import com.refinedmods.refinedstorage.container.CraftingMonitorContainerMenu;
import com.refinedmods.refinedstorage.container.FilterContainerMenu;
import com.refinedmods.refinedstorage.container.GridContainerMenu;
import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import com.salts_inventory_update.compat.refined.ClassicTiers;
import com.salts_inventory_update.compat.refined.ClassicWatcher;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.container.BaseContainerMenu", remap = false)
abstract class ClassicMenuMixin implements DesktopNativeItemSource {
    @Redirect(method = "<init>", at = @At(value = "NEW",
            target = "com/refinedmods/refinedstorage/blockentity/data/BlockEntitySynchronizationWatcher", remap = false),
            remap = false)
    private BlockEntitySynchronizationWatcher siu$watcher(ServerPlayer player, BlockEntitySynchronizationManager manager) {
        return new ClassicWatcher(player, manager, (BaseContainerMenu) (Object) this);
    }

    @Override public ItemStack desktopSourceItem(ServerPlayer owner) {
        if ((Object) this instanceof FilterContainerMenu filter) return filter.getFilterItem();
        int slot = (Object) this instanceof GridContainerMenu grid ? grid.getGrid().getSlotId()
                : (Object) this instanceof CraftingMonitorContainerMenu monitor ? monitor.getCraftingMonitor().getSlotId() : -1;
        return slot >= 0 && slot < owner.getInventory().getContainerSize() ? owner.getInventory().getItem(slot)
                : ClassicTiers.upgradeSource((BaseContainerMenu) (Object) this);
    }
}
