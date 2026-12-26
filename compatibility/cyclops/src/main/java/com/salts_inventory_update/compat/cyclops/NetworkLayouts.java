package com.salts_inventory_update.compat.cyclops;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;

/** Keep each peripheral's publisher layout, including settings tabs that sit
 * outside the central plate. Player inventory and equipment belong to SIU. */
final class NetworkLayouts {
    private NetworkLayouts() {}

    static DesktopNativeLayout layout(DesktopNativeView view, String id) {
        var image = view.imageBounds();
        int firstPlayer = view.slots().stream().filter(DesktopNativeView.Slot::player)
                .mapToInt(slot -> slot.bounds().y()).filter(y -> y > 0).min().orElse(image.height() - 81);
        return switch (id) {
            case "integrateddynamics:part_reader", "integrateddynamics:part_writer" ->
                    body(4, 4, 187, firstPlayer - 1)
                        .hide(new DesktopWindowBounds(4, 4, 75, 11))
                        .hide(new DesktopWindowBounds(174, 132, 17, 9))
                        .exterior("settings", new DesktopWindowBounds(-21, 0, 21, 39), -21, 20)
                        .build();
            case "integrateddynamics:part_display" -> body(4, 11, 168, firstPlayer - 1)
                    .hide(new DesktopWindowBounds(4, 11, 70, 5)).build();
            case "integratedcrafting:part_interface_crafting" ->
                    body(4, 19, 168, 42)
                        .exterior("settings", new DesktopWindowBounds(154, 0, 22, 19), 180, 20)
                        .build();
            case "integrateddynamics:aspect_settings" ->
                    body(4, 16, image.width() - 8, firstPlayer - 1)
                        .exterior("back", new DesktopWindowBounds(7, 5, 12, 10), -13, 20).build();
            case "integratedcrafting:part_interface_crafting_attuned_recipes" ->
                    body(4, 4, 187, firstPlayer - 1)
                            .exterior("settings", new DesktopWindowBounds(-21, 0, 21, 39), -21, 20)
                            .build();
            case "integrateddynamics:part_offset", "integratedcrafting:part_interface_crafting_attuned_offsets" ->
                    body(4, 4, 206, firstPlayer - 1)
                    .hide(new DesktopWindowBounds(4, 4, 68, 11)).build();
            case "integratedcrafting:part_interface_crafting_settings" ->
                    body(4, 4, 206, firstPlayer - 1)
                        .exterior("offsets", new DesktopWindowBounds(-21, 9, 21, 21), -21, 20).build();
            case "integrateddynamics:part_settings" ->
                    body(4, 4, Math.max(206, image.width() - 8), firstPlayer - 1).build();
            case DynamicsMenus.JOBS ->
                    body(4, 16, 248, 218)
                            .hide(new DesktopWindowBounds(234, 196, 18, 22)).build();
            case DynamicsMenus.STORAGE -> storage(view, "machine");
            case DynamicsMenus.PART_AMOUNT, DynamicsMenus.ITEM_AMOUNT, DynamicsMenus.PART_PLAN,
                    DynamicsMenus.ITEM_PLAN, DynamicsMenus.JOB_DETAIL -> {
                boolean quantity = id.equals(DynamicsMenus.PART_AMOUNT) || id.equals(DynamicsMenus.ITEM_AMOUNT);
                boolean portable = id.equals(DynamicsMenus.ITEM_PLAN) || id.equals(DynamicsMenus.ITEM_AMOUNT);
                // The quantity picker has a player inventory. The resizable
                // plan's bottom edge instead contains Start, Back and Notify.
                int bottom = quantity ? firstPlayer - 1 : image.height() - 4;
                yield DesktopNativeLayout.builder().keep(portable ? "editor" : "machine",
                        new DesktopWindowBounds(4, 4, image.width() - 8, bottom - 4), 0, 0).build();
            }
            case DynamicsMenus.PORTABLE -> storage(view, "editor");
            case "integratedscripting:part_terminal_scripting" -> {
                for (var panel : view.widgets()) {
                    // The confirmation and rename prompts straddle the file
                    // rail and editor. Project the entire active dialog once.
                    if (panel.visible() && panel.type().endsWith(".WidgetDialog"))
                        yield DesktopNativeLayout.builder().keep("dialog", panel.bounds(), 0, 0).build();
                    if (panel.id().equals("script/focus"))
                        yield DesktopNativeLayout.builder().keep("machine", panel.bounds(), 0, 0).build();
                }
                // The editor starts at x=80, four units inside the usual
                // frame crop. Keep the full line numbers beside the text.
                yield body(80, 4, 172, firstPlayer - 1)
                        .hide(new DesktopWindowBounds(80, 4, 104, 13))
                        .hide(new DesktopWindowBounds(80, 134, 4, 24))
                        .exterior("files", new DesktopWindowBounds(0, 0, 79, 240), -79, 0)
                        .build();
            }
            case DynamicsMenus.DRIVE -> body(4, 14, 168, 37).build();
            default -> throw new IllegalArgumentException("Unknown network menu " + id);
        };
    }

    private static DesktopNativeLayout storage(DesktopNativeView view, String region) {
        var image = view.imageBounds();
        int width = image.width() - 5;
        int bottom = image.height() - 94;
        var plan = DesktopNativeLayout.builder().keep(region, new DesktopWindowBounds(0, 0, width, bottom), 0, 0);
        // The terminal expands after a tab is selected, but its three variable
        // filters and save button follow the centered inventory, not the grid.
        // Use the native hotbar origin even though the hotbar itself is detached.
        var hotbar = view.slots().get(0).bounds();
        var filters = new DesktopWindowBounds(hotbar.x() + 170, hotbar.y() - 59, 20, 76);
        // In centered mode the grid already includes the recipe panel. In
        // side-by-side mode the native hotbar moves 60 px right and the recipe
        // panel would otherwise be lost with the detached player slots.
        int center = (image.width() - 56) / 2;
        boolean sideRecipe = hotbar.x() > center;
        boolean shortWide = bottom < 310 && width > 300;
        int recipeLeft = (width - (shortWide ? 142 : 120)) / 2;
        if (sideRecipe)
            plan.keep("crafting", new DesktopWindowBounds(center - 137, bottom + 1, 120, 68),
                    recipeLeft, bottom);
        // On the five-row preset the final scale button extends below the
        // ingredient grid. Keep the end of its strip when detaching the bag.
        if (bottom < 151 && view.slots().stream().anyMatch(slot -> !slot.player() && slot.active()))
            plan.keep("toolbar-foot", new DesktopWindowBounds(0, bottom, 20, 151 - bottom), 0, bottom);
        // Keep filters inside a full-width window, alongside the recipe on
        // short displays or in the toolbar's unoccupied foot on taller ones.
        if (bottom >= 310) plan.keep("storage-actions", filters, 0, bottom - 76);
        else if (shortWide) plan.keep("storage-actions", filters, sideRecipe ? recipeLeft + 122 : 22, bottom);
        else plan.keep("storage-actions", filters, width + 2, 21);
        return plan.build();
    }

    private static DesktopNativeLayout.Builder body(int left, int top, int width, int bottom) {
        return DesktopNativeLayout.builder().keep("machine", new DesktopWindowBounds(left, top, width, bottom - top), 0, 0);
    }
}
