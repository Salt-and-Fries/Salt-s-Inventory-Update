package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** CE 2.2.3 still supplies RGB white to the ARGB extractor for all six rows. */
@Pseudo
@Mixin(targets = "com.iafenvoy.iceandfire.screen.gui.DragonScreen", remap = false)
abstract class MythDragonLabelsMixin {
    @ModifyArg(method = "extractBackground", index = 4, require = 6, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)V"))
    private int siu$visibleStat(int color) {
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        return color == 0x00ffffff && DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu
                ? 0xffffffff : color;
    }
}
