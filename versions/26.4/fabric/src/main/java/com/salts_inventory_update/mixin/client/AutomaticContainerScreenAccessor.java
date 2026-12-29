package com.salts_inventory_update.mixin.client;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractContainerScreen.class)
public interface AutomaticContainerScreenAccessor {
    @Accessor("leftPos") int salts_inventory_update$nativeLeft();
    @Accessor("topPos") int salts_inventory_update$nativeTop();
    @Accessor("imageWidth") int salts_inventory_update$nativeWidth();
    @Accessor("imageHeight") int salts_inventory_update$nativeHeight();
    @Accessor("inventoryLabelY") int salts_inventory_update$nativeInventoryLabelY();
}
