package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.nativewindows.CreateMenuHost;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Count an open toolbox or package port once per player, including detached menus. */
@Pseudo
@Mixin(targets = {
    "com.simibubi.create.foundation.blockEntity.behaviour.animatedContainer.AnimatedContainerBehaviour",
    "com.zurrtum.create.foundation.blockEntity.behaviour.animatedContainer.AnimatedContainerBehaviour"
}, remap = false)
public abstract class CreateOpenersMixin {
    @Shadow public int openCount;
    @Unique private Object salts$owner;

    @Inject(method = "<init>", at = @At("RETURN"), require = 1)
    private void salts$rememberOwner(@Coerce Object owner, Class<?> menuType, CallbackInfo ci) {
        salts$owner = owner;
    }

    // Preserve Create's radius, world, native-player checks, callbacks and sync.
    // Its loop handles the current menu itself. Only add a missing desktop owner.
    @WrapOperation(method = "updateOpenCount", require = 1, allow = 1,
            at = @At(value = "INVOKE", target = "Ljava/lang/Class;isInstance(Ljava/lang/Object;)Z"))
    private boolean salts$includeDetached(Class<?> type, Object current, Operation<Boolean> original,
                                         @Local Player player) {
        boolean matches = original.call(type, current);
        if (matches && current instanceof CreateMenuHost host && host.salts$createHolder() == salts$owner)
            return true;
        if (DesktopSessions.hasOpenSessionMatching(player, menu -> type.isInstance(menu)
                && menu instanceof CreateMenuHost host && host.salts$createHolder() == salts$owner))
            openCount++;
        return matches;
    }
}

