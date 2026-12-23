package com.salts_inventory_update.compat.draconic.mixin;

import com.salts_inventory_update.compat.draconic.DraconicExpansion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = {"com.brandon3055.draconicevolution.client.gui.GrinderGui",
        "com.brandon3055.draconicevolution.client.gui.EntityDetectorGui"}, remap = false)
abstract class DraconicExpansionMixin implements DraconicExpansion {
    @Shadow(remap = false) private boolean largeView;
    @Override public boolean siu$expanded() { return largeView; }
}
