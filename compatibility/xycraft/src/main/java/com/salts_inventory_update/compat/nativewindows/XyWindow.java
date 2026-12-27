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
        if ((machine.equals("ore_tap") || machine.equals("ore_tap_recipe_selection"))
                && original.getString().equals("xycraft.machine.ore_tap"))
            return Component.translatable("recipe.xycraft.buildings.ore_tap");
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
            case "tank" -> layout.keep("tank", new DesktopWindowBounds(15, -8, width - 30, 100), 0, 0);
            // Both Charger plates share a canvas at -8. Keep the complete
            // 78-high frames and none of the separate player panel below.
            case "charger" -> layout.keep("banks", new DesktopWindowBounds(16, 3, width - 32, 78), 0, 0);
            case "engineering_table" -> {
                // Forge draws an 84-pixel machine and begins the player panel at 86.
                if (DesktopEnvironment.isModLoaded("forge"))
                    layout.keep("machine", new DesktopWindowBounds(0, 0, width, 84), 0, 0);
                else layout.keep("ring", new DesktopWindowBounds(8, -6, width - 16, 100), 0, 0);
            }
            case "ore_tap_recipe_selection" -> layout.keep("recipes", view.imageBounds(), 0, 0);
            case "ore_tap" -> {
                // The native recipe panel ends just above a separate, player-only drawer.
                layout.keep("machine", new DesktopWindowBounds(0, 0, width, 90), 0, 0);
                layout.exterior("controls", new DesktopWindowBounds(-29, 16, 29, 58),
                        -29, DesktopInsets.SALT.top() + 16);
            }
            case "proto" -> {
                layout.keep("recipes", new DesktopWindowBounds(0, 0, width, 192), 0, 0);
                layout.exterior("preview", new DesktopWindowBounds(-100, 24, 100, 144),
                        -100, DesktopInsets.SALT.top() + 24);
            }
            case "collector", "soaryn_box" ->
                    layout.keep("machine", new DesktopWindowBounds(8, 10, width - 16, 66), 0, 0);
            // Five freestanding directional columns project above the image origin.
            case "buffer" -> layout.keep("columns", new DesktopWindowBounds(11, -3, width - 22, 90), 0, 0);
            default -> layout.inherit(view.automaticBounds());
        }
        return layout.build();
    }
}
