package com.salts_inventory_update.server;

import com.salts_inventory_update.internal.desktop.AutomaticContainerSources;
import com.salts_inventory_update.internal.desktop.AutomaticContainerSupport;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Complete independent teardown steps, then propagate the first failure with the rest attached. */
final class SessionCleanup implements AutoCloseable {
    private Throwable first;

    boolean attempt(Runnable action) {
        try {
            action.run();
            return true;
        } catch (RuntimeException | Error failure) {
            if (first == null) first = failure;
            else if (failure != first) first.addSuppressed(failure);
            return false;
        }
    }

    static void discardUnopened(ServerPlayer player, AbstractContainerMenu menu, boolean nativeLoaderEvents) {
        try (SessionCleanup cleanup = new SessionCleanup()) {
            cleanup.attempt(() -> AutomaticContainerSources.release(menu));
            boolean cleared = cleanup.attempt(() -> menu.setCarried(ItemStack.EMPTY));
            if (nativeLoaderEvents) cleanup.attempt(() -> AutomaticContainerSupport.notifyNativeClosed(player, menu));
            if (cleared) cleanup.removeMenu(menu, player);
        }
    }

    void removeMenu(AbstractContainerMenu menu, ServerPlayer player) {
        attempt(() -> {
            if (!menu.getCarried().isEmpty()) {
                throw new IllegalStateException("Desktop menu retained a mirrored cursor during removal");
            }
            menu.removed(player);
        });
    }

    @Override
    public void close() {
        if (first instanceof RuntimeException failure) throw failure;
        if (first instanceof Error failure) throw failure;
    }
}
