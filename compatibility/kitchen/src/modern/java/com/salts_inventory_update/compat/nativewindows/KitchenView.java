package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class KitchenView extends KitchenClient.Template {
    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
                                        Identifier channel, byte[] data) {
        receive(context, channel.toString(), data);
    }

    public static boolean scroll(AbstractContainerScreen<?> screen, double x, double y, double dx, double dy) {
        return screen.mouseScrolled(x, y, dx, dy);
    }

    public static boolean click(AbstractContainerScreen<?> screen, double x, double y, int button, boolean alt) {
        return screen.mouseClicked(new MouseButtonEvent(x, y, new MouseButtonInfo(button, alt ? com.mojang.blaze3d.platform.InputConstants.MOD_ALT : 0)), false);
    }
}
