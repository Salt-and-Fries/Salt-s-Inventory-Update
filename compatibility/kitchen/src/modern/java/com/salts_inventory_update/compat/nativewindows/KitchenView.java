package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import net.blay09.mods.cookingforblockheads.client.gui.screen.KitchenScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class KitchenView extends KitchenClient.Template {
    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
                                        Identifier channel, byte[] data) {
        receive(context, channel.toString(), data);
    }

    public static boolean click(KitchenScreen screen, double x, double y, int button, boolean alt) {
        return screen.mouseClicked(new MouseButtonEvent(x, y, new MouseButtonInfo(button, alt ? com.mojang.blaze3d.platform.InputConstants.MOD_ALT : 0)), false);
    }
}
