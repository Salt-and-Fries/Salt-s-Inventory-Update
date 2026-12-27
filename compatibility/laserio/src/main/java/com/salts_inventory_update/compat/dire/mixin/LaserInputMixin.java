package com.salts_inventory_update.compat.dire.mixin;

import com.direwolf20.laserio.common.containers.CardItemContainer;
import com.direwolf20.laserio.common.containers.LaserNodeContainer;
import com.direwolf20.laserio.common.containers.customslot.FilterBasicSlot;
import com.direwolf20.laserio.common.items.CardCloner;
import com.direwolf20.laserio.common.items.cards.BaseCard;
import com.direwolf20.laserio.common.items.filters.BaseFilter;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRegion;
import com.salts_inventory_update.api.client.desktop.DesktopNativeWidgetInput;
import com.salts_inventory_update.compat.nativewindows.LaserWindows;
import com.salts_inventory_update.compat.nativewindows.NativePointer;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Samples, the cloner and nested editors are native actions. Ordinary inventory
 * clicks still use desktop pickup, shift-transfer and drag handling. */
@Pseudo
@Mixin(targets = {
        "com.direwolf20.laserio.client.screens.LaserNodeScreen",
        "com.direwolf20.laserio.client.screens.CardItemScreen",
        "com.direwolf20.laserio.client.screens.FilterBasicScreen",
        "com.direwolf20.laserio.client.screens.FilterCountScreen",
        "com.direwolf20.laserio.client.screens.FilterTagScreen",
        "com.direwolf20.laserio.client.screens.FilterNBTScreen"
}, remap = false)
abstract class LaserInputMixin extends AbstractContainerScreen<AbstractContainerMenu> implements DesktopNativeWidgetInput {
    protected LaserInputMixin(AbstractContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override public boolean desktopWidgetPressed(DesktopNativeContext<?, ?> context, double x, double y, int button) {
        var point = context.nativeSourceAt(x, y).orElse(null);
        if (point == null || context.model() != menu) return false;
        if (this instanceof LaserWindows.TagList tags) tags.siu$pointAtTag(point.x(), point.y());
        for (var cell : context.nativeView().slots()) {
            if (cell.player() || !cell.active() || !DesktopNativeRegion.contains(cell.bounds(), point.x(), point.y())) continue;
            var slot = menu.getSlot(cell.menuSlotId());
            var cursor = context.carriedStack();
            boolean nested = button == 1 && menu instanceof CardItemContainer
                    && cell.menuSlotId() == 0 && slot.getItem().getItem() instanceof BaseFilter;
            boolean card = menu instanceof LaserNodeContainer && cell.menuSlotId() < 9
                    && slot.getItem().getItem() instanceof BaseCard && (button == 1 || cursor.getItem() instanceof CardCloner);
            if (!(slot instanceof FilterBasicSlot) && !nested && !card) return false;
            var previous = hoveredSlot;
            var carried = menu.getCarried();
            hoveredSlot = slot;
            menu.setCarried(cursor.copy());
            try {
                NativePointer.click(this, leftPos + point.x(), topPos + point.y(), button, false);
            } finally {
                menu.setCarried(carried);
                hoveredSlot = previous;
            }
            return true;
        }
        return false;
    }
}
