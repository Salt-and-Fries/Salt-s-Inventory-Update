package com.salts_inventory_update.compat.ae2.nativeview;

import appeng.client.gui.AEBaseScreen;
import net.minecraft.client.Minecraft;

/** These native panels leave space for controls at the right of their second line. */
final class AddonHeader {
    private AddonHeader() { }

    static int controlTop(AEBaseScreen<?> screen, int right, int left, int titleY, int original) {
        switch (screen.getClass().getName()) {
            case "net.pedroksl.advanced_ae.client.gui.AdvPatternProviderScreen",
                 "net.pedroksl.advanced_ae.client.gui.AdvPatternEncoderScreen",
                 "net.pedroksl.advanced_ae.client.gui.QuantumArmorConfigScreen",
                 "net.pedroksl.advanced_ae.client.gui.SmallAdvPatternProviderScreen",
                 "appeng.client.gui.implementations.PatternProviderScreen",
                 "gripe._90.megacells.client.screen.PortableCellWorkbenchScreen",
                 "com.glodblock.github.extendedae.client.gui.GuiExInterface",
                 "com.glodblock.github.extendedae.client.gui.GuiVoidCell",
                 "com.glodblock.github.extendedae.client.gui.GuiExPatternProvider",
                 "com.glodblock.github.extendedae.client.gui.GuiExMolecularAssembler",
                 "com.glodblock.github.extendedae.client.gui.GuiPreciseStorageBus",
                 "com.glodblock.github.extendedae.client.gui.GuiThresholdLevelEmitter",
                 "com.glodblock.github.extendedae.client.gui.GuiActiveFormationPlane",
                 "com.glodblock.github.extendedae.client.gui.GuiSmartAnnihilationPlane",
                 "com.glodblock.github.extendedae.client.gui.GuiExPatternTerminal",
                 "com.glodblock.github.extendedae.xmod.wt.GuiWirelessExPAT",
                 "com.glodblock.github.extendedae.client.gui.subgui.WorkAreaConfig",
                 "com.glodblock.github.extendedae.client.gui.GuiWirelessConnector" -> {
                if (screen.getClass().getName().equals("appeng.client.gui.implementations.PatternProviderScreen")) {
                    var id = net.minecraft.core.registries.BuiltInRegistries.MENU.getKey(screen.getMenu().getType());
                    if (id == null || !(id.getNamespace().equals("megacells") || id.getNamespace().equals("expandedae")))
                        return original;
                }
                // More and Close take 2 x 11, a gap of 3, right inset 2 and title clearance 6.
                if (Minecraft.getInstance().font.width(screen.desktopManagementTitle()) > right - left - 33) {
                    return titleY + 10;
                }
            }
        }
        return original;
    }
}
