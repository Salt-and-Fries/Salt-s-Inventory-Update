package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.McJtyWindows;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = "mcjty.lib.container.GenericContainer", remap = false)
abstract class McJtyHintOwnerMixin implements McJtyWindows.HintOwner {
    @Unique private McJtyWindows.Hint siu$hint;

    @Override public void siu$hint(McJtyWindows.Hint hint) { siu$hint = hint; }
    @Override public McJtyWindows.Hint siu$hint() { return siu$hint; }
}
