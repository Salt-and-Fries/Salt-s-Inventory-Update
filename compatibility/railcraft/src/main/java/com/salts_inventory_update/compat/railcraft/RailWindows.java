package com.salts_inventory_update.compat.railcraft;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.compat.nativewindows.CompactNativeTemplate;
import com.salts_inventory_update.compat.nativewindows.NativeBatchLayouts;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import mods.railcraft.world.inventory.RailcraftMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public final class RailWindows extends CompactNativeTemplate<Void> {
    // Client-thread index of expected types only. The desktop owns all
    // actual menu references and authenticates each update at delivery.
    private static final Int2ObjectOpenHashMap<MenuType<?>> LIVE = new Int2ObjectOpenHashMap<>();

    private RailWindows(String name) {
        super(view -> layout(name, view));
    }

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> RailMenus.bind());
        for (String name : RailMenus.MENUS)
            NativeWindowPolish.installTemplate(RailMenus.MOD, RailMenus.MOD + ":" + name, () -> new RailWindows(name));
    }

    @Override public void opened(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        LIVE.put(context.sessionId(), context.model().getType());
    }

    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        LIVE.remove(context.sessionId(), context.model().getType());
    }

    @Override public boolean supportsGhostIngredients() { return true; }

    public static AbstractContainerMenu widgetOwner(AbstractContainerMenu ordinary, int windowId) {
        if (ordinary.containerId == windowId) return ordinary;
        var type = LIVE.get(windowId);
        if (type == null) return ordinary;
        var menu = DesktopClientApi.findHostedMenu(windowId, type);
        return menu instanceof RailcraftMenu ? menu : ordinary;
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        return NativeBatchLayouts.center(super.nativeLayout(context), context.fontWidth(title(context)) + 72);
    }

    private static DesktopNativeLayout layout(String name, DesktopNativeView view) {
        // The player inventory normally starts at H - 94. Loaders and
        // item detectors use the caption row for filters and their buttons.
        var image = view.imageBounds();
        if (name.equals("energy_minecart")) {
            // Only a charge gauge, no player slots. Some releases still
            // paint a player inventory caption on the empty lower panel.
            return DesktopNativeLayout.builder()
                    .keep("machine", new DesktopWindowBounds(6, 28, 164, 28), 0, 0).build();
        }
        int end = switch (name) {
            case "item_manipulator", "fluid_manipulator", "item_detector" -> 80;
            case "hobbyist_steam_engine", "tank_minecart", "coke_oven",
                    "solid_fueled_steam_boiler", "fluid_fueled_steam_boiler" -> 74;
            case "steam_turbine" -> 54;
            case "switch_track_routing", "routing_detector" -> 67;
            default -> image.height() - 94;
        };
        // Locomotive throttle and direction controls occupy the full width.
        int edge = name.endsWith("_locomotive") ? 4 : 6;
        var panel = new DesktopWindowBounds(edge, 15, image.width() - edge * 2, end - 15);
        if (name.equals("steam_turbine")) {
            // Its Usage meter shares the last eight pixels with the player label.
            return DesktopNativeLayout.builder().keep("machine", panel, 0, 0)
                    .hide(new DesktopWindowBounds(6, 46, 84, 8)).build();
        }
        if (name.equals("track_layer") || name.equals("track_relayer") || name.equals("track_undercutter")) {
            // Only the toggle extends into the inventory caption row.
            var toggle = new DesktopWindowBounds(120, image.height() - 100, 40, 16);
            return DesktopNativeLayout.builder().keep("machine", panel, 0, 0)
                    .move("toggle", toggle, toggle.x() - edge, toggle.y() - panel.y()).build();
        }
        if (name.equals("routing_track") || name.equals("routing_detector") || name.equals("switch_track_routing")) {
            // The padlock straddles the original title and content rows. Keep
            // it intact without painting any part of that title a second time.
            return DesktopNativeLayout.builder().keep("machine", panel, 0, 7)
                    .move("lock", new DesktopWindowBounds(152, 8, 16, 16), 146, 0).build();
        }
        return DesktopNativeLayout.builder().keep("machine", panel, 0, 0).build();
    }
}
