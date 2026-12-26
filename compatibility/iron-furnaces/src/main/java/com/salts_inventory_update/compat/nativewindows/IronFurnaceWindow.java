package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import ironfurnaces.capability.ClientShowConfig;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** The native augment button switches the same 19 cells between furnace,
 * generator, factory and augment views. Keep all four at a stable origin. */
public record IronFurnaceWindow(boolean heater, boolean modern)
        implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    public static void install(boolean modern) {
        if (!DesktopEnvironment.isModLoaded(IronFurnaceMenus.MOD)) return;
        for (String path : IronFurnaceMenus.PATHS)
            NativeWindowPolish.installTemplate(IronFurnaceMenus.MOD, IronFurnaceMenus.MOD + ":" + path,
                    () -> new IronFurnaceWindow(path.equals("heater"), modern));
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        var plan = DesktopNativeLayout.builder();
        if (heater) {
            plan.keep("heater", new DesktopWindowBounds(65, 30, 46, 48), 0, 0);
        } else {
            plan.keep("machine", new DesktopWindowBounds(4, 4, 168, 68), 0, 0);
            // Factory inputs reach up to y=5. All other modes have a
            // title at y=6 and the augment toggle in the top-right corner.
            boolean factory = context.model().getSlot(9).isActive();
            if (!factory) plan.hide(new DesktopWindowBounds(4, 4, 157, 11));

            // The native setting is a player preference shared across all
            // open furnaces. Match it on every layout, including reopens.
            boolean open = ClientShowConfig.getShowConfig() == 1;
            var drawer = open
                    ? new DesktopWindowBounds(-56, modern ? 0 : 4, 56, modern ? 91 : 107)
                    : modern ? new DesktopWindowBounds(-13, 2, 12, 13)
                             : new DesktopWindowBounds(-20, 4, 20, 26);
            plan.exterior("settings", drawer, drawer.x(), 8);
        }
        return NativeBatchLayouts.center(plan.build(), context.fontWidth(context.originalTitle()) + 100);
    }
}
