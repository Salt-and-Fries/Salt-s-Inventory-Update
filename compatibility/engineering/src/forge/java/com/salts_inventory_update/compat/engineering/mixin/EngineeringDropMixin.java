package com.salts_inventory_update.compat.engineering.mixin;

import blusunrize.immersiveengineering.client.gui.IEContainerScreen;
import blusunrize.immersiveengineering.common.network.MessageSetGhostSlots;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativePayload;
import com.salts_inventory_update.compat.engineering.EngineeringMenus;
import com.salts_inventory_update.compat.engineering.EngineeringWire;
import net.minecraftforge.network.simple.SimpleChannel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Keep a drag bound to the exact ghost handler's owner, even across focus changes. */
@Pseudo
@Mixin(targets = "blusunrize.immersiveengineering.common.util.compat.jei.IEGhostItemHandler$GhostSlotTarget", remap = false)
abstract class EngineeringDropMixin {
    @Shadow @Final private IEContainerScreen<?> gui;

    @WrapOperation(method = "accept(Lnet/minecraft/world/item/ItemStack;)V", at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/network/simple/SimpleChannel;sendToServer(Ljava/lang/Object;)V"))
    private void siu$drop(SimpleChannel channel, Object message, Operation<Void> original) {
        if (!(message instanceof MessageSetGhostSlots ghost) || DesktopClientApi.routeNativePayload(gui,
                EngineeringMenus.GHOST, EngineeringWire.samples(ghost)) == DesktopNativePayload.UNHOSTED)
            original.call(channel, message);
    }
}
