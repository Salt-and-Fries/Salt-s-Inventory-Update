package com.salts_inventory_update.compat.nativewindows.mixin;

import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 7.0.89 bakes asynchronously. Publish renderables on the client thread and
 * release a completed scene even when the upgrade menu replaced its preview. */
@Pseudo
@Mixin(targets = "dev.compactmods.machines.client.room.MachineRoomScreen", remap = false)
abstract class CompactRoomPreviewMixin extends Screen {
    @Shadow private boolean isLoadingRoomPreview;
    @Unique private AutoCloseable siu$scene;

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true, require = 0)
    private void siu$waitForCamera(int key, int scan, int modifiers, CallbackInfoReturnable<Boolean> callback) {
        // The native camera is null until the asynchronous bake completes.
        if (isLoadingRoomPreview && (key == 82 || key >= 262 && key <= 265)) callback.setReturnValue(true);
    }

    protected CompactRoomPreviewMixin(Component title) { super(title); }

    @ModifyArg(method = "updateSceneRenderer", at = @At(value = "INVOKE", target =
            "Ljava/util/concurrent/CompletableFuture;thenAcceptAsync(Ljava/util/function/Consumer;)Ljava/util/concurrent/CompletableFuture;"),
            index = 0, require = 0)
    private Consumer<Object> siu$installOnClient(Consumer<Object> install) {
        var client = Minecraft.getInstance();
        return scene -> client.execute(() -> install.accept(scene));
    }

    @Inject(method = "updateScene", at = @At("HEAD"), cancellable = true)
    private void siu$ownScene(@Coerce Object scene, CallbackInfo callback) {
        // The block-data packet can install another scene directly. The
        // publisher closes the previous level when a new one takes its place.
        var resource = scene instanceof AutoCloseable owned ? owned : null;
        if (Minecraft.getInstance().screen != this) {
            if (resource != null) siu$release(resource);
            callback.cancel();
        } else siu$scene = resource;
    }

    @Inject(method = "onClose", at = @At("HEAD"), require = 0)
    private void siu$nativeClose(CallbackInfo callback) {
        // The native escape path closes currentLevel after super.onClose().
        siu$scene = null;
    }

    @Override public void removed() {
        super.removed();
        var scene = siu$scene;
        siu$scene = null;
        if (scene != null) siu$release(scene);
    }

    @Unique private static void siu$release(AutoCloseable scene) {
        try { scene.close(); }
        catch (Exception failure) { throw new IllegalStateException("Cannot release Compact Machines preview", failure); }
    }
}
