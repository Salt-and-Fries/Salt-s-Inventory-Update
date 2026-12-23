package com.salts_inventory_update.compat.nativewindows.mixin;

import com.refinedmods.refinedstorage.common.Platform;
import com.refinedmods.refinedstorage.common.support.widget.CheckboxWidget;
import com.salts_inventory_update.api.client.desktop.DesktopNativeDialog;
import com.ultramega.cabletiers.common.advancedfilter.AdvancedFilterScreen;
import com.ultramega.cabletiers.common.packet.c2s.SetAdvancedFilterPacket;
import java.util.List;
import java.util.Optional;
import com.ultramega.cabletiers.common.support.AbstractAdvancedFilterScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The reply creates this local, untyped editor using Minecraft.screen.
 * While hosted, that is the desktop. Use the exact requesting parent so
 * confirmation, cancellation and Shift-clear stay in the same session. */
@Pseudo
@Mixin(targets = "com.ultramega.cabletiers.common.advancedfilter.AdvancedFilterScreen", remap = false)
abstract class RefinedAdvancedFilterMixin implements DesktopNativeDialog {
    @Shadow(remap = false) @Mutable @Final private Screen parent;

    @Shadow(remap = false) @Final private int slotIndex;
    @Shadow(remap = false) @Final private List<CheckboxWidget> advancedTagCheckboxes;
    @Unique private boolean siu$hosted;

    @Override public Screen desktopNativeParent(Screen inputOwner) {
        if (inputOwner instanceof AbstractAdvancedFilterScreen<?> && parent == Minecraft.getInstance().screen) {
            parent = inputOwner;
            siu$hosted = true;
        }
        return parent;
    }

    // Cable Tiers returns to its parent before sending the selection. Do
    // those two operations in the opposite order while the session is live.
    @Inject(method = "tryConfirmAndCloseToParent", at = @At("HEAD"), cancellable = true, remap = false)
    private void siu$commit(CallbackInfoReturnable<Boolean> result) {
        if (!siu$hosted) return;
        var mc = Minecraft.getInstance();
        if (mc.screen == (Object) this && mc.player != null
                && parent instanceof AbstractAdvancedFilterScreen<?> owner
                && owner.getMenu() == mc.player.containerMenu) {
            var tags = ((AdvancedFilterScreen) (Object) this).getMenu().getAdvancedTags();
            var selected = java.util.stream.IntStream.range(0, advancedTagCheckboxes.size())
                    .filter(i -> advancedTagCheckboxes.get(i).isSelected()).findFirst();
            Platform.INSTANCE.sendPacketToServer(new SetAdvancedFilterPacket(slotIndex,
                    selected.isPresent() ? Optional.of(tags.get(selected.getAsInt()).getTag()) : Optional.empty()));
            mc.setScreen(parent);
        }
        result.setReturnValue(true);
    }
}
