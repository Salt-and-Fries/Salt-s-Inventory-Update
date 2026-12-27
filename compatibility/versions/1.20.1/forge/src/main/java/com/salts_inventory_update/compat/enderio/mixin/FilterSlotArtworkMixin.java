package com.salts_inventory_update.compat.enderio.mixin;

import com.enderio.core.common.menu.FilterSlot;
import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotDecorations;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = {"com.enderio.base.client.gui.screen.FluidFilterScreen",
        "com.enderio.base.client.gui.screen.EntityFilterScreen"}, remap = false)
abstract class FilterSlotArtworkMixin implements DesktopNativeSlotDecorations {
    // Both menus store the sample on the held item. The actual inventory stack
    // stays empty, including when renderSlot draws water or a filled soul vial.
    @Override public boolean desktopDecorateEmptySlot(int id) {
        return ((AbstractContainerScreen<?>) (Object) this).getMenu().getSlot(id) instanceof FilterSlot<?>;
    }
}
