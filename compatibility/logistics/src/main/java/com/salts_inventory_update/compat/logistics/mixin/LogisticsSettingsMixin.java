package com.salts_inventory_update.compat.logistics.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeModal;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.compat.logistics.LogisticsWindows;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Both stock theme pickers are centred over an inventory we detach. Centre
 * them over the remaining editor, including the original swatch hit tests. */
@Pseudo
@Mixin(targets = {"me.almana.logisticsnetworks.client.screen.NodeEditorScreen",
        "me.almana.logisticsnetworks.client.screen.ClipboardScreen"}, remap = false)
abstract class LogisticsSettingsMixin implements DesktopNativeModal {
    @Shadow(remap = false) private boolean tweaksOpen;

    @ModifyConstant(method = {"tweaksY", "renderTweaksPanel", "handleTweaksClick"},
            constant = @Constant(intValue = 74), require = 1, remap = false)
    private int siu$settingsTop(int vanilla) {
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        return DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu
                ? LogisticsWindows.SETTINGS.y() : vanilla;
    }

    @Override public DesktopWindowBounds desktopNativeModalBounds() {
        return tweaksOpen ? LogisticsWindows.SETTINGS : null;
    }
}
