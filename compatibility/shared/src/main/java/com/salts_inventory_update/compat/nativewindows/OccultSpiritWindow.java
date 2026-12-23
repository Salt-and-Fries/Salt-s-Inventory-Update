package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowSetupContext;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Keep the live entity preview, job information, age, inventory and all filters. */
final class OccultSpiritWindow implements DesktopNativeTemplate<AbstractContainerMenu, Boolean> {
    static void install() {
        NativeWindowPolish.installTemplate("occultism", "occultism:spirit", OccultSpiritWindow::new);
        NativeWindowPolish.installTemplate("occultism", "occultism:spirit_transporter", OccultSpiritWindow::new);
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Boolean> context) {
        var view = context.nativeView();
        int inventoryTop = view.slotBounds(0).orElseThrow().y();
        // The modern inventory moves down for a timed spirit. Preserve the extra lifetime row.
        var body = view.imageBounds().width() == 182
            ? new DesktopWindowBounds(3, 18, 176, inventoryTop - 36 + (Boolean.TRUE.equals(context.state()) ? 13 : 0))
            : new DesktopWindowBounds(4, 4, 168, inventoryTop - 7);
        return DesktopNativeLayout.builder().keep("spirit", body, 0, 0).build();
    }

    @Override public Boolean createState(DesktopWindowSetupContext<AbstractContainerMenu> context) {
        var menu = context.model();
        if (menu.slots.size() != 38) return false;
        try {
            var spirit = menu.getClass().getField("spirit").get(menu);
            return spirit instanceof net.minecraft.world.entity.TamableAnimal
                && (int) ForeignMenuAccess.invoke(spirit, "getSpiritMaxAge") >= 0;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unable to resolve Occultism spirit lifetime", failure);
        }
    }
}
