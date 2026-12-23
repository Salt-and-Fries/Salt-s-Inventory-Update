package com.salts_inventory_update.compat.ae2.mixin;

import com.salts_inventory_update.compat.ae2.menu.ArcaneScanner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "com.traverse.appliedthaumaturge.menu.ArcaneTermMenu", remap = false)
public abstract class ArcaneTermMenuMixin implements ArcaneScanner {
    @Shadow public abstract void scanStoredItem(long serial);
}
