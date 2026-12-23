package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.DimPanel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

@Pseudo
@Mixin(targets = {"edivad.dimstorage.menu.DimChestMenu", "edivad.dimstorage.menu.DimTankMenu",
        "edivad.dimstorage.container.ContainerDimChest", "edivad.dimstorage.container.ContainerDimTank"}, remap = false)
abstract class DimPanelMenuMixin implements DimPanel {
    @Unique private int siu$drawerWidth = -1;
    @Override public int siu$settingsWidth() { return siu$drawerWidth; }
    @Override public void siu$settingsWidth(int width) { siu$drawerWidth = width; }
}
