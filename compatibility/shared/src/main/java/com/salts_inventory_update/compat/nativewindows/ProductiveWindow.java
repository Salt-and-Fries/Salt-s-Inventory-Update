package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Keep the publisher's machine face, including its active upgrades, without the attached inventory. */
record ProductiveWindow(String name) implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        return layout(context.nativeView(), context.fontWidth(context.originalTitle()));
    }

    static void install() {
        ProductiveMenus.bind();
        ProductiveMenus.MENUS.forEach((mod, machines) -> {
            for (String name : machines)
                NativeWindowPolish.installTemplate(mod, mod + ":" + name, () -> new ProductiveWindow(name));
        });
    }

    DesktopNativeLayout layout(DesktopNativeView view, int titleWidth) {
        var face = switch (name) {
            case "gene_indexer" -> NativeWindowPolish.slots(view);
            case "feeding_trough", "feeder" -> {
                var grid = NativeWindowPolish.slots(view).regions().get(0).source();
                int width = Math.max(grid.width(), name.equals("feeder") ? 104 : 120);
                yield DesktopNativeLayout.builder().canvas(width, grid.height())
                        .keep("feed", grid, (width - grid.width()) / 2, 0).build();
            }
            case "cryo_stasis" -> DesktopNativeLayout.builder()
                    // Keep the entire search EditBox (y=147..162), including its transparent
                    // bottom four pixels, or the next layout pass will drop keyboard focus.
                    .keep("catalogue", new DesktopWindowBounds(4, 17, 97, 146), 0, 0)
                    .keep("cages", new DesktopWindowBounds(107, 17, 18, 54), 103, 0).build();
            default -> machine(view, name.equals("farm_controller"));
        };
        // The same slab menu uses a longer title when stacked. Measure the
        // localized name and center all regions together, preserving slot pitch.
        return NativeBatchLayouts.center(face, titleWidth + 36);
    }

    private static DesktopNativeLayout machine(DesktopNativeView view, boolean farm) {
        // An expanded or simulated hive includes four upgrade slots. Its plain
        // variant uses the same menu class and a narrower texture. Use the
        // actual rail, not the nominal width or the mod's default config.
        var upgrades = DesktopNativeView.union(view.slots().stream()
                .filter(slot -> !slot.player() && (slot.bounds().x() == 177 || slot.bounds().x() == 164)
                        && slot.bounds().y() >= 7 && slot.bounds().y() < 79)
                .map(DesktopNativeView.Slot::bounds).toList());
        var layout = DesktopNativeLayout.builder();
        // Gauges and animation sprites span the native face even when there
        // are no ingredients in the central area (generator, foundry, etc.).
        // Forge centers the 202 px artwork in a 176 px screen. Both its
        // upgrade rail and the entire machine face shift left by 13 px.
        int left = upgrades.map(rail -> rail.x() - 170).orElse(7);
        // The farm's 9×3 grid starts two pixels below the other machines.
        var face = new DesktopWindowBounds(left, farm ? 18 : 16, 162, farm ? 54 : 55);
        if (upgrades.isEmpty()) return layout.keep("machine", face, 0, 0).build();
        return layout.keep("machine", face, 0, 9)
                .keep("upgrades", upgrades.get(), 170, 0).build();
    }
}
