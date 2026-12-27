package com.salts_inventory_update.compat.dire.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.compat.nativewindows.LaserWindows;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The tag renderer parses every saved string as a resource identifier.
 * Keep invalid input editable instead of saving a rule that crashes on draw.
 * The separate NBT editor accepts arbitrary keys and is deliberately excluded. */
@Pseudo
@Mixin(targets = "com.direwolf20.laserio.client.screens.FilterTagScreen", remap = false)
abstract class LaserIdentifierMixin {
    @Shadow(remap = false) private EditBox tagField;
    @Unique private String siu$rejected;

    // Read the normalized string just before the publisher's duplicate check.
    @Inject(method = {"keyPressed", "m_7933_"}, cancellable = true, at = @At(value = "INVOKE",
            target = "Ljava/util/List;contains(Ljava/lang/Object;)Z", ordinal = 0))
    private void siu$enterTag(CallbackInfoReturnable<Boolean> result, @Local String tag) {
        if (siu$rejectTag(tag)) result.setReturnValue(true);
    }

    // Add button on Forge 1.20.1, NeoForge 1.21.1 and 26.1.2 respectively.
    // Restrict to Button callbacks so the sample stack's tag iterator is unaffected.
    @Inject(method = {"lambda$init$4(Lnet/minecraft/client/gui/components/Button;)V",
            "lambda$init$2(Lnet/minecraft/client/gui/components/Button;)V",
            "lambda$init$1(Lnet/minecraft/client/gui/components/Button;)V"}, cancellable = true,
            at = @At(value = "INVOKE", target = "Ljava/util/List;contains(Ljava/lang/Object;)Z", ordinal = 0))
    private void siu$addTag(CallbackInfo ci, @Local String tag) {
        if (siu$rejectTag(tag)) ci.cancel();
    }

    @Unique private boolean siu$rejectTag(String tag) {
        if (LaserWindows.validTag(tag)) return false;
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        if (DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) != menu) return false;
        siu$rejected = tagField.getValue();
        tagField.setTextColor(0xffff6060);
        return true;
    }

    @Inject(method = {"render", "m_88315_", "extractRenderState"}, at = @At("HEAD"))
    private void siu$editingAgain(CallbackInfo ci) {
        if (siu$rejected != null && !siu$rejected.equals(tagField.getValue())) {
            tagField.setTextColor(0xffe0e0e0);
            siu$rejected = null;
        }
    }
}
