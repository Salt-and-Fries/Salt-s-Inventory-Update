package com.salts_inventory_update.compat.titanium;

import com.salts_inventory_update.api.client.desktop.DesktopInsets;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;

/** Preserves the complete machine panel and its two independent inventory rails. */
final class IndustrialLayout {
    // The active ingredient ring reaches one pixel above the idle panel.
    private static final DesktopWindowBounds BODY = new DesktopWindowBounds(4, 14, 168, 85);
    private static final DesktopWindowBounds AUGMENTS = new DesktopWindowBounds(175, 4, 28, 84);
    private static final DesktopWindowBounds CONTAINERS = new DesktopWindowBounds(175, 94, 28, 84);
    private static final DesktopWindowBounds FACING = new DesktopWindowBounds(7, 101, 162, 54);
    private static final DesktopWindowBounds HELP = new DesktopWindowBounds(158, 4, 14, 14);
    private static final DesktopWindowBounds DONATION = new DesktopWindowBounds(-22, 4, 22, 24);

    private IndustrialLayout() {}

    static DesktopNativeLayout blackHoleController(int titleWidth) {
        var grid = new DesktopWindowBounds(48, 14, 80, 82);
        int width = Math.max(grid.width(), Math.min(BODY.width(), titleWidth + 30));
        return DesktopNativeLayout.builder().canvas(width, grid.height())
                .keep("controller", grid, (width - grid.width()) / 2, 0).build();
    }

    static DesktopNativeLayout transport(boolean augments, int titleWidth, boolean help) {
        var panel = new DesktopWindowBounds(4, 15, 168, 66);
        // Allow translated upgrade names plus compact title controls without
        // letting a long resource-pack label push the upgrade rail off screen.
        int width = Math.max(panel.width(), Math.min(252, titleWidth + 30));
        int left = (width - panel.width()) / 2;
        var layout = DesktopNativeLayout.builder().canvas(width, panel.height())
                .keep("transport", panel, left, 0);
        // The Forge transporter lists installed addons on its title-row info icon.
        // Place the tooltip target beside the whitelist button, outside its bounds.
        if (help) layout.move("transport-help", HELP, left + 150, 7);
        if (augments) layout.exterior("augments", AUGMENTS,
                width + DesktopInsets.SALT.horizontal(), DesktopInsets.SALT.top());
        return layout.build();
    }

    static DesktopNativeLayout infinity(boolean backpack) {
        if (!backpack) return DesktopNativeLayout.automatic(BODY);
        // Keep all 32 virtual cells. The tall fluid rail extends below the
        // compact body, so include the original black inner edge at x=0.
        return DesktopNativeLayout.builder().keep("cells", BODY, 0, 0)
                .exterior("power-fluid", new DesktopWindowBounds(-27, 10, 28, 160), -28, DesktopInsets.SALT.top())
                .exterior("switches", new DesktopWindowBounds(175, 10, 28, 84),
                        BODY.width() + DesktopInsets.SALT.horizontal(), DesktopInsets.SALT.top())
                .build();
    }

    static boolean augments(DesktopNativeView view) {
        return view.slots().stream().anyMatch(slot -> !slot.player() && covers(AUGMENTS, slot.bounds()));
    }

    static boolean containers(DesktopNativeView view) {
        return view.slots().stream().anyMatch(slot -> !slot.player() && covers(CONTAINERS, slot.bounds()));
    }

    private static boolean covers(DesktopWindowBounds panel, DesktopWindowBounds cell) {
        return cell.x() >= panel.x() && cell.y() >= panel.y()
                && cell.x() + cell.width() <= panel.x() + panel.width()
                && cell.y() + cell.height() <= panel.y() + panel.height();
    }

    static DesktopNativeLayout machine(boolean augments, boolean containers, boolean donation, boolean facing, boolean help) {
        var layout = DesktopNativeLayout.builder().keep("machine", BODY, 0, 0);
        // The enchantment machines put a tooltip button in the original
        // title. Retain it above the redstone control, clear of both slots.
        if (help) layout.move("enchantment-help", HELP, 150, 52);
        int top = DesktopInsets.SALT.top();
        int right = BODY.width() + DesktopInsets.SALT.horizontal();
        if (donation) layout.exterior("donation", DONATION, -DONATION.width(), top);
        if (augments) layout.exterior("augments", AUGMENTS, right, top);
        // The original bucket wells are beside the player inventory. Move
        // this whole control next to the upper rail, preserving its arrow.
        if (containers) layout.exterior("containers", CONTAINERS, right + (augments ? AUGMENTS.width() : 0), top);
        // Only the upper inventory plate holds the six side controls.
        // The blank lower hotbar strip belongs to the detached inventory.
        if (facing) layout.keep("sides", FACING, (BODY.width() - FACING.width()) / 2, BODY.height() + 2);
        return layout.build();
    }
}
