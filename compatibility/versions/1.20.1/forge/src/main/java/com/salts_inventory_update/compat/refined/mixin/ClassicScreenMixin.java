package com.salts_inventory_update.compat.refined.mixin;

import com.refinedmods.refinedstorage.screen.BaseScreen;
import com.salts_inventory_update.compat.refined.ClassicClient;
import com.salts_inventory_update.compat.refined.ClassicView;
import java.util.function.Consumer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.screen.BaseScreen", remap = false)
abstract class ClassicScreenMixin {
    @Inject(method = "runActions()V", at = @At("HEAD"), remap = false)
    private void siu$attach(CallbackInfo ci) {
        var screen = (BaseScreen<?>) (Object) this;
        if (screen.getMenu() instanceof ClassicView owner) owner.siu$classicScreen(screen);
    }

    // RS normally queues callbacks by screen class. Two open grids of the
    // same class must never claim one another's snapshots.
    @Inject(method = "executeLater(Ljava/lang/Class;Ljava/util/function/Consumer;)V",
            at = @At("HEAD"), cancellable = true, remap = false)
    private static <T> void siu$run(Class<T> type, Consumer<T> action, CallbackInfo ci) {
        if (ClassicClient.apply(type, action)) ci.cancel();
    }
}
