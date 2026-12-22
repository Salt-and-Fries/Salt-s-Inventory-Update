package com.salts_inventory_update.compat.sophisticated.mixin;

import com.salts_inventory_update.api.desktop.DesktopSynchronization;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.sophisticated.SophisticatedCoreCompat;
import com.salts_inventory_update.compat.sophisticated.StorageColumns;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerSynchronizer;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StorageContainerMenuBase.class)
public abstract class StorageContainerSynchronizerMixin implements StorageColumns {
    @Shadow(remap = false) @Final protected Player player;
    @Shadow(remap = false) private void refreshAllSlots() { throw new AssertionError(); }
    @Shadow(remap = false) private void onUpgradesChanged() { throw new AssertionError(); }
    @Unique private ContainerSynchronizer salts_inventory_update$desktop;

    @ModifyArg(
        method = "setSynchronizer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/inventory/AbstractContainerMenu;setSynchronizer(Lnet/minecraft/world/inventory/ContainerSynchronizer;)V"
        ),
        index = 0
    )
    private ContainerSynchronizer salts_inventory_update$preserveDetachedSynchronizer(ContainerSynchronizer proposed) {
        var actual = DesktopSynchronization.preserveDesktop(proposed);
        salts_inventory_update$desktop = DesktopSynchronization.isDesktopSynchronizer(actual) ? actual : null;
        return actual;
    }

    // The ports expect a local vanilla click to resize the grid. Desktop clicks
    // run on the server, so the resize must precede every reindexed slot update.
    @Inject(method = "updateColumnsTaken", at = @At("RETURN"), remap = false)
    private void salts_inventory_update$sendColumns(int delta, CallbackInfo ci) {
        if (delta == 0 || salts_inventory_update$desktop == null || !(player instanceof ServerPlayer server)) return;
        var menu = (StorageContainerMenuBase<?>) (Object) this;
        if (DesktopSessions.activeNetworkMenu(server).orElse(null) != menu) return;
        int session = DesktopSessions.activeNetworkSessionId(server);
        if (!DesktopSessions.sendSessionPayload(server, session, SophisticatedCoreCompat.STORAGE_COLUMNS,
                new byte[] {(byte) menu.getColumnsTaken()})) {
            throw new IllegalStateException("Detached storage session disappeared during an upgrade change");
        }
        // The publisher resets its remote slot cache during a resize. Empty
        // sockets would compare equal to that cache even after a removal.
        for (int i = 0; i < menu.getNumberOfUpgradeSlots(); i++) {
            int id = menu.getInventorySlotsSize() + i;
            var stack = menu.getSlot(id).getItem();
            if (stack.isEmpty()) salts_inventory_update$desktop.sendSlotChange(menu, id, stack);
        }
    }

    @Override
    public void salts_inventory_update$setColumns(int columns) {
        var menu = (StorageContainerMenuBase<?>) (Object) this;
        menu.getStorageWrapper().setColumnsTaken(columns, false);
        menu.getStorageWrapper().onContentsNbtUpdated();
        refreshAllSlots();
        onUpgradesChanged();
    }
}
