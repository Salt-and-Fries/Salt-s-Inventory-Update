package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopInsets;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;

/** Cut at the native slot wells. Keep oven artwork and the original utensil rail. */
public final class KitchenWindows {
    private KitchenWindows() {}

    public static void initializeClient() {
        installStorage();
        NativeWindowPolish.install(KitchenAppliances.MOD, KitchenAppliances.OVEN.menu,
                view -> compose(KitchenAppliances.OVEN, view));
    }

    static void installStorage() {
        DesktopClientApi.onClientStarted(client -> CompatibilityRegistrations.register(
                KitchenAppliances.MOD, KitchenAppliances::install));
        for (var appliance : KitchenAppliances.values()) {
            if (appliance == KitchenAppliances.OVEN) continue;
            NativeWindowPolish.install(KitchenAppliances.MOD, appliance.menu, view -> compose(appliance, view));
        }
        // 1.21.1 opens vanilla's registered crafting table. Later versions
        // register their own menu with the same recipe button and grid.
        NativeWindowPolish.installTemplate(KitchenAppliances.MOD, KitchenAppliances.BOARD,
                () -> new MockupNativeTemplate<>(KitchenWindows::board));
    }

    static DesktopNativeLayout board(DesktopNativeView view) {
        var layout = DesktopNativeLayout.builder()
                .keep("board", new DesktopWindowBounds(5, 16, 149, 55), 0, 0).build();
        for (var slot : view.slots())
            if (!slot.player() && layout.placements(slot.bounds()).isEmpty()) return NativeWindowPolish.machine(view);
        return layout;
    }

    // The original recipe screen does not draw its provider title. Several
    // releases therefore ship only a block/item name and the edition subtitle.
    static Component recipeTitle(Component original) {
        String key = original.getString();
        return switch (key) {
            case "container.cookingforblockheads.cooking_table" -> Component.translatable(
                    Language.getInstance().has("block.cookingforblockheads.cooking_table")
                            ? "block.cookingforblockheads.cooking_table" : "item.cookingforblockheads.cooking_table");
            case "container.cookingforblockheads.recipe_book", "container.cookingforblockheads.crafting_book",
                    "container.cookingforblockheads.no_filter_edition" ->
                    Component.translatable("tooltip." + key.substring("container.".length()));
            case "cookingforblockheads:recipe_book", "cookingforblockheads:crafting_book",
                    "cookingforblockheads:no_filter_edition" -> Component.translatable("tooltip." + key);
            default -> original;
        };
    }

    static DesktopNativeLayout recipes(DesktopNativeView view) {
        // Keep the search box above the paper, both paging arrows and the count
        // underneath the matrix. The original player cells start at y=91.
        var layout = DesktopNativeLayout.builder()
                .keep("recipes", new DesktopWindowBounds(7, -7, 162, 93), 0, 0)
                // The publisher's raised search tab leaves a stepped outline in
                // the old title margin. Do not paint that edge onto Salt's frame.
                .hide(new DesktopWindowBounds(7, -7, 90, 14));
        var buttons = DesktopNativeView.union(view.widgets().stream()
                .filter(button -> button.bounds().x() >= 175)
                .map(DesktopNativeView.Widget::bounds).toList());
        buttons.ifPresent(rail -> layout.exterior("sorting", rail, 162 + DesktopInsets.SALT.left() + DesktopInsets.SALT.right(),
                DesktopInsets.SALT.top() + rail.y() + 7));
        return layout.build();
    }

    static DesktopNativeLayout compose(KitchenAppliances appliance, DesktopNativeView view) {
        var layout = DesktopNativeLayout.builder();
        if (appliance == KitchenAppliances.OVEN) {
            // The power upgrade shifts the food, fuel and processing cells five pixels left
            // and adds the energy meter at x=173. Keep both sets inside the same crop.
            layout.keep("oven", new DesktopWindowBounds(50, 18, 141, 76), 0, 0);
            layout.exterior("utensils", new DesktopWindowBounds(0, 10, 25, 87), -25, DesktopInsets.SALT.top() - 8);
        } else {
            // Derive the grid from the actual menu. Counter capacity is configurable and
            // a second fridge above or below combines both 27-cell inventories.
            var grid = DesktopNativeView.union(view.slots().stream().filter(slot -> !slot.player())
                    .map(DesktopNativeView.Slot::bounds).toList()).orElseThrow();
            int width = Math.max(144, grid.width());
            layout.canvas(width, grid.height()).keep("storage", grid, (width - grid.width()) / 2, 0);
        }
        return layout.build();
    }
}
