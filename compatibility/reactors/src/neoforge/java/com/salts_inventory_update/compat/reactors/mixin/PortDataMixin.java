package com.salts_inventory_update.compat.reactors.mixin;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.reactors.ExtremeWindows;
import com.salts_inventory_update.compat.reactors.SyncOwner;
import it.zerono.mods.zerocore.lib.item.inventory.container.data.sync.ContainerDataHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Keep ZeroCore's own decoder and container ID check. Only replace its
 * assumption that the recipient is the player's single open vanilla menu. */
@Pseudo
@Mixin(targets = "it.zerono.mods.zerocore.lib.item.inventory.container.data.sync.ContainerDataHandler$ContainerSyncPacket",
        remap = false)
abstract class PortDataMixin {
    @ModifyVariable(method = "handlePacket", at = @At("STORE"), ordinal = 0)
    private ContainerDataHandler siu$owner(ContainerDataHandler original) {
        if (!DesktopEnvironment.isModLoaded("bigreactors")) return original;
        var menu = ExtremeWindows.find(SyncOwner.id(this));
        return menu == null ? original : menu.getContainerDataHandler();
    }
}
