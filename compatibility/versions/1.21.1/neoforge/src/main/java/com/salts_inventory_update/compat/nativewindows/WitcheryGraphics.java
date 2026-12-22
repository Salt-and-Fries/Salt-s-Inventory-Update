package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopWorkspaceWindow;
import dev.sterner.witchery.client.creative_tab.TabBanner;
import dev.sterner.witchery.core.registry.WictheryBannerRegistry;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public final class WitcheryGraphics {
    static final ResourceLocation LOCK = ResourceLocation.fromNamespaceAndPath("witchery", "textures/gui/locked_slot.png");
    private WitcheryGraphics() {}

    static List<TabBanner> banners() { return WictheryBannerRegistry.INSTANCE.sorted(); }

    public static void initialize() throws ReflectiveOperationException {
        var view = new WitcheryInventory(GuiGraphics.class);
        DesktopClientApi.registerBuiltinAttachment(ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "witchery/inventory"),
            DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY, () -> view);
        DesktopClientApi.registerBuiltinAttachment(ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "witchery/equipment"),
            DesktopWorkspaceWindow.Kind.CHARACTER, () -> view);
    }
}
