package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.DisguiseSelection;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The selector notifies its menu on both sample changes and property edits.
 * ProjectorMenu overrides this no-op and already has its own update path. */
@Pseudo
@Mixin(targets = "net.geforcemods.securitycraft.inventory.StateSelectorAccessMenu", remap = false)
abstract class DisguiseSelectionMixin implements DisguiseSelection {
    @Unique private ContainerListener siu$selector;
    @Unique private Runnable siu$selectionChanged;

    @Override public void siu$observeDisguise(ContainerListener selector, Runnable changed) {
        if (siu$selector != null && siu$selector != selector)
            ((AbstractContainerMenu) (Object) this).removeSlotListener(siu$selector);
        siu$selector = selector;
        siu$selectionChanged = changed;
    }

    @Inject(method = "onStateChange", at = @At("RETURN"))
    private void siu$disguiseChanged(CallbackInfo ci) {
        if (siu$selectionChanged != null) siu$selectionChanged.run();
    }
}
