package com.salts_inventory_update.compat.refined.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.refinedmods.refinedstorage.api.network.grid.IGrid;
import com.refinedmods.refinedstorage.api.storage.cache.IStorageCacheListener;
import com.refinedmods.refinedstorage.container.GridContainerMenu;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.refined.ClassicObserver;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.container.GridContainerMenu", remap = false)
abstract class ClassicGridMixin {
    @WrapOperation(method = {"broadcastChanges", "m_38946_"}, at = @At(value = "INVOKE",
            target = "Lcom/refinedmods/refinedstorage/api/network/grid/IGrid;createListener(Lnet/minecraft/server/level/ServerPlayer;)Lcom/refinedmods/refinedstorage/api/storage/cache/IStorageCacheListener;",
            remap = false), remap = false)
    private IStorageCacheListener<?> siu$owner(IGrid grid, ServerPlayer player, Operation<IStorageCacheListener<?>> create) {
        var listener = create.call(grid, player);
        var owner = (GridContainerMenu) (Object) this;
        return DesktopSessions.activeNetworkMenu(player).orElse(null) == owner
                ? new ClassicObserver<>(owner, listener) : listener;
    }
}
