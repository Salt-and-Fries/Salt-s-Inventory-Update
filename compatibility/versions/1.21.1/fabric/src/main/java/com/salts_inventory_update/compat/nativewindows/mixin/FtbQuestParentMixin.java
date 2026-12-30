package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopWorkspace;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** FTB clears the screen before constructing the quest book. Keep the live
 * desktop as BaseScreen's normal Back destination for this sidebar action. */
@Pseudo
@Mixin(targets = "dev.ftb.mods.ftbquests.client.FTBQuestsClientEventHandler", remap = false)
abstract class FtbQuestParentMixin {
    @WrapWithCondition(method = "onCustomClick", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;setScreen(Lnet/minecraft/client/gui/screens/Screen;)V"),
            @At(value = "INVOKE", target = "Lnet/minecraft/class_310;method_1507(Lnet/minecraft/class_437;)V")
    }, require = 0)
    private boolean siu$keepDesktopParent(Minecraft minecraft, Screen next) {
        return next != null || !DesktopClientApi.currentWorkspace().map(DesktopWorkspace::isNativeScreenActive).orElse(false);
    }
}
