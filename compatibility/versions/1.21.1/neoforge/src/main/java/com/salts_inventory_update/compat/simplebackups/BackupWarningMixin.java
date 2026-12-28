package com.salts_inventory_update.compat.simplebackups;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Reserve a debug row instead of painting the pause warning over the version line. */
@Pseudo
@Mixin(targets = "de.melanx.simplebackups.client.ClientEventHandler", remap = false)
abstract class BackupWarningMixin {
    @Shadow private static boolean isPaused;
    @Shadow @Final private static MutableComponent COMPONENT;

    // 4.0.21 listens to DebugText. ATM10's 4.0.30 paints during RenderGuiEvent.Post,
    // including when F3 is closed. Both register this handler on the game event bus.
    @Unique
    @SubscribeEvent
    public void siu$backupDebugRow(CustomizeGuiOverlayEvent.DebugText event) {
        if (isPaused) event.getLeft().add(0, ChatFormatting.RED + COMPONENT.getString());
    }

    @Inject(method = "onRenderText", at = @At("HEAD"), cancellable = true)
    private void siu$useDebugRow(CallbackInfo callback) {
        if (isPaused && Minecraft.getInstance().getDebugOverlay().showDebugScreen()) callback.cancel();
    }
}
