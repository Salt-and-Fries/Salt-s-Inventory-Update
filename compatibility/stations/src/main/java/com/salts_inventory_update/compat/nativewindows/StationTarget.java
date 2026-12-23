package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import java.util.List;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Attached to the client menu only for the native window's lifetime. */
public interface StationTarget extends NativeCraftingMenu {
    @Override default String siu$craftTransferHandler() {
        return StationSupport.ROOT + "integration.jei.StationTransferHandler";
    }

    void siu$stationInput(@Nullable DesktopInputContext<?, ?> context);
    @Nullable DesktopInputContext<?, ?> siu$stationInput();

    default boolean siu$stationActive() {
        var context = siu$stationInput();
        return context != null && context.model() == this && context.windowHandle().isOpen()
            && context.visible() && context.inventoryAvailable() && context.sessionId() == ((AbstractContainerMenu) this).containerId
            && StationWindows.lookup(context.sessionId()) == this;
    }

    @Override default boolean siu$hasRecipeTarget() {
        return siu$stationActive() && siu$stationInput().carriedStack().isEmpty();
    }

    @Override default void siu$invokeRecipeTransfer(Runnable action) {
        if (siu$hasRecipeTarget()) action.run();
    }

    default void siu$stationFill(List<ItemStack> templates, int sets) {
        if (!siu$hasRecipeTarget()) return;
        var input = siu$stationInput();
        if (!StationSupport.permitsFill(input.minecraft().player, templates)) return;
        try {
            var request = Class.forName(StationSupport.ROOT + "net.FillRecipePayload")
                .getConstructor(int.class, List.class, int.class).newInstance(input.sessionId(), templates, sets);
            StationPackets.send(input, request);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot create station fill", failure);
        }
    }

    default void siu$stationView(Object request) {
        if (siu$stationActive()) StationPackets.send(siu$stationInput(), request);
    }
}
