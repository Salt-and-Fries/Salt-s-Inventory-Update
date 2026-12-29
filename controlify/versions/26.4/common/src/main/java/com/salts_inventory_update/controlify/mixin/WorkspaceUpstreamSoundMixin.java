package com.salts_inventory_update.controlify.mixin;

import com.salts_inventory_update.controlify.WorkspaceUiSounds;
import com.salts_inventory_update.controlify.input.WorkspaceContainerScreen;
import dev.isxander.controlify.impl.screenop.ScreenContextImpl;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Gives the companion one audio owner while its screen owns the input; all other screens retain upstream sounds. */
@Mixin(ScreenContextImpl.class)
public abstract class WorkspaceUpstreamSoundMixin {
    @Inject(method = "playClickSound", at = @At("HEAD"), cancellable = true, remap = false)
    private void saltsControlify$ownedClose(CallbackInfo callback) {
        if (Minecraft.getInstance().gui.screen() instanceof WorkspaceContainerScreen) callback.cancel();
    }

    @Inject(method = "playFocusChangeSound", at = @At("HEAD"), cancellable = true, remap = false)
    private void saltsControlify$ownedFocus(CallbackInfo callback) {
        if (Minecraft.getInstance().gui.screen() instanceof WorkspaceContainerScreen) {
            WorkspaceUiSounds.play(WorkspaceUiSounds.Action.NAVIGATE);
            callback.cancel();
        }
    }
}
