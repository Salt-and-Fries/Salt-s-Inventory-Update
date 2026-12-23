package com.salts_inventory_update.compat.refined.mixin;

import com.refinedmods.refinedstorage.screen.BaseScreen;
import com.salts_inventory_update.compat.refined.ClassicView;
import java.util.IdentityHashMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.container.BaseContainerMenu", remap = false)
abstract class ClassicViewMixin implements ClassicView {
    @Unique private BaseScreen<?> siu$view;
    @Unique private IdentityHashMap<Object, Object> siu$parameters;

    @Override public Object siu$classicParameter(Object key) {
        return siu$parameters == null ? null : siu$parameters.get(key);
    }

    @Override public void siu$classicParameter(Object key, Object value) {
        if (siu$parameters == null) siu$parameters = new IdentityHashMap<>();
        siu$parameters.put(key, value);
    }

    @Override public BaseScreen<?> siu$classicScreen() { return siu$view; }
    @Override public void siu$classicScreen(BaseScreen<?> screen) { siu$view = screen; }
}
