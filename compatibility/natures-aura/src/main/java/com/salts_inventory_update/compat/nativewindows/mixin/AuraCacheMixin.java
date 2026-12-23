package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.salts_inventory_update.api.client.desktop.DesktopHudView;
import com.salts_inventory_update.compat.nativewindows.AuraCachePlacement;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The first aura color read is inside the cache's own pushed pose in both
 * supported releases. Move its bar and text together, leaving all other
 * meters, shader colors, item checks and the provider's config untouched. */
@Pseudo
@Mixin(targets = "de.ellpeck.naturesaura.events.ClientEvents", remap = false)
abstract class AuraCacheMixin {
    @Inject(method = "onOverlayRender", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lde/ellpeck/naturesaura/api/aura/container/IAuraContainer;getAuraColor()I"),
            require = 1, remap = false)
    private void siu$cache(CallbackInfo ci, @Local PoseStack pose, @Local(index = 9) int x, @Local(index = 10) int y) {
        var mc = Minecraft.getInstance();
        if (!(mc.screen instanceof DesktopHudView view)) return;
        var layout = view.desktopHudLayout();
        if (layout == null) return;
        var moved = AuraCachePlacement.resolve(layout, mc.getWindow().getGuiScaledWidth(), x, y);
        if (moved != null) pose.translate(moved.x() - x, moved.y() - y, 0.0F);
    }
}
