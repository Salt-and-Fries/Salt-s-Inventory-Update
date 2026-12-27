package com.salts_inventory_update.compat.thaumaturge.mixin;

import com.leclowndu93150.thaumaturge.network.ClientboundThaumatoriumRecipesPayload;
import com.leclowndu93150.thaumaturge.registry.TTMenus;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.leclowndu93150.thaumaturge.client.screen.ThaumatoriumClientHandler", remap = false)
abstract class ThaumatoriumRecipesMixin {
    @ModifyExpressionValue(method = "lambda$handle$0", at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/player/LocalPlayer;containerMenu:Lnet/minecraft/world/inventory/AbstractContainerMenu;"),
            require = 1)
    private static AbstractContainerMenu siu$recipient(AbstractContainerMenu current,
            ClientboundThaumatoriumRecipesPayload packet) {
        if (current.containerId == packet.containerId()) return current;
        var owner = DesktopClientApi.findHostedMenu(packet.containerId(), TTMenus.THAUMATORIUM.get());
        return owner == null ? current : owner;
    }
}
