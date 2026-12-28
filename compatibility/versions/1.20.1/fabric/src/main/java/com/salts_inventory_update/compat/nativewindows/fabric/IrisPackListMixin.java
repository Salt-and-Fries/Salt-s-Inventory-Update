package com.salts_inventory_update.compat.nativewindows.fabric;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSelectionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Iris Search 1.9 uses setY/setHeight, which the 1.20.1 list doesn't have. */
@Pseudo
@Mixin(targets = "net.irisshaders.iris.gui.element.ShaderPackSelectionList", remap = false, priority = 900)
@SuppressWarnings("rawtypes") // Entry is protected in 1.20.1. The header is independent of the entry type.
abstract class IrisPackListMixin extends AbstractSelectionList {
    protected IrisPackListMixin(Minecraft mc, int width, int height, int top, int bottom, int row) {
        super(mc, width, height, top, bottom, row);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void siu$reserveSearchRow(CallbackInfo ci) {
        // The constructor has just enumerated the packs. Keep the publisher's
        // threshold and original bottom edge. Scrolling and hit testing use y0.
        try {
            if ((boolean) getClass().getMethod("irisSearch$shouldShowSearchBar").invoke(this)) {
                y0 += (int) getClass().getMethod("irisSearch$getReservedHeaderHeight").invoke(this);
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the Iris Search header bounds", failure);
        }
    }
}
