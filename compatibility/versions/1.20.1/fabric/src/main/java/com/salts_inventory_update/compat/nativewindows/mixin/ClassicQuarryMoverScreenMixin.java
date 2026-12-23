package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.compat.nativewindows.ClassicQuarryMenus;
import java.nio.charset.StandardCharsets;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.yogpc.qp.machines.mover.MoverScreen", remap = false)
abstract class ClassicQuarryMoverScreenMixin {
    @Inject(method = "moveEnchantment", at = @At("HEAD"), cancellable = true, require = 1, remap = false)
    private void siu$move(CallbackInfo ci) {
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        if (!(menu instanceof ClassicQuarryMenus.Mover mover)) return;
        var key = mover.getEnchantment().map(BuiltInRegistries.ENCHANTMENT::getKey).orElse(null);
        if (key != null && DesktopClientApi.sendNativePayload(menu.getClass(), ClassicQuarryMenus.TRANSFER,
                () -> key.toString().getBytes(StandardCharsets.UTF_8))) ci.cancel();
    }
}
