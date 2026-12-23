package com.salts_inventory_update.compat.refined.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotGeometry;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.ultramega.rsinsertexportupgrade.container.UpgradePlayerSlot;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** The editor locks a selector on press and toggles it on release. Keep
 * that complete native gesture, including drag cancellation, with the editor.
 * The filter row and export sockets still use desktop item handling. */
@Pseudo
@Mixin(targets = "com.ultramega.rsinsertexportupgrade.screen.UpgradeScreen", remap = false)
abstract class ClassicUpgradeScreenMixin implements DesktopNativeSlotGeometry {
    @Override public DesktopWindowBounds desktopSlotBounds(int id, DesktopWindowBounds original) {
        return original;
    }

    @Override public int desktopSlotAt(double x, double y) {
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        for (var slot : menu.slots) {
            if (x >= slot.x - 1 && x < slot.x + 17 && y >= slot.y - 1 && y < slot.y + 17 && slot.isActive()) {
                return slot instanceof UpgradePlayerSlot && menu.getCarried().isEmpty() ? -1 : slot.index;
            }
        }
        return -1;
    }
}
