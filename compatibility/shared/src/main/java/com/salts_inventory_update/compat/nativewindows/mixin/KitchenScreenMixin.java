package com.salts_inventory_update.compat.nativewindows.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.compat.nativewindows.CatalogInput;
import com.salts_inventory_update.compat.nativewindows.KitchenClick;
import com.salts_inventory_update.compat.nativewindows.NativePointer;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

/** Results and recipe ingredients live only on the client. Route through the
 * native screen for history, ingredient locks and favorites. Never treat the
 * recipe icons as physical items or send a vanilla slot transaction. */
@Pseudo
@Mixin(targets = {
        "net.blay09.mods.cookingforblockheads.client.gui.screen.KitchenScreen",
        "net.blay09.mods.cookingforblockheads.client.gui.screen.RecipeBookScreen"
}, remap = false)
abstract class KitchenScreenMixin implements CatalogInput {
    @Unique
    private Slot siu$cell(AbstractContainerScreen<?> screen, double x, double y) {
        for (int i = 0; i < 21; i++) {
            Slot slot = screen.getMenu().getSlot(i);
            if (x >= slot.x - 1 && x < slot.x + 17 && y >= slot.y - 1 && y < slot.y + 17)
                return slot;
        }
        return null;
    }

    @Override public boolean desktopWidgetPressed(DesktopNativeContext<?, ?> context, double x, double y, int button) {
        var point = context.nativeSourceAt(x, y).orElse(null);
        if (point == null || !(context instanceof DesktopInputContext<?, ?> input)) return false;
        var screen = (AbstractContainerScreen<?>) (Object) this;
        var slot = siu$cell(screen, point.x(), point.y());
        if (slot == null) return false;
        if (!slot.hasItem()) return true;
        if (button != InputConstants.MOUSE_BUTTON_LEFT && button != InputConstants.MOUSE_BUTTON_RIGHT
                && button != InputConstants.MOUSE_BUTTON_MIDDLE) return false;
        if (slot.index >= 12 || input.altDown()) {
            var hover = (NativeHoverAccess) screen;
            var anchor = (NativeScreenGeometryAccess) screen;
            var previous = hover.salts_inventory_compat$hoveredSlot();
            hover.salts_inventory_compat$hoveredSlot(slot);
            try {
                if (NativePointer.click(screen, anchor.salts_inventory_compat$left() + point.x(),
                        anchor.salts_inventory_compat$top() + point.y(), button, input.altDown())) return true;
            } finally {
                hover.salts_inventory_compat$hoveredSlot(previous);
            }
            if (slot.index >= 12) return true;
        }
        screen.setFocused(null);
        KitchenClick.listing(screen.getMenu(), context.minecraft().player, slot.index, button,
                button == InputConstants.MOUSE_BUTTON_MIDDLE, input.shiftDown());
        return true;
    }

    @Override public boolean desktopWidgetScrolled(DesktopNativeContext<?, ?> context, double x, double y,
                                                    double horizontal, double vertical) {
        var point = context.nativeSourceAt(x, y).orElse(null);
        if (point == null || vertical == 0) return false;
        var screen = (AbstractContainerScreen<?>) (Object) this;
        var slot = siu$cell(screen, point.x(), point.y());
        if (slot == null || slot.index < 12) return false;
        var hover = (NativeHoverAccess) screen;
        var anchor = (NativeScreenGeometryAccess) screen;
        var previous = hover.salts_inventory_compat$hoveredSlot();
        hover.salts_inventory_compat$hoveredSlot(slot);
        try {
            return NativePointer.scroll(screen, anchor.salts_inventory_compat$left() + point.x(),
                    anchor.salts_inventory_compat$top() + point.y(), horizontal, vertical);
        } finally {
            hover.salts_inventory_compat$hoveredSlot(previous);
        }
    }
}
