package com.salts_inventory_update.compat.titanium;

import com.hrznstudio.titanium.container.BasicAddonContainer;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;

/** Titanium's locator carries the exact attached face. Keep its opening codec
 * and nearby-player synchronisation rather than guessing from the block type. */
public final class TransferLabelMenus {
    static final String MOD = "transfer_labels";
    static final String MENU = MOD + ":label_addon_container";

    private TransferLabelMenus() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> install());
    }

    static void install() {
        CompatibilityRegistrations.register(MOD, () -> NativeMenuSupport.bindNative(NativeMenuSupport.type(MENU), true));
    }

    public static boolean owns(BasicAddonContainer menu) {
        var owner = menu.getProvider();
        return owner != null && owner.getClass().getName().equals("com.buuz135.transfer_labels.storage.LabelInstance");
    }
}
