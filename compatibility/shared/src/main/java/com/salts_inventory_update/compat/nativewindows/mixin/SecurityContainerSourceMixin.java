package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import com.salts_inventory_update.compat.nativewindows.ForeignMenuAccess;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** The authoritative item is nested in the backing Inventory. The desktop
 * mirrors its slot to the client, whose menu may hold a reconstructed copy. */
@Pseudo
@Mixin(targets = {
        "net.geforcemods.securitycraft.inventory.KeycardHolderMenu",
        "net.geforcemods.securitycraft.inventory.BriefcaseMenu",
        "net.geforcemods.securitycraft.inventory.DisguiseModuleMenu"
}, remap = false)
abstract class SecurityContainerSourceMixin implements DesktopNativeItemSource {
    @Override public ItemStack desktopSourceItem(ServerPlayer owner) {
        var container = ((AbstractContainerMenu) (Object) this).getSlot(0).container;
        return (ItemStack) ForeignMenuAccess.invoke(container, container.getClass().getName()
                .equals("net.geforcemods.securitycraft.inventory.ModuleItemContainer") ? "getModule" : "getContainerStack");
    }
}
