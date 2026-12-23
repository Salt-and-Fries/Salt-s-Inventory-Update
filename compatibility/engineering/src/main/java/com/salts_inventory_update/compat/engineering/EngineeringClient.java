package com.salts_inventory_update.compat.engineering;

import blusunrize.immersiveengineering.common.gui.IEContainerMenu;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowSetupContext;
import com.salts_inventory_update.compat.SessionFragments;
import com.salts_inventory_update.compat.nativewindows.CompactNativeTemplate;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class EngineeringClient extends CompactNativeTemplate<SessionFragments> {
    private EngineeringClient(String name) {
        super(view -> DesktopNativeLayout.builder().keep("machine", panel(name, view), 0, 0).build());
    }

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> EngineeringMenus.bind());
        for (String name : EngineeringMenus.MENUS)
            NativeWindowPolish.installTemplate(EngineeringMenus.MOD, EngineeringMenus.MOD + ":" + name,
                    () -> new EngineeringClient(name));
    }

    static DesktopWindowBounds panel(String name, DesktopNativeView view) {
        return switch (name) {
            // Newer crates have an editable name immediately above the first row.
            case "woodencrate" -> view.widgets().stream().anyMatch(widget -> widget.bounds().y() < 17)
                    ? new DesktopWindowBounds(4, 3, 168, 71) : new DesktopWindowBounds(7, 17, 162, 54);
            case "craftingtable" -> new DesktopWindowBounds(3, 15, 170, 102);
            case "workbench" -> new DesktopWindowBounds(0, 0, 176, 74);
            case "circuittable" -> new DesktopWindowBounds(0, 0, 234, 83);
            case "logic_unit" -> new DesktopWindowBounds(32, 0, 112, 74);
            case "item_batcher" -> new DesktopWindowBounds(0, 14, 176, 97);
            case "sorter", "fluidsorter" -> new DesktopWindowBounds(0, 0, 176, 153);
            // The open lid extends above the publisher's nominal image.
            case "toolboxblock" -> new DesktopWindowBounds(0, -18, 176, 161);
            case "cloche" -> new DesktopWindowBounds(0, 0, 176, 76);
            case "turret_gun", "turret_chem" -> new DesktopWindowBounds(0, 0, 176, 98);
            default -> throw new IllegalArgumentException("Missing Immersive Engineering panel " + name);
        };
    }

    @Override public SessionFragments createState(DesktopWindowSetupContext<AbstractContainerMenu> context) {
        return new SessionFragments();
    }

    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, SessionFragments> context,
            ResourceLocation channel, byte[] data) {
        if (!EngineeringMenus.DATA.equals(channel) || !(context.model() instanceof IEContainerMenu menu)) return;
        var message = context.state().receive(data);
        if (message != null) EngineeringWire.receive(menu, context.minecraft().level.registryAccess(), message);
    }
}
