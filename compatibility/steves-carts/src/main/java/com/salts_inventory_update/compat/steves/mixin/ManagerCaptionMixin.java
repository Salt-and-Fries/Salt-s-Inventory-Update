package com.salts_inventory_update.compat.steves.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** The split title overlaps the top of both color pickers. Preserve those
 * complete buttons and only omit the two title strings in a desktop frame. */
@Pseudo
@Mixin(targets = {"vswe.stevescarts.client.guis.GuiLiquid", "vswe.stevescarts.client.guis.GuiCargo"}, remap = false)
abstract class ManagerCaptionMixin {
    @ModifyExpressionValue(method = {"render", "m_88315_"}, require = 2, at = {
            @At(value = "INVOKE", target = "Lvswe/stevescarts/client/guis/GuiLiquid;getManagerName()Ljava/lang/String;"),
            @At(value = "INVOKE", target = "Lvswe/stevescarts/client/guis/GuiCargo;getManagerName()Ljava/lang/String;"),
            @At(value = "INVOKE", ordinal = 0,
                    target = "Lvswe/stevescarts/helpers/Localization$GUI$MANAGER;translate([Ljava/lang/String;)Ljava/lang/String;")})
    private String siu$caption(String text) {
        return DesktopNativeRenderTarget.current().isPresent() ? "" : text;
    }
}
