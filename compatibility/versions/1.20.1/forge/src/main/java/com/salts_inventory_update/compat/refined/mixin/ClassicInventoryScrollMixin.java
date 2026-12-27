package com.salts_inventory_update.compat.refined.mixin;

import com.refinedmods.refinedstorage.api.network.grid.GridType;
import com.refinedmods.refinedstorage.network.grid.GridItemInventoryScrollMessage;
import com.refinedmods.refinedstorage.screen.grid.GridScreen;
import com.salts_inventory_update.api.client.desktop.DesktopNativeInventoryScroll;
import com.salts_inventory_update.compat.refined.ClassicClient;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** RS 1.12.4 inlines this branch in GridScreen.mouseScrolled and uses the opposite direction to RS 2. */
@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.screen.grid.GridScreen", remap = false)
abstract class ClassicInventoryScrollMixin implements DesktopNativeInventoryScroll {
    @Shadow private boolean doSort;

    @Override public boolean desktopInventoryScrolled(Slot slot, double horizontal, double vertical, boolean shiftDown) {
        if (vertical == 0 || (!shiftDown && !Screen.hasControlDown())) return false;
        var grid = (GridScreen) (Object) this;
        int index = slot.getContainerSlot();
        if (grid.getGrid().getGridType() == GridType.FLUID || grid.getMenu().getDisabledSlotNumber() == index)
            return false;
        doSort = true;
        return ClassicClient.send(new GridItemInventoryScrollMessage(index, shiftDown, vertical > 0));
    }
}
