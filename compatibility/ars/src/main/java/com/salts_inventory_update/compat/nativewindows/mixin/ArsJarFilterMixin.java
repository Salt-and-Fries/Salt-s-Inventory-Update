package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativePayload;
import com.salts_inventory_update.compat.nativewindows.ArsJar;
import com.salts_inventory_update.compat.nativewindows.LegacySpiritFilters;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {
    "com.mystchonky.arsocultas.common.mob_jar.SpiritScreenWrapper$1",
    "com.mystchonky.arsocultas.content.spirit_jar.SpiritScreenWrapper$1"
}, remap = false)
abstract class ArsJarFilterMixin {
    // The wrapper normally sends one packet by entity id and a second by block
    // position. A hosted screen needs only the authenticated session action.
    @Inject(method = "setIsBlacklist", at = @At("HEAD"), cancellable = true, require = 1)
    private void siu$jarFilter(boolean blacklist, CallbackInfo callback) {
        var screen = (AbstractContainerScreen<?>) (Object) this;
        var menu = screen.getMenu();
        if (DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) != menu) return;
        var result = DesktopClientApi.routeNativePayload(screen, LegacySpiritFilters.modeChannel(),
                LegacySpiritFilters.jarMode(menu, blacklist));
        if (result == DesktopNativePayload.QUEUED) ArsJar.mirrorMode(menu, blacklist);
        callback.cancel();
    }
}
