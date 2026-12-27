package com.salts_inventory_update.compat.nativewindows.mixin;

import com.refinedmods.refinedstorage.common.grid.AbstractGridContainerMenu;
import com.refinedmods.refinedstorage.common.support.stretching.AbstractStretchingScreen;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.compat.refined.RefinedLayout;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** RS 2 extracts on press. The last rendered highlight can still be on a
 * different stack when the pointer moves and clicks in the same frame. */
@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.common.grid.screen.AbstractGridScreen", remap = false)
abstract class RefinedGridInputMixin extends AbstractStretchingScreen<AbstractGridContainerMenu> {
    @Shadow private int currentGridSlotIndex;

    protected RefinedGridInputMixin(AbstractGridContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Inject(method = {"mouseClicked(DDI)Z", "method_25402(DDI)Z"}, at = @At("HEAD"), remap = false)
    private void siu$click(double x, double y, int button, CallbackInfoReturnable<Boolean> ci) {
        siu$point(x, y);
    }

    @Inject(method = {"mouseScrolled(DDDD)Z", "method_25401(DDDD)Z"}, at = @At("HEAD"), remap = false)
    private void siu$wheel(double x, double y, double sx, double sy, CallbackInfoReturnable<Boolean> ci) {
        siu$point(x, y);
    }

    @Unique
    private void siu$point(double x, double y) {
        if (DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) != menu) return;
        int localY = (int) y - topPos;
        currentGridSlotIndex = isInStretchedArea(localY)
                ? RefinedLayout.gridCell((int) x - leftPos - 7, localY - TOP_HEIGHT + getScrollbarOffset()) : -1;
    }
}
