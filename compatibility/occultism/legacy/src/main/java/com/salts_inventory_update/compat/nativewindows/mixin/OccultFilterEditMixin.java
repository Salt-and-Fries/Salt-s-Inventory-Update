package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.compat.nativewindows.LegacySpiritFilters;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.klikli_dev.occultism.client.gui.spirit.SpiritTransporterGui", remap = false)
abstract class OccultFilterEditMixin {
    @Shadow(remap = false) protected String tagFilter;

    @Inject(method = "setTagFilterText", at = @At("HEAD"), remap = false)
    private void siu$edited(String text, CallbackInfo ci) {
        if (text == null || text.equals(tagFilter)) return;
        var screen = (AbstractContainerScreen<?>) (Object) this;
        var menu = screen.getMenu();
        if (DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu)
            DesktopClientApi.routeNativePayload(screen, LegacySpiritFilters.textChannel(), LegacySpiritFilters.textEdit(menu, text));
    }
}
