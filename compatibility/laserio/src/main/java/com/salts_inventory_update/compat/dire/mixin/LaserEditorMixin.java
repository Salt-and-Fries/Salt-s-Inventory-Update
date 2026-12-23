package com.salts_inventory_update.compat.dire.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTextInput;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Upstream writes card and filter settings from onClose. A desktop can lose the
 * server session without ever closing the native screen. Save while its actual
 * input frame still owns the menu, never from disposal, resize or invalidation.
 */
@Pseudo
@Mixin(targets = {
        "com.direwolf20.laserio.client.screens.CardItemScreen",
        "com.direwolf20.laserio.client.screens.CardEnergyScreen",
        "com.direwolf20.laserio.client.screens.CardRedstoneScreen",
        "com.direwolf20.laserio.client.screens.FilterBasicScreen",
        "com.direwolf20.laserio.client.screens.FilterCountScreen",
        "com.direwolf20.laserio.client.screens.FilterTagScreen",
        "com.direwolf20.laserio.client.screens.FilterNBTScreen"
}, remap = false)
abstract class LaserEditorMixin extends AbstractContainerScreen<AbstractContainerMenu> implements DesktopNativeTextInput {
    @Unique private boolean siu$committing;

    protected LaserEditorMixin(AbstractContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override public boolean desktopNativeTextInputFocused() {
        return getFocused() instanceof EditBox field && field.isFocused();
    }

    @Inject(method = {"mouseClicked", "m_6375_"}, at = @At("RETURN"))
    private void siu$afterControl(CallbackInfoReturnable<Boolean> result) {
        if (result.getReturnValueZ() && hoveredSlot == null) siu$commit();
    }

    // Tag and NBT editors append the validated tag on Enter before clearing their field.
    @Inject(method = {"keyPressed", "m_7933_"}, require = 0, at = @At(value = "INVOKE",
            target = "Ljava/util/List;add(Ljava/lang/Object;)Z", shift = At.Shift.AFTER))
    private void siu$afterTag(CallbackInfoReturnable<Boolean> result) {
        siu$commit();
    }

    @Unique private void siu$commit() {
        if (minecraft == null || minecraft.screen == this || siu$committing
                || DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) != menu) return;
        siu$committing = true;
        try {
            this.onClose();
        } finally {
            siu$committing = false;
        }
    }

    // Keep the publisher's encoders and per-card overrides, stopping only the
    // inherited vanilla close during a live commit. Vanilla GUI use is unchanged.
    @Inject(method = {"onClose", "m_7379_"}, cancellable = true, at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;onClose()V"),
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;m_7379_()V")
    })
    private void siu$keepEditorOpen(CallbackInfo callback) {
        if (siu$committing) callback.cancel();
    }
}
