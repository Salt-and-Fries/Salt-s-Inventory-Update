package com.salts_inventory_update.compat.nativewindows;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.client.input.KeyEvent;
import net.blay09.mods.cookingforblockheads.menu.KitchenMenu;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class KitchenView extends KitchenClient.Template {
    // Backspace belongs to the screen. It edits a focused search field or follows recipe history.
    @Override public boolean keyPressed(DesktopInputContext<AbstractContainerMenu, Void> context, KeyEvent event) {
        return event.key() == InputConstants.KEY_BACKSPACE && context.model() instanceof KitchenMenu
                && context instanceof DesktopNativeContext<?, ?> owner
                && owner.runNativeAction(screen -> screen.keyPressed(event.key(), event.scancode(), event.modifiers()));
    }

    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
                                        ResourceLocation channel, byte[] data) {
        receive(context, channel.toString(), data);
    }
}
