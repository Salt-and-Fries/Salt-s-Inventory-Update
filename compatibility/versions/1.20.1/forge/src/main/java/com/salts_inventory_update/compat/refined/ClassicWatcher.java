package com.salts_inventory_update.compat.refined;

import com.refinedmods.refinedstorage.blockentity.data.BlockEntitySynchronizationManager;
import com.refinedmods.refinedstorage.blockentity.data.BlockEntitySynchronizationParameter;
import com.refinedmods.refinedstorage.blockentity.data.BlockEntitySynchronizationWatcher;
import com.refinedmods.refinedstorage.container.BaseContainerMenu;
import net.minecraft.server.level.ServerPlayer;

/** RS can notify every watcher directly from a block tick, outside broadcastChanges. */
public final class ClassicWatcher extends BlockEntitySynchronizationWatcher {
    private final BaseContainerMenu menu;

    public ClassicWatcher(ServerPlayer player, BlockEntitySynchronizationManager manager, BaseContainerMenu menu) {
        super(player, manager);
        this.menu = menu;
    }

    @Override public void sendParameter(boolean initial, BlockEntitySynchronizationParameter parameter) {
        ClassicWindows.observing(menu, () -> super.sendParameter(initial, parameter));
    }
}
