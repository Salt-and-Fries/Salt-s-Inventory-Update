package com.salts_inventory_update.mixin.client;

import com.salts_inventory_update.client.DesktopMenuScreens;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.world.inventory.MenuType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MenuScreens.class)
public abstract class MenuScreensAccessor {
    @Inject(method = "getConstructor", at = @At("HEAD"), cancellable = true)
    private static void salts$desktop(MenuType<?> type, CallbackInfoReturnable<MenuScreens.ScreenConstructor<?, ?>> result) {
        var replacement = DesktopMenuScreens.overrides.get(type);
        if (replacement != null) result.setReturnValue(replacement);
    }
}
