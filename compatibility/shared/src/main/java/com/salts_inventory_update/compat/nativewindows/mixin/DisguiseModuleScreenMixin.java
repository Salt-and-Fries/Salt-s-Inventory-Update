package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.compat.nativewindows.DisguiseSelection;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ContainerListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A desktop teardown need not call Screen.onClose. Persist an edited disguise
 * while its exact source is still locked, using the publisher's own packet. */
@Pseudo
@Mixin(targets = "net.geforcemods.securitycraft.screen.DisguiseModuleScreen", remap = false)
abstract class DisguiseModuleScreenMixin {
    @Unique private boolean siu$savingDisguise;

    @Inject(method = {"init", "m_7856_"}, at = @At("HEAD"))
    private void siu$detachSelector(CallbackInfo ci) {
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        if (menu instanceof DisguiseSelection selection) selection.siu$observeDisguise(null, null);
    }

    @Inject(method = {"init", "m_7856_"}, at = @At("TAIL"))
    private void siu$observeSelector(CallbackInfo ci) {
        var view = (AbstractContainerScreen<?>) (Object) this;
        var menu = view.getMenu();
        // Forge initializes the screen before installing the session snapshot.
        // Only skip normal container screens here. Check the authenticated
        // owner at the actual save, after initialization has completed.
        var player = Minecraft.getInstance().player;
        if (!(menu instanceof DisguiseSelection selection) || player == null || player.containerMenu == menu) return;
        for (var child : view.children()) {
            if (child instanceof ContainerListener listener && child.getClass().getName()
                    .equals("net.geforcemods.securitycraft.screen.components.StateSelector")) {
                selection.siu$observeDisguise(listener, this::siu$saveDisguise);
                break;
            }
        }
    }

    @Unique private void siu$saveDisguise() {
        var view = (AbstractContainerScreen<?>) (Object) this;
        var menu = view.getMenu();
        if (siu$savingDisguise || DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) != menu) return;
        siu$savingDisguise = true;
        try {
            view.onClose();
        } finally {
            siu$savingDisguise = false;
        }
    }

    @WrapWithCondition(method = {"onClose", "m_7379_"}, at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;onClose()V"),
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;m_7379_()V")})
    private boolean siu$closeNormally(@Coerce Object screen) {
        return !siu$savingDisguise;
    }
}
