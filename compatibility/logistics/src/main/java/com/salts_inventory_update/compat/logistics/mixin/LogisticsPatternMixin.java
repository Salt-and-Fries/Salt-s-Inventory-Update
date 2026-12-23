package com.salts_inventory_update.compat.logistics.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.compat.logistics.LogisticsWindows;
import me.almana.logisticsnetworks.client.screen.PatternSetterScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Upstream centres its transient feedback across the inventory caption. */
@Pseudo
@Mixin(targets = "me.almana.logisticsnetworks.client.screen.PatternSetterScreen", remap = false)
abstract class LogisticsPatternMixin {
    @ModifyConstant(method = {"renderBg", "m_7286_"}, constant = @Constant(intValue = 70),
            require = 1, allow = 1, remap = false)
    private int siu$feedbackTop(int vanilla) {
        var menu = ((PatternSetterScreen) (Object) this).getMenu();
        return DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu
                ? LogisticsWindows.PATTERN_FEEDBACK_Y : vanilla;
    }
}
