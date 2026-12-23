package com.salts_inventory_update.compat.steves.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import vswe.stevescarts.containers.ContainerMinecart;
import vswe.stevescarts.network.packets.PacketGuiData;

/** The publisher sends module updates to a specific container ID. Let its
 * original handler check that ID and dispatch to the module's own field range. */
@Pseudo
@Mixin(targets = "vswe.stevescarts.network.packets.PacketGuiData", remap = false)
abstract class CartDataMixin {
    @Shadow @Final private int containerId;

    @ModifyExpressionValue(method = "handleClientSide", at = {
            @At(value = "FIELD", target = "Lnet/minecraft/world/entity/player/Player;containerMenu:Lnet/minecraft/world/inventory/AbstractContainerMenu;"),
            @At(value = "FIELD", target = "Lnet/minecraft/world/entity/player/Player;f_36096_:Lnet/minecraft/world/inventory/AbstractContainerMenu;")})
    private static AbstractContainerMenu siu$cart(AbstractContainerMenu ordinary,
            @Local(argsOnly = true) PacketGuiData update) {
        int id = ((CartDataMixin) (Object) update).containerId;
        if (ordinary.containerId == id) return ordinary;
        var type = NativeMenuSupport.type("stevescarts:minecart");
        var owner = type == null ? null : DesktopClientApi.findHostedMenu(id, type);
        return owner instanceof ContainerMinecart ? owner : ordinary;
    }
}
