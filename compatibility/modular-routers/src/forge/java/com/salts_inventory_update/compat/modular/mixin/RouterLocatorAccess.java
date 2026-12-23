package com.salts_inventory_update.compat.modular.mixin;

import me.desht.modularrouters.util.MFLocator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "me.desht.modularrouters.util.MFLocator", remap = false)
public interface RouterLocatorAccess {
    @Accessor("itemType") MFLocator.ItemType siu$itemType();
}
