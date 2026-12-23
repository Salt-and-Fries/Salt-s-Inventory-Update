package com.salts_inventory_update.compat.draconic.mixin;

import com.salts_inventory_update.compat.draconic.DraconicExpansion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = {"com.brandon3055.draconicevolution.inventory.GrinderMenu",
        "com.brandon3055.draconicevolution.inventory.EnergyCoreMenu",
        "com.brandon3055.draconicevolution.inventory.ReactorMenu",
        "com.brandon3055.draconicevolution.inventory.EntityDetectorMenu"}, remap = false)
abstract class DraconicLayoutMixin implements DraconicExpansion.Layout {
    @Unique private boolean siu$expanded;

    @Override public boolean siu$expanded() { return siu$expanded; }
    @Override public void siu$expanded(boolean expanded) { siu$expanded = expanded; }
}
