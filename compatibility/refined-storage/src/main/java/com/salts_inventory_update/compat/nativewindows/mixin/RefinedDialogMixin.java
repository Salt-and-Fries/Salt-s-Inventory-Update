package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeDialog;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** Amount, priority, alternatives and crafting dialogs share a parent field.
 * The full-screen tree preview is a child of the crafting dialog itself. */
@Pseudo
@Mixin(targets = {"com.refinedmods.refinedstorage.common.support.amount.AbstractAmountScreen",
        "com.ultramega.stepcrafter.common.resourceconfiguration.ResourceConfigurationScreen",
        "com.refinedmods.refinedstorage.common.autocrafting.preview.FullscreenTreePreviewScreen",
        "com.refinedmods.refinedstorage.common.cape.TenthAnniversaryScreen"}, remap = false)
abstract class RefinedDialogMixin implements DesktopNativeDialog {
    @Shadow(remap = false) @Final private Screen parent;
    @Override public Screen desktopNativeParent(Screen inputOwner) { return parent; }
}
