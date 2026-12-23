package com.salts_inventory_update.compat.neural.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRegion;
import com.salts_inventory_update.api.client.desktop.DesktopNativeWidgetInput;
import dev.shadowsoffire.hostilenetworks.gui.DataCenterFabConfigScreen;
import dev.shadowsoffire.hostilenetworks.gui.DataCenterScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** The original right click opens a local editor before the model slot can
 * take an item. Keep the owning data center as its only menu. */
@Pseudo
@Mixin(targets = "dev.shadowsoffire.hostilenetworks.gui.DataCenterScreen", remap = false)
abstract class DataCenterScreenMixin implements DesktopNativeWidgetInput {
    @Override public boolean desktopWidgetPressed(DesktopNativeContext<?, ?> context, double x, double y, int button) {
        if (button != 1 || !context.inventoryAvailable()) return false;
        var menu = ((DataCenterScreen) (Object) this).getMenu();
        if (menu != context.model()) return false;
        var point = context.nativeSourceAt(x, y).orElse(null);
        if (point == null) return false;
        for (var slot : context.nativeView().slots()) {
            int index = slot.menuSlotId();
            if (index < 0 || index >= 25 || !slot.active()
                    || !DesktopNativeRegion.contains(slot.bounds(), point.x(), point.y())) continue;
            if (!menu.getModelHolder(index).isBound()) return false;
            var mc = Minecraft.getInstance();
            mc.setScreen(new DataCenterFabConfigScreen(menu, index));
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            return true;
        }
        return false;
    }
}
