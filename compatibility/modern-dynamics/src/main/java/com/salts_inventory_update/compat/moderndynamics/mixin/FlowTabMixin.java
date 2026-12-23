package com.salts_inventory_update.compat.moderndynamics.mixin;

import com.salts_inventory_update.compat.nativewindows.FlowMenus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = "dev.technici4n.moderndynamics.gui.menu.AttachedIoMenu", remap = false)
abstract class FlowTabMixin implements FlowMenus.Tab {
    @Unique private int siu$tabWidth = 22;
    @Unique private int siu$tabHeight = 22;

    @Override public int siu$width() { return siu$tabWidth; }
    @Override public int siu$height() { return siu$tabHeight; }
    @Override public void siu$size(int width, int height) {
        siu$tabWidth = width;
        siu$tabHeight = height;
    }
}
