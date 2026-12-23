package com.salts_inventory_update.compat.ae2.mixin;

import appeng.core.network.ServerboundPacket;
import appeng.core.network.serverbound.FillCraftingGridFromRecipePacket;
import appeng.core.network.serverbound.InventoryActionPacket;
import appeng.menu.AEBaseMenu;
import com.salts_inventory_update.compat.ae2.menu.MenuPacketScope;
import com.salts_inventory_update.compat.recipebrowser.NativeRecipeMenu;
import com.salts_inventory_update.compat.ae2.nativeview.RequesterDesktop;
import com.salts_inventory_update.compat.ae2.menu.AdvancedAePackets;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.PacketDistributor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Only direct menu packets from the current desktop widget scope are intercepted. */
@Mixin(value=PacketDistributor.class,remap=false)
public abstract class AddonClientPacketsMixin {
    @Inject(method="sendToServer",at=@At("HEAD"),cancellable=true,remap=false)
    private static void salts$addonAction(CustomPacketPayload packet, CustomPacketPayload[] additional, CallbackInfo ci) {
        if (additional.length != 0) return;
        if (MenuPacketScope.current() instanceof AEBaseMenu menu && menu instanceof NativeRecipeMenu
                && menu.desktopSyncId() != null
                && (packet instanceof FillCraftingGridFromRecipePacket || packet instanceof InventoryActionPacket)) {
            // CraftingHelper and EncodingHelper bypass AEBaseMenu.sendPacketToServer.
            menu.sendPacketToServer((ServerboundPacket) packet);
            ci.cancel();
        } else if (RequesterDesktop.routePacket(packet) || AdvancedAePackets.routeAction(packet)
                || com.salts_inventory_update.compat.ae2.nativeview.CardCurioPackets.route(packet)
                || com.salts_inventory_update.compat.ae2.nativeview.FlowAnalytics.routeConfig(packet)
                || com.salts_inventory_update.compat.ae2.nativeview.AEWindow.routeTerminalChoice(packet)) {
            ci.cancel();
        }
    }
}
