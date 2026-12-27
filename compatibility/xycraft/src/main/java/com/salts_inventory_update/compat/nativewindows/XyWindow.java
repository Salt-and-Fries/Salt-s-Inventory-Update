package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopInsets;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import net.minecraft.network.chat.Component;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** XyCraft draws the player's hex panel separately below the machine canvas. */
public final class XyWindow implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    private final String machine;

    private XyWindow(String machine) { this.machine = machine; }

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> XyMachines.install());
        for (String machine : XyMachines.MACHINES) {
            NativeWindowPolish.installTemplate(XyMachines.MOD, XyMachines.menu(machine), () -> new XyWindow(machine));
        }
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        var original = context.originalTitle();
        // Some builds omit the GUI key while still translating the block.
        if (original.getString().equals("gui." + XyMachines.MOD + "." + machine))
            return Component.translatable("block." + XyMachines.MOD + "." + machine);
        return original;
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        var view = context.nativeView();
        var layout = DesktopNativeLayout.builder().scrollable(true);
        int width = view.imageBounds().width();
        switch (machine) {
            case "fabricator" -> {
                // Both generations draw the mode rail outside the nominal 200px canvas.
                boolean legacy = DesktopEnvironment.isModLoaded("forge");
                var rail = legacy ? new DesktopWindowBounds(-41, -5, 34, 94)
                                  : new DesktopWindowBounds(-37, -2, 30, 88);
                layout.exterior("modes", rail, 1 - rail.width(), DesktopInsets.SALT.top() + rail.y());
                layout.keep("machine", new DesktopWindowBounds(0, 0, width, 84), 0, 0);
            }
            // The fluid gauge plate begins above the nominal canvas. The menu's fifth
            // machine slot is a hidden fluid synchronization item, not an input.
            case "tank" -> layout.keep("tank", new DesktopWindowBounds(0, -8, width, 100), 0, 0);
            case "collector", "soaryn_box" ->
                    layout.keep("machine", new DesktopWindowBounds(8, 10, width - 16, 66), 0, 0);
            // Five freestanding directional columns project above the image origin.
            case "buffer" -> layout.keep("columns", new DesktopWindowBounds(11, -3, width - 22, 90), 0, 0);
            default -> layout.inherit(view.automaticBounds());
        }
        return layout.build();
    }
}
