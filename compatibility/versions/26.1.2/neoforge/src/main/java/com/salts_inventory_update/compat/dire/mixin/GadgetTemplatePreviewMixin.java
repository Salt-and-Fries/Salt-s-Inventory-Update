package com.salts_inventory_update.compat.dire.mixin;

import com.direwolf20.buildinggadgets2.util.GadgetNBT;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import java.util.ArrayList;
import java.util.UUID;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.direwolf20.buildinggadgets2.client.screen.TemplateManagerGUI", remap = false)
abstract class GadgetTemplatePreviewMixin {
    @Shadow public static UUID copyPasteUUIDCache;

    // The publisher retains the previous shape while a template is absent or
    // loading. Keep its own backdrop but only submit the active slot's revision.
    @ModifyExpressionValue(method = "submit3DPreview", at = @At(value = "FIELD", ordinal = 0,
            target = "Lcom/direwolf20/buildinggadgets2/client/screen/TemplateManagerGUI;statePosCache:Ljava/util/ArrayList;"))
    private ArrayList<?> siu$matchingShape(ArrayList<?> shape) {
        if (shape == null || DesktopNativeRenderTarget.current().isEmpty()) return shape;
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        var stack = menu.getSlot(1).getItem();
        return !stack.isEmpty() && GadgetNBT.hasCopyUUID(stack) && GadgetNBT.getCopyUUID(stack).equals(copyPasteUUIDCache)
                ? shape : null;
    }
}
