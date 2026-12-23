package com.salts_inventory_update.compat.nativewindows.mixin;

import com.ultramega.cabletiers.common.CableTiers;
import com.ultramega.cabletiers.common.registry.Menus;
import net.minecraft.world.inventory.MenuType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Cable Tiers 0.7.1 and 1.0.3 pass the destructor type only in the client
 * constructor. Match the server and registered factory before SIU resolves
 * the screen. A release that corrects this lookup needs no intervention. */
@Pseudo
@Mixin(targets = "com.ultramega.cabletiers.common.storage.diskinterface.TieredDiskInterfaceContainerMenu", remap = false)
abstract class RefinedDiskInterfaceMixin {
    // The server constructor precedes the client constructor in both JARs.
    // A descriptorless selector without '*' resolves only the first overload.
    @Redirect(method = "<init>*", at = @At(value = "INVOKE",
            target = "Lcom/ultramega/cabletiers/common/registry/Menus;getTieredDestructors", remap = false),
            require = 0, allow = 1, remap = false)
    private static MenuType<?> siu$diskType(Menus menus, CableTiers tier) {
        return menus.getTieredDiskInterfaces(tier);
    }
}
