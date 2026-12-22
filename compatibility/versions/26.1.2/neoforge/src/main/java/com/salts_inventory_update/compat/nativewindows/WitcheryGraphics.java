package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopWorkspaceWindow;
import dev.sterner.witchery.client.creative_tab.TabBanner;
import dev.sterner.witchery.core.registry.WitcheryBannerRegistry;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class WitcheryGraphics {
    static final Identifier LOCK = Identifier.fromNamespaceAndPath("witchery", "textures/gui/locked_slot.png");
    private WitcheryGraphics() {}

    static List<TabBanner> banners() { return WitcheryBannerRegistry.INSTANCE.sorted(); }

    public static void initialize() throws ReflectiveOperationException {
        var view = new WitcheryInventory(GuiGraphicsExtractor.class);
        DesktopClientApi.registerBuiltinAttachment(Identifier.fromNamespaceAndPath("salts_inventory_compat", "witchery/inventory"),
            DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY, () -> view);
        DesktopClientApi.registerBuiltinAttachment(Identifier.fromNamespaceAndPath("salts_inventory_compat", "witchery/equipment"),
            DesktopWorkspaceWindow.Kind.CHARACTER, () -> view);
    }
}
