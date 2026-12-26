package com.salts_inventory_update.compat.nativewindows.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Both Create providers use MenuBase.contentHolder for the actual block identity. */
@Pseudo
@Mixin(targets = {"com.simibubi.create.foundation.gui.menu.MenuBase",
        "com.zurrtum.create.foundation.gui.menu.MenuBase"}, remap = false)
public interface CreateHolderMixin {
    @Accessor("contentHolder") Object salts$createHolder();
}

