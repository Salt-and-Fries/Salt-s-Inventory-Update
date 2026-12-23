package com.salts_inventory_update.compat.refined.mixin;

import com.refinedmods.refinedstorage.screen.BaseScreen;
import com.salts_inventory_update.compat.refined.ClassicView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.container.BaseContainerMenu", remap = false)
abstract class ClassicViewMixin implements ClassicView {
    @Unique private BaseScreen<?> siu$view;

    @Override public BaseScreen<?> siu$classicScreen() { return siu$view; }
    @Override public void siu$classicScreen(BaseScreen<?> screen) { siu$view = screen; }
}
