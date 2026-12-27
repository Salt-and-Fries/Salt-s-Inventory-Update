package com.salts_inventory_update.compat.ae2.nativeview;

import appeng.client.gui.AEBaseScreen;
import com.salts_inventory_update.api.client.desktop.DesktopChromeMetrics;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** These native panels leave space for controls at the right of their second line. */
final class AddonHeader {
    private AddonHeader() { }

    static Component title(appeng.menu.AEBaseMenu menu, Component title) {
        var target = menu.getTarget();
        // Ars Énergistique reuses AE2's fluid menu, but its cells store Source.
        // Keep the actual item's localized tier or a player-provided name.
        if (menu instanceof appeng.menu.me.common.MEStorageMenu
                && target instanceof appeng.api.implementations.menuobjects.ItemMenuHost host
                && host.getItemStack().getItem().getClass().getName().equals("gripe._90.arseng.item.PortableSourceCellItem")) {
            return host.getItemStack().getHoverName();
        }
        // Two Essentia parts reuse the exact base AE2 menu IDs. Identify the
        // owner before relabeling an unnamed menu and keep custom names intact.
        if (target != null && title.getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents text
                && title.getSiblings().isEmpty()) {
            String type = target.getClass().getName();
            if (type.equals("com.traverse.appliedthaumaturge.part.EssentiaTerminalPart")
                    && text.getKey().equals("gui.ae2.DesktopWindow.item_terminal"))
                return Component.translatable("gui.ae2.DesktopWindow.essentia_terminal");
            if (type.equals("com.traverse.appliedthaumaturge.part.EssentiaStorageBusPart")
                    && text.getKey().equals("gui.ae2.DesktopWindow.storagebus"))
                return Component.translatable("gui.ae2.DesktopWindow.essentia_storage_bus");
        }
        return title;
    }

    /** Leave room for the native graph banner or terminal search field. */
    static int controlGap(AEBaseScreen<?> screen) {
        return switch (screen.getClass().getName()) {
            case "com.ultramega.appliedflowanalytics.screen.FlowTerminalScreen",
                 "com.almostreliable.merequester.client.RequesterTerminalScreen",
                 "com.almostreliable.merequester.compat.wtlib.ReqWirelessTerminalScreen" -> 1;
            default -> 3;
        };
    }

    static int controlTop(AEBaseScreen<?> screen, int right, int left, int titleY, int original) {
        switch (screen.getClass().getName()) {
            case "net.pedroksl.advanced_ae.client.gui.AdvPatternProviderScreen",
                 "net.pedroksl.advanced_ae.client.gui.AdvPatternEncoderScreen",
                 "net.pedroksl.advanced_ae.client.gui.QuantumArmorConfigScreen",
                 "net.pedroksl.advanced_ae.client.gui.SmallAdvPatternProviderScreen",
                 "appeng.client.gui.implementations.PatternProviderScreen",
                 "lu.kolja.expandedae.screen.GigaPatternProviderScreen",
                 "gripe._90.megacells.client.screen.PortableCellWorkbenchScreen",
                 "com.github.glodblock.extendedae.client.gui.GuiExInterface",
                 "com.github.glodblock.extendedae.client.gui.GuiExPatternProvider",
                 "com.github.glodblock.extendedae.client.gui.GuiExMolecularAssembler",
                 "com.github.glodblock.extendedae.client.gui.GuiPreciseStorageBus",
                 "com.github.glodblock.extendedae.client.gui.GuiThresholdLevelEmitter",
                 "com.github.glodblock.extendedae.client.gui.GuiActiveFormationPlane",
                 "com.github.glodblock.extendedae.client.gui.GuiExPatternTerminal",
                 "com.github.glodblock.extendedae.client.gui.GuiWirelessExPAT",
                 "com.github.glodblock.extendedae.xmod.wt.GuiUWirelessExPAT",
                 "com.github.glodblock.extendedae.client.gui.GuiWirelessConnector",
                 "com.glodblock.github.extendedae.client.gui.GuiExInterface",
                 "com.glodblock.github.extendedae.xmod.appliede.guis.GuiExEMCInterface",
                 "com.glodblock.github.extendedae.client.gui.GuiExIOBus",
                 "gripe._90.appliede.client.screen.EMCInterfaceScreen",
                 "com.glodblock.github.extendedae.client.gui.GuiVoidCell",
                 "com.glodblock.github.extendedae.client.gui.GuiExPatternProvider",
                 "com.glodblock.github.extendedae.client.gui.GuiExMolecularAssembler",
                 "com.glodblock.github.extendedae.client.gui.GuiPreciseStorageBus",
                 "com.glodblock.github.extendedae.client.gui.GuiThresholdLevelEmitter",
                 "com.glodblock.github.extendedae.client.gui.GuiActiveFormationPlane",
                 "com.glodblock.github.extendedae.client.gui.GuiSmartAnnihilationPlane",
                 "com.glodblock.github.extendedae.client.gui.GuiExPatternTerminal",
                 "com.glodblock.github.extendedae.client.gui.GuiWirelessExPAT",
                 "com.glodblock.github.extendedae.xmod.wt.GuiUWirelessExPAT",
                 "com.glodblock.github.extendedae.xmod.wt.GuiWirelessExPAT",
                 "com.glodblock.github.extendedae.client.gui.subgui.WorkAreaConfig",
                 "com.glodblock.github.extendedae.client.gui.GuiWirelessConnector" -> {
                if (screen.getClass().getName().equals("appeng.client.gui.implementations.PatternProviderScreen")) {
                    var id = net.minecraft.core.registries.BuiltInRegistries.MENU.getKey(screen.getMenu().getType());
                    // AE2 15's MenuTypeBuilder registers both add-ons under ae2.
                    if (id == null || !(id.getNamespace().equals("megacells") || id.getNamespace().equals("expandedae")
                            || id.toString().equals("ae2:mega_pattern_provider") || id.toString().equals("ae2:exp_pattern_provider")))
                        return original;
                }
                // The manager includes a gap after the last control too. Reserve
                // the same six pixels of title clearance that AEWindow applies.
                int available = right - left - DesktopChromeMetrics.SALT.controlsWidth(2) - 6;
                if (Minecraft.getInstance().font.width(screen.desktopManagementTitle()) > available) {
                    return titleY + 10;
                }
            }
        }
        return original;
    }
}
