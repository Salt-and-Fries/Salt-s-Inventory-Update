package com.salts_inventory_update.compat.nativewindows.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeWidgetInput;
import com.salts_inventory_update.compat.nativewindows.FarmMenus;
import com.salts_inventory_update.compat.nativewindows.FarmWindows.Ghosts;
import com.salts_inventory_update.compat.nativewindows.KitchenClick;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** The publisher maps a visible listing to a server recipe, which can change
 * after search, category selection or scrolling. Never transfer a display stack. */
@Pseudo
@Mixin(targets = "net.blay09.mods.farmingforblockheads.client.gui.screen.MarketScreen", remap = false)
abstract class MarketScreenMixin implements DesktopNativeWidgetInput {
    @Override public boolean desktopWidgetPressed(DesktopNativeContext<?, ?> context, double x, double y, int button) {
        var point = context.nativeSourceAt(x, y).orElse(null);
        if (point == null || !(context instanceof DesktopInputContext<?, ?> input)) return false;
        if (button != InputConstants.MOUSE_BUTTON_LEFT && button != InputConstants.MOUSE_BUTTON_RIGHT) return false;
        var screen = (AbstractContainerScreen<?>) (Object) this;
        for (int i = 0; i < 14; i++) {
            var slot = screen.getMenu().getSlot(i);
            if (point.x() < slot.x - 1 || point.x() >= slot.x + 17
                    || point.y() < slot.y - 1 || point.y() >= slot.y + 17) continue;
            if (screen instanceof Ghosts ghosts) ghosts.siu$clearGhosts();
            if (!FarmMenus.listing(i)) return false;
            screen.setFocused(null);
            if (slot.hasItem())
                KitchenClick.listing(screen.getMenu(), context.minecraft().player, i, button, false, input.shiftDown());
            return true;
        }
        return false;
    }
}
