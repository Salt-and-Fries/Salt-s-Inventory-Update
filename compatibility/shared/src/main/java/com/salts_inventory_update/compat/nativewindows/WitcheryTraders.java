package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** All three use entity-specific opening data, including the Imp's live prices. */
enum WitcheryTraders implements DesktopServerWindowHandler<AbstractContainerMenu, Void> {
    HOBGOBLIN("hobgoblin_menu"), IMP("imp_trade"), DEMON("demon_contract");

    final String id;
    WitcheryTraders(String path) { id = WitcheryMachines.MOD + ":" + path; }

    void bind() {
        var type = NativeMenuSupport.type(id);
        if (type == null || DesktopServerApi.findWindowHandler(type) != null) return;
        NativeMenuSupport.bindNative(type, true);
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        DesktopServerApi.registerWindow(type, this);
    }

    @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
        // The publisher supplies Trade alone. External tabs may install their own
        // openers against the player's real menu, outside the trade protocol.
        return this != IMP || ((List<?>) ForeignMenuAccess.invoke(menu, "getTabs")).size() == 1;
    }

    @Override public boolean usesNativeOpening() { return true; }
    @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }
}
