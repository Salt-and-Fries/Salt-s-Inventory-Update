package com.salts_inventory_update.compat.ae2.nativeview;

import appeng.client.gui.AEBaseScreen;
import net.minecraft.client.Minecraft;

/** These native panels leave a second line clear before their first label or row of slots. */
final class AddonHeader {
    private AddonHeader() { }

    static int controlTop(AEBaseScreen<?> screen, int right, int left, int titleY, int original) {
        switch (screen.getClass().getName()) {
            case "net.pedroksl.advanced_ae.client.gui.AdvPatternProviderScreen",
                 "net.pedroksl.advanced_ae.client.gui.SmallAdvPatternProviderScreen",
                 "com.glodblock.github.extendedae.client.gui.GuiExInterface",
                 "com.glodblock.github.extendedae.client.gui.GuiExPatternProvider",
                 "com.glodblock.github.extendedae.client.gui.GuiExMolecularAssembler",
                 "com.glodblock.github.extendedae.client.gui.GuiWirelessConnector" -> {
                // More and Close take 2 x 11, a gap of 3, right inset 2 and title clearance 6.
                if (Minecraft.getInstance().font.width(screen.desktopManagementTitle()) > right - left - 33) {
                    return titleY + 10;
                }
            }
        }
        return original;
    }
}
