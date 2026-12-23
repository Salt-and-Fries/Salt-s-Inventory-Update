package com.salts_inventory_update.compat.refined.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeDialog;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = {"com.refinedmods.refinedstorage.screen.grid.CraftingPreviewScreen",
        "com.refinedmods.refinedstorage.screen.grid.AlternativesScreen"}, remap = false)
abstract class ClassicPreviewMixin implements DesktopNativeDialog {
    @Shadow(remap = false) @Final private Screen parent;
    @Override public Screen desktopNativeParent() { return parent; }
}
