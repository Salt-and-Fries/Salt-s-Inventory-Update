package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import java.lang.reflect.Field;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Keep the portrait and four worn items next to the citizen's own inventory. */
public final class CitizenWindow extends CompactNativeTemplate<Void> {
    private static Entity portrait;
    private final Field tooltipOwner;
    private AbstractContainerScreen<?> screen;

    // Like the original renderer this scope lives only on the render thread.
    public static void drawPortrait(Entity citizen, Runnable draw) {
        Entity previous = portrait;
        portrait = citizen;
        try {
            draw.run();
        } finally {
            portrait = previous;
        }
    }

    public static boolean showWorldName(Entity citizen) {
        return portrait != citizen;
    }

    CitizenWindow() {
        super(CitizenWindow::compose);
        try {
            tooltipOwner = Class.forName("com.minecolonies.core.client.gui.containers.WindowCitizenInventory")
                    .getField("activeCitizenInventory");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing MineColonies citizen tooltip owner", failure);
        }
    }

    static DesktopNativeLayout compose(DesktopNativeView view) {
        var storage = DesktopNativeView.union(view.slots().stream().filter(slot ->
                !slot.player() && slot.bounds().x() < 172).map(DesktopNativeView.Slot::bounds).toList()).orElseThrow();
        // In the original the portrait extends below short inventories.
        // Keep its region separate so the Inventory label cannot leak through.
        return DesktopNativeLayout.builder()
                .keep("storage", storage, 0, 0)
                .keep("equipment", new DesktopWindowBounds(172, 22, 68, 72), storage.width() + 3, 0).build();
    }

    @Override public void opened(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        try {
            Object owner = tooltipOwner.get(null);
            if (owner instanceof AbstractContainerScreen<?> view && view.getMenu() == context.model()) screen = view;
            focusChanged(context, context.focused());
        } catch (IllegalAccessException failure) {
            throw new IllegalStateException("Cannot read MineColonies citizen tooltip owner", failure);
        }
    }

    // The original screen only clears this static in onClose. Hosted screen
    // removal calls removed(), and several citizen sessions can coexist.
    @Override public void focusChanged(DesktopWindowContext<AbstractContainerMenu, Void> context, boolean focused) {
        if (screen == null) return;
        try {
            if (focused && context.visible()) tooltipOwner.set(null, screen);
            else if (tooltipOwner.get(null) == screen) tooltipOwner.set(null, null);
        } catch (IllegalAccessException failure) {
            throw new IllegalStateException("Cannot update MineColonies citizen tooltip owner", failure);
        }
    }

    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        focusChanged(context, false);
        screen = null;
    }
}
