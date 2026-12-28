package com.salts_inventory_update.compat.simplebackups;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.MutableComponent;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Reserve a debug row instead of painting the pause warning over the version line. */
@Pseudo
@Mixin(targets = "de.melanx.simplebackups.client.ClientEventHandler", remap = false)
abstract class BackupWarningMixin {
    @Shadow private static boolean isPaused;
    @Shadow @Final private static MutableComponent COMPONENT;

    @Inject(method = "onRenderText", at = @At("HEAD"), cancellable = true)
    private void siu$backupDebugRow(CustomizeGuiOverlayEvent.DebugText event, CallbackInfo callback) {
        if (!isPaused) return;
        event.getLeft().add(0, ChatFormatting.RED + COMPONENT.getString());
        callback.cancel();
    }
}
