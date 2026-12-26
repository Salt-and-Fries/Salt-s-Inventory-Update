package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotDecorations;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** The Infuser draws recipe catalysts and unavailable-side crosses over these two guides. */
@Pseudo
@Mixin(targets = "quek.undergarden.client.gui.screen.inventory.InfuserScreen", remap = false)
public abstract class InfuserScreenMixin implements DesktopNativeSlotDecorations {
    @Override public boolean desktopDecorateEmptySlot(int menuSlotId) {
        return menuSlotId == 1 || menuSlotId == 2;
    }
}
