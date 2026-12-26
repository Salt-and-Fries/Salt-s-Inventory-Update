package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotDecorations;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** The serving slot's empty bowl belongs behind the recipe book's container ghost. */
@Pseudo
@Mixin(targets = "vectorwing.farmersdelight.client.gui.CookingPotScreen", remap = false)
public abstract class CookingPotScreenMixin implements DesktopNativeSlotDecorations {
    @Override public boolean desktopDecorateEmptySlot(int menuSlotId) {
        return menuSlotId == 7;
    }
}
