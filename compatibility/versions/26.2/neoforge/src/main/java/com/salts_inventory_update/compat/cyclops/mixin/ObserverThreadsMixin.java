package com.salts_inventory_update.compat.cyclops.mixin;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Backport the 26.3 observer factory. Integrated servers reuse this pool between worlds. */
@Pseudo
@Mixin(targets = "org.cyclops.integrateddynamics.core.network.IngredientObserver", remap = false)
abstract class ObserverThreadsMixin {
    @Redirect(method = "<clinit>", at = @At(value = "INVOKE",
            target = "Ljava/util/concurrent/Executors;newFixedThreadPool(I)Ljava/util/concurrent/ExecutorService;"))
    private static ExecutorService siu$createObservers(int size) {
        return Executors.newFixedThreadPool(size, new ThreadFactoryBuilder()
                .setNameFormat("IntegratedDynamics Ingredient Observer #%d")
                .setDaemon(true).build());
    }
}
