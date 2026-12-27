package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Modern Dynamics 0.9.6 reads the cursor during Shift-click, losing the selected fluid container. */
@Pseudo
@Mixin(targets = "dev.technici4n.moderndynamics.gui.menu.FluidAttachedIoMenu", remap = false)
abstract class FlowFluidSampleMixin {
    @ModifyExpressionValue(method = "trySetFilterOnShiftClick(I)Z", require = 0, allow = 1,
            at = @At(value = "INVOKE", target = "Ldev/technici4n/moderndynamics/gui/menu/FluidAttachedIoMenu;getCarried()Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack siu$shiftSource(ItemStack cursor, @Local(argsOnly = true) int index) {
        var menu = (AbstractContainerMenu) (Object) this;
        var source = menu.getSlot(index);
        return source.container instanceof Inventory inventory && inventory.player instanceof ServerPlayer owner
                && DesktopSessions.activeNetworkMenu(owner).orElse(null) == menu
                ? source.getItem() : cursor;
    }
}
