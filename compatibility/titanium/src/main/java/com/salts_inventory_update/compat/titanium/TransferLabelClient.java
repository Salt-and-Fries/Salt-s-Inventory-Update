package com.salts_inventory_update.compat.titanium;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;

public final class TransferLabelClient {
    private TransferLabelClient() {}

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> TransferLabelMenus.install());
        NativeWindowPolish.install(TransferLabelMenus.MOD, TransferLabelMenus.MENU, view -> TransferLabelLayout.EDITOR);
    }
}
