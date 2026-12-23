package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import com.salts_inventory_update.compat.nativewindows.ForeignMenuAccess;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** The server's WalletInventory owns the exact opened stack, even in the off hand. */
@Pseudo
@Mixin(targets = "earth.terrarium.tempad.common.menu.WalletMenu", remap = false)
abstract class WalletSourceMixin implements DesktopNativeItemSource {
    @Override public ItemStack desktopSourceItem(ServerPlayer owner) {
        var first = ((AbstractContainerMenu) (Object) this).getSlot(0);
        return (ItemStack) ForeignMenuAccess.invoke(ForeignMenuAccess.invoke(first, "getItemHandler"), "getStack");
    }
}
