package com.salts_inventory_update.compat.nativewindows;

import com.blakebr0.cucumber.config.ModConfigs;
import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.DesktopMouseFocus;
import net.minecraft.client.Minecraft;

public final class CucumberFocus {
    private CucumberFocus() {}

    public static void initializeClient() {
        // The NBT hint only exists when ItemStack has a tag, including an empty tag.
        DesktopMouseFocus.register((code, mouse, stack) -> !mouse
                && (code == InputConstants.KEY_LALT || code == InputConstants.KEY_RALT)
                && Minecraft.getInstance().options.advancedItemTooltips
                && ModConfigs.ENABLE_NBT_TOOLTIPS.get() && stack.getTag() != null);
    }
}
