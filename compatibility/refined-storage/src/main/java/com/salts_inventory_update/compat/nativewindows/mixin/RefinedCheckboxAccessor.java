package com.salts_inventory_update.compat.nativewindows.mixin;

import com.refinedmods.refinedstorage.common.support.widget.TextMarquee;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.common.support.widget.CheckboxWidget", remap = false)
public interface RefinedCheckboxAccessor {
    @Mutable
    @Accessor("marquee")
    void siu$setMarquee(TextMarquee marquee);
}
