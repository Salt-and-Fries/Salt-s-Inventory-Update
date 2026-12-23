package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import com.salts_inventory_update.api.client.desktop.DesktopHudView;
import com.salts_inventory_update.compat.nativewindows.AuraCachePlacement;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Update only the cache coordinates before the first draw. Translating its
 * pushed pose would move later HUD layers as the native renderer does not
 * restore that pose after drawing this bar. */
@Pseudo
@Mixin(targets = "de.ellpeck.naturesaura.events.ClientEvents", remap = false)
abstract class AuraCacheMixin {
    @Inject(method = "onOverlayRender", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lde/ellpeck/naturesaura/api/aura/container/IAuraContainer;getAuraColor()I"),
            require = 1, remap = false)
    private void siu$cache(CallbackInfo ci, @Local(index = 9) LocalIntRef x, @Local(index = 10) LocalIntRef y) {
        var mc = Minecraft.getInstance();
        if (!(mc.screen instanceof DesktopHudView view)) return;
        var layout = view.desktopHudLayout();
        if (layout == null) return;
        var moved = AuraCachePlacement.resolve(layout, mc.getWindow().getGuiScaledWidth(), x.get(), y.get());
        if (moved != null) {
            x.set(moved.x());
            y.set(moved.y());
        }
    }
}
