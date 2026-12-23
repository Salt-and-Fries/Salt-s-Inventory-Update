package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** On ARGB renderers the publisher's RGB labels have zero opacity. */
@Pseudo
@Mixin(targets = {
        "net.silentchaos512.gear.block.charger.ChargerContainerScreen",
        "net.silentchaos512.gear.block.grader.GraderScreen"
}, remap = false)
abstract class SilentMachineTextMixin {
    @ModifyConstant(method = {"renderLabels", "extractLabels"},
            constant = {@Constant(intValue = 0x404040), @Constant(intValue = 0xffffff)}, require = 1)
    private int siu$visibleLabels(int color) {
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        return DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu
                ? 0xff000000 | color : color;
    }
}
