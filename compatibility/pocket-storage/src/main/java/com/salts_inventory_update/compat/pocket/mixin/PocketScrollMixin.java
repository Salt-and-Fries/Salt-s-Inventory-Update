package com.salts_inventory_update.compat.pocket.mixin;

import com.salts_inventory_update.compat.pocket.PocketData;
import com.salts_inventory_update.compat.pocket.PocketWindow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = PocketData.ROOT + "gui.PSUGui", remap = false)
abstract class PocketScrollMixin implements PocketWindow.Scroll {
    @Shadow private int scroll;

    @Override public int siu$pocketScroll() { return scroll; }
}
