package com.salts_inventory_update.compat.ae2.mixin;

import appeng.client.gui.AEBaseScreen;
import com.salts_inventory_update.compat.ae2.nativeview.AEWindow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "com.ultramega.appliedflowanalytics.screen.FlowTerminalScreen", remap = false)
public abstract class FlowTerminalScreenMixin {
    @Redirect(method = "requestCurrentGenerationStats", at = @At(value = "FIELD",
            target = "Lnet/minecraft/world/entity/player/Player;containerMenu:Lnet/minecraft/world/inventory/AbstractContainerMenu;"),
            remap = false)
    private AbstractContainerMenu salts$flowOwner(Player player) {
        var menu = ((AEBaseScreen<?>) (Object) this).getMenu();
        return menu.getPlayer() == player && AEWindow.ownsPayloadScope(menu) ? menu : player.containerMenu;
    }
}
