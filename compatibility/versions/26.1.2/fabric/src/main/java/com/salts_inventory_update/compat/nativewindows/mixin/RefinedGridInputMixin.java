package com.salts_inventory_update.compat.nativewindows.mixin;

import com.refinedmods.refinedstorage.common.grid.AbstractGridContainerMenu;
import com.refinedmods.refinedstorage.common.support.stretching.AbstractStretchingScreen;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.compat.refined.RefinedLayout;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** RS 3 takes a drag source on press and extracts on release. Resolve both
 * against the actual event. Pinned rows stay fixed while storage scrolls. */
@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.common.grid.screen.AbstractGridScreen", remap = false)
abstract class RefinedGridInputMixin extends AbstractStretchingScreen<AbstractGridContainerMenu> {
    @Shadow private int currentGridSlotIndex;
    @Shadow private int currentPinSlotIndex;

    protected RefinedGridInputMixin(AbstractGridContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 0, 0);
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), remap = false)
    private void siu$press(MouseButtonEvent event, boolean twice, CallbackInfoReturnable<Boolean> ci) {
        siu$point(event.x(), event.y());
    }

    @Inject(method = "mouseReleased(Lnet/minecraft/client/input/MouseButtonEvent;)Z", at = @At("HEAD"), remap = false)
    private void siu$release(MouseButtonEvent event, CallbackInfoReturnable<Boolean> ci) {
        siu$point(event.x(), event.y());
    }

    @Inject(method = "mouseScrolled", at = @At("HEAD"), remap = false)
    private void siu$wheel(double x, double y, double sx, double sy, CallbackInfoReturnable<Boolean> ci) {
        siu$point(x, y);
    }

    @Unique
    private void siu$point(double x, double y) {
        if (DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) != menu) return;
        int column = (int) x - leftPos - 7;
        int localY = (int) y - topPos;
        int row = localY - TOP_HEIGHT;
        int pins = getTopOffset();
        int pin = row < pins ? RefinedLayout.gridCell(column, row) : -1;
        currentPinSlotIndex = pin < menu.getPins().size() ? pin : -1;
        currentGridSlotIndex = isInStretchedArea(localY)
                ? RefinedLayout.gridCell(column, row - pins + getScrollbarOffset()) : -1;
    }
}
