package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopInsets;
import com.salts_inventory_update.api.client.desktop.DesktopMenuFactories;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class GadgetWindows {
    private GadgetWindows() {}

    public static void initializeMining() {
        DesktopClientApi.onClientStarted(client -> {
            GadgetMenus.install(GadgetMenus.MINING);
            // Ghost-only menus may not qualify for automatic native reconstruction.
            CompatibilityRegistrations.register(GadgetMenus.MINING, () -> {
                var type = NativeMenuSupport.type(GadgetMenus.FILTER);
                if (type != null) DesktopMenuFactories.register(type, (mc, player, id, bytes) ->
                        MiningControls.createFilter(type, id, player.getInventory(), bytes));
            });
        });
        NativeWindowPolish.installTemplate(GadgetMenus.MINING, GadgetMenus.FILTER,
                () -> new Machine("mininggadgets.tooltip.single.filters",
                        DesktopNativeLayout.automatic(new DesktopWindowBounds(7, 17, 162, 54))));
        NativeWindowPolish.installTemplate(GadgetMenus.MINING, GadgetMenus.TABLE,
                () -> new Machine("block.mininggadgets.modificationtable", table()));
    }

    public static void initializeBuilding() {
        DesktopClientApi.onClientStarted(client -> GadgetMenus.install(GadgetMenus.BUILDING));
        NativeWindowPolish.installTemplate(GadgetMenus.BUILDING, GadgetMenus.MANAGER,
                () -> new Machine("block.buildinggadgets2.template_manager", manager()));
    }

    static DesktopNativeLayout table() {
        return DesktopNativeLayout.builder()
                .keep("upgrades", new DesktopWindowBounds(7, 7, 162, 72), 0, 0)
                .exterior("gadget", new DesktopWindowBounds(-23, 77, 24, 30),
                        -24, DesktopInsets.SALT.top() + 21)
                .build();
    }

    static DesktopNativeLayout manager() {
        return DesktopNativeLayout.builder()
                .keep("preview", new DesktopWindowBounds(-13, -6, 162, 99), 0, 0)
                .exterior("actions", new DesktopWindowBounds(156, 8, 71, 111),
                        162 + DesktopInsets.SALT.horizontal(), DesktopInsets.SALT.top() - 6)
                .build();
    }

    private record Machine(String key, DesktopNativeLayout layout)
            implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
        @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
            return Component.translatable(key);
        }

        @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
            return layout;
        }
    }
}
