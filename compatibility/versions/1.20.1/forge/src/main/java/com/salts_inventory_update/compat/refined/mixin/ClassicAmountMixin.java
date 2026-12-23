package com.salts_inventory_update.compat.refined.mixin;

import com.refinedmods.refinedstorage.screen.BaseScreen;
import com.salts_inventory_update.api.client.desktop.DesktopNativeDialog;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.screen.AmountSpecifyingScreen", remap = false)
abstract class ClassicAmountMixin implements DesktopNativeDialog {
    @Shadow(remap = false) @Final private BaseScreen<?> parent;
    @Override public Screen desktopNativeParent(Screen inputOwner) { return parent; }
}
