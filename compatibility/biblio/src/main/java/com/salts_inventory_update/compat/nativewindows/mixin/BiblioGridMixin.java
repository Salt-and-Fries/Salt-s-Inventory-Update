package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRegion;
import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotDecorations;
import com.salts_inventory_update.api.client.desktop.DesktopNativeWidgetInput;
import com.salts_inventory_update.compat.nativewindows.ForeignMenuAccess;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** The native screen toggles empty recipe cells in slotClicked before its
 * regular inventory click. The desktop owns that second operation. */
@Pseudo
@Mixin(targets = {"com.github.minecraftschurlimods.bibliocraft.client.screen.BCScreenWithToggleableSlots",
        "at.minecraftschurli.mods.bibliocraft.client.screen.BCScreenWithToggleableSlots"}, remap = false)
abstract class BiblioGridMixin implements DesktopNativeWidgetInput, DesktopNativeSlotDecorations {
    @Shadow protected abstract void setSlotDisabled(int slot, boolean disabled);

    @Override public boolean desktopDecorateEmptySlot(int index) { return index >= 0 && index < 9; }

    @Override public boolean desktopWidgetPressed(DesktopNativeContext<?, ?> context, double x, double y, int button) {
        if (button < 0 || button > 1 || !context.inventoryAvailable() || context.minecraft().player.isSpectator()) return false;
        var point = context.nativeSourceAt(x, y).orElse(null);
        if (point == null || !(context.model() instanceof AbstractContainerMenu menu)) return false;
        for (var slot : context.nativeView().slots()) {
            int index = slot.menuSlotId();
            if (index < 0 || index >= 9 || !slot.active()
                    || !DesktopNativeRegion.contains(slot.bounds(), point.x(), point.y())) continue;
            if (menu.getSlot(index).hasItem()) return false;
            boolean disabled = (boolean) ForeignMenuAccess.invoke(menu, "isSlotDisabled", new Class<?>[]{int.class}, index);
            boolean empty = context.carriedStack().isEmpty();
            if (disabled || empty) setSlotDisabled(index, !disabled);
            return empty;
        }
        return false;
    }
}
