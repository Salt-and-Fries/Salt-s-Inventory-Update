package com.salts_inventory_update.compat.modular.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRegion;
import com.salts_inventory_update.api.client.desktop.DesktopNativeWidgetInput;
import com.salts_inventory_update.compat.modular.RouterClient;
import com.salts_inventory_update.compat.nativewindows.NativePointer;
import me.desht.modularrouters.container.ModuleMenu;
import me.desht.modularrouters.container.RouterMenu;
import me.desht.modularrouters.item.module.ModuleItem;
import me.desht.modularrouters.item.smartfilter.SmartFilterItem;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Native middle-click reads getSlotUnderMouse(). Forward only the two real
 * editor gestures and resolve them from this press, even just after a drag. */
@Pseudo
@Mixin(targets = {"me.desht.modularrouters.client.gui.ModularRouterScreen",
        "me.desht.modularrouters.client.gui.module.ModuleScreen",
        "me.desht.modularrouters.client.gui.module.AbstractModuleScreen"}, remap = false)
abstract class RouterInputMixin extends AbstractContainerScreen<AbstractContainerMenu>
        implements DesktopNativeWidgetInput {
    protected RouterInputMixin(AbstractContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override public boolean desktopWidgetPressed(DesktopNativeContext<?, ?> context, double x, double y, int button) {
        if (button != 2 || !context.inventoryAvailable() || menu != context.model()) return false;
        var point = context.nativeSourceAt(x, y).orElse(null);
        if (point == null) return false;
        for (var cell : context.nativeView().slots()) {
            if (cell.player() || !cell.active() || !DesktopNativeRegion.contains(cell.bounds(), point.x(), point.y()))
                continue;
            int index = cell.menuSlotId();
            var target = menu.getSlot(index);
            if (!(menu instanceof RouterMenu && index >= 37 && index <= 45 && target.getItem().getItem() instanceof ModuleItem)
                    && !(menu instanceof ModuleMenu && index < 9 && target.getItem().getItem() instanceof SmartFilterItem))
                return false;
            if (menu instanceof ModuleMenu module && RouterClient.openDialog(context, module, index)) return true;
            var previous = hoveredSlot;
            hoveredSlot = target;
            try {
                return NativePointer.click(this, leftPos + point.x(), topPos + point.y(), button, false);
            } finally {
                hoveredSlot = previous;
            }
        }
        return false;
    }
}
