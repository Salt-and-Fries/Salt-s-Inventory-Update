package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRegion;
import com.salts_inventory_update.api.client.desktop.DesktopNativeWidgetInput;
import java.util.Objects;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** Preserve the publisher's Ctrl-click gesture without relying on a stale hovered slot. */
@Pseudo
@Mixin(targets = "net.silentchaos512.gear.item.blueprint.book.BlueprintBookContainerScreen", remap = false)
abstract class SilentBlueprintInput implements DesktopNativeWidgetInput {
    @Shadow(remap = false) private int selected;

    @Override public boolean desktopWidgetPressed(DesktopNativeContext<?, ?> context, double x, double y, int button) {
        if (!(context instanceof DesktopInputContext<?, ?> input) || !input.ctrlDown()
                || !(context.model() instanceof AbstractContainerMenu menu)) return false;
        var point = context.nativeSourceAt(x, y).orElse(null);
        if (point == null) return false;
        for (var cell : context.nativeView().slots()) {
            if (cell.player() || !cell.active() || !DesktopNativeRegion.contains(cell.bounds(), point.x(), point.y()))
                continue;
            int index = cell.menuSlotId();
            if (!menu.getSlot(index).hasItem()) return false;
            var id = Objects.requireNonNull(BuiltInRegistries.MENU.getKey(menu.getType())).withPath("desktop_select_blueprint");
            if (input.sendPayload(id, new byte[]{(byte) index})) {
                selected = index;
                context.minecraft().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            }
            return true;
        }
        return false;
    }
}
