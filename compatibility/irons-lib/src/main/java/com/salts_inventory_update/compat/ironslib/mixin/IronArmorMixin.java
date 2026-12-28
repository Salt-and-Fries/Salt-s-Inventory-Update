package com.salts_inventory_update.compat.ironslib.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotDecorations;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Iron draws the four empty armor sprites in the screen's slot pass. */
@Pseudo
@Mixin(targets = "io.redspace.ironslib.transmog.block.transmog_table.TransmogTableScreen", remap = false)
abstract class IronArmorMixin implements DesktopNativeSlotDecorations {
    @Override public boolean desktopDecorateEmptySlot(int index) {
        return index >= 36 && index < 40;
    }
}
