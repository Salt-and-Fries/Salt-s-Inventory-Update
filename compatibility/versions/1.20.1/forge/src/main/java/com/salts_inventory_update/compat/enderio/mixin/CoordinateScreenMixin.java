package com.salts_inventory_update.compat.enderio.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.compat.enderio.ForgeCoordinates;
import java.nio.charset.StandardCharsets;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.enderio.base.client.gui.screen.CoordinateMenuScreen", remap = false)
abstract class CoordinateScreenMixin {
    @Inject(method = "onNameChanged", at = @At("HEAD"), cancellable = true)
    private void siu$rename(String name, CallbackInfo callback) {
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        if (DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) != menu) return;
        callback.cancel();
        var editor = (CoordinateAccess) menu;
        if (!name.equals(editor.siu$name()) && DesktopClientApi.currentNativeMenu() == menu
                && DesktopClientApi.sendNativePayload(menu.getClass(), ForgeCoordinates.RENAME,
                        () -> name.getBytes(StandardCharsets.UTF_8))) editor.siu$setName(name);
    }
}
