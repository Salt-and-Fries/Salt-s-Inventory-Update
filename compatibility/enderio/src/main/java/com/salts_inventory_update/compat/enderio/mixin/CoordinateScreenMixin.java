package com.salts_inventory_update.compat.enderio.mixin;

import com.salts_inventory_update.compat.enderio.EnderClient;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.enderio.enderio.client.content.tools.CoordinateMenuScreen", remap = false)
abstract class CoordinateScreenMixin {
    /** Setting the initial value calls the responder outside any input scope.
     * Keep the local edit through resize, and send only user changes. */
    @Inject(method = "onNameChanged", at = @At("HEAD"), cancellable = true)
    private void siu$nameChanged(String name, CallbackInfo callback) {
        if (((AbstractContainerScreen<?>) (Object) this).getMenu() instanceof EnderClient.HostedCoordinates menu) {
            if (menu.getName().equals(name)) callback.cancel();
            else menu.setName(name);
        }
    }
}
