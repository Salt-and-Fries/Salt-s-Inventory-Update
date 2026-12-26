package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopWorkspaceWindow;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.aetherteam.aetherii.client.event.hooks.RenderHooks", remap = false)
abstract class AetherIIReturnMixin {
    // The Guidebook closes its menu, creates the vanilla inventory and THEN restores
    // the carried stack and sends OpenInventoryPacket. Leave that entire sequence intact.
    @Inject(method = "lambda$setupAccessoryButton$0", at = @At("RETURN"), require = 1)
    private static void siu$resumeInventory(Screen source, Button button, CallbackInfo ci) {
        var client = Minecraft.getInstance();
        var player = client.player;
        if (player == null || player.isCreative() || player.isSpectator()
                || client.screen == source || !(client.screen instanceof InventoryScreen)
                || player.containerMenu != player.inventoryMenu || !player.inventoryMenu.getCarried().isEmpty()
                || !DesktopClientApi.isDesktopAvailable() || !DesktopClientApi.canDispatchOptimisticMutationNow()) return;

        var workspace = DesktopClientApi.currentWorkspace().orElse(null);
        if (workspace == null || !workspace.carriedStack().isEmpty() || workspace.windows().stream()
                .noneMatch(w -> w.kind() == DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY)) return;
        client.setScreen(null);
        DesktopClientApi.openPlayerWorkspace();
    }
}
