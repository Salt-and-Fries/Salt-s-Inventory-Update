package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

/** CE 2.2.3 still supplies RGB white to the ARGB extractor for all six rows. */
@Pseudo
@Mixin(targets = "com.iafenvoy.iceandfire.screen.gui.DragonScreen", remap = false)
abstract class MythDragonLabelsMixin {
    // The native preview extended to y=84 and covered two lines of text.
    // Allow the wings to use the full width of the portrait, clear of armor.
    @ModifyArgs(method = "extractBackground", require = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/InventoryScreen;extractEntityInInventoryFollowsMouse("
                    + "Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIIIIFFFLnet/minecraft/world/entity/LivingEntity;)V"))
    private void siu$portrait(Args arguments) {
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        if (DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu) {
            int left = (int) arguments.get(1) - 64, top = (int) arguments.get(2) - 28;
            arguments.set(1, left + 26);
            arguments.set(2, top + 18);
            arguments.set(3, left + 150);
            arguments.set(4, top + 70);
            arguments.set(5, Math.max(1, Math.round((int) arguments.get(5) * 0.82f)));
            // Avoid aiming the model at the host's off-screen hover position.
            if ((float) arguments.get(7) < 0) {
                arguments.set(7, left + 88f);
                arguments.set(8, top + 44f);
            }
        }
    }

    @ModifyArg(method = "extractBackground", index = 4, require = 6, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)V"))
    private int siu$visibleStat(int color) {
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        return color == 0x00ffffff && DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu
                ? 0xffffffff : color;
    }
}
