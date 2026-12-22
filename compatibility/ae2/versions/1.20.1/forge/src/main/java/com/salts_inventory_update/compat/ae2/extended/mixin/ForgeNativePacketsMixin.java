package com.salts_inventory_update.compat.ae2.extended.mixin;

import appeng.core.sync.BasePacket;
import appeng.core.sync.packets.InventoryActionPacket;
import appeng.menu.AEBaseMenu;
import appeng.menu.me.items.PatternEncodingTermMenu;
import com.salts_inventory_update.compat.ae2.menu.MenuPacketScope;
import com.salts_inventory_update.compat.ae2.nativeview.ExtendedAePackets;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
// Forge15 uses this concrete class; its optional config is excluded from Fabric.
@Mixin(targets="appeng.core.sync.network.NetworkHandler",remap=false)
public abstract class ForgeNativePacketsMixin {
    @Inject(method = "sendToServer", at = @At("HEAD"), cancellable = true, remap = false)
    private void siu$native(BasePacket packet, CallbackInfo ci) {
        if (!(MenuPacketScope.current() instanceof AEBaseMenu menu) || menu.desktopSyncId() == null) return;
        // ExpandedAE's processing-pattern rename sends SET_FILTER from the
        // encoder subview through AE2's global network handler.
        if (menu instanceof PatternEncodingTermMenu && packet instanceof InventoryActionPacket
                || ExtendedAePackets.supports(menu) || menu.getClass().getName().startsWith("com.almostreliable.merequester.")) {
            menu.sendPacketToServer(packet);
            ci.cancel();
        }
    }
}
