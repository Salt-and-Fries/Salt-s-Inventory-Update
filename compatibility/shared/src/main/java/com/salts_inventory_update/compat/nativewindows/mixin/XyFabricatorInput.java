package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRegion;
import com.salts_inventory_update.api.client.desktop.DesktopNativeWidgetInput;
import com.salts_inventory_update.compat.nativewindows.NativePointer;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Only the nine blue recipe cells belong to the Fabricator's ghost recipe.
 * Keep the locked result and amber storage on their normal menu paths. */
@Pseudo
@Mixin(targets = {"tv.soaryn.xycraft.machines.gui.FabricatorUI",
                  "tv.soaryn.xycraft.machines.gui.client.FabricatorUI"}, remap = false)
abstract class XyFabricatorInput extends AbstractContainerScreen<AbstractContainerMenu>
        implements DesktopNativeWidgetInput {
    protected XyFabricatorInput(AbstractContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override public boolean desktopWidgetPressed(DesktopNativeContext<?, ?> context, double x, double y, int button) {
        if (button != 0 && button != 1) return false;
        var point = context.nativeSourceAt(x, y).orElse(null);
        if (point == null || point.x() < 12 || point.x() >= 66 || point.y() < 15 || point.y() >= 69) return false;
        for (var cell : context.nativeView().slots()) {
            if (cell.player() || !cell.active() || !DesktopNativeRegion.contains(cell.bounds(), point.x(), point.y()))
                continue;
            // BaseMenuUI reads hoveredSlot from its last draw. A moved window
            // or a fast pointer can place the press over a different cell.
            var previous = hoveredSlot;
            hoveredSlot = menu.getSlot(cell.menuSlotId());
            try {
                NativePointer.click(this, leftPos + point.x(), topPos + point.y(), button, false);
                return true;
            } finally {
                hoveredSlot = previous;
            }
        }
        return false;
    }
}
