package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.refinedmods.refinedstorage.api.resource.ResourceKey;
import com.refinedmods.refinedstorage.api.storage.tracked.TrackedResource;
import com.refinedmods.refinedstorage.common.api.grid.Grid;
import com.refinedmods.refinedstorage.common.storage.portablegrid.AbstractPortableGridBlockEntity;
import com.refinedmods.refinedstorage.common.storage.portablegrid.PortableGridBlockContainerMenu;
import com.refinedmods.refinedstorage.common.support.containermenu.NetworkNodeMenuProvider;
import com.salts_inventory_update.api.server.desktop.DesktopRetainedBlockMenu;
import com.salts_inventory_update.compat.refined.RefinedUpdates;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.common.grid.AbstractGridContainerMenu", remap = false)
abstract class RefinedGridWatcherMixin implements DesktopRetainedBlockMenu {
    @Shadow(remap = false) private Grid grid;

    @Override public boolean canResumeDesktopMenu(ServerPlayer player, BlockEntity source) {
        // The portable block wraps its grid. Its stillValid checks that block entity,
        // whereas the handheld and wireless variants do not belong to a placed block.
        if ((Object) this instanceof PortableGridBlockContainerMenu)
            return source instanceof AbstractPortableGridBlockEntity;
        return grid == source && source instanceof NetworkNodeMenuProvider node && node.canOpen(player);
    }

    @WrapMethod(method = "onChanged", remap = false)
    private void siu$changed(ResourceKey resource, long delta, TrackedResource tracker, Operation<Void> original) {
        RefinedUpdates.watch((AbstractContainerMenu) (Object) this, () -> original.call(resource, delta, tracker));
    }

    @WrapMethod(method = "onActiveChanged", remap = false)
    private void siu$active(boolean active, Operation<Void> original) {
        RefinedUpdates.watch((AbstractContainerMenu) (Object) this, () -> original.call(active));
    }

    @WrapMethod(method = "invalidate", remap = false)
    private void siu$invalidate(Operation<Void> original) {
        RefinedUpdates.watch((AbstractContainerMenu) (Object) this, original::call);
    }
}
