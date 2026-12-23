package com.salts_inventory_update.compat.dank;

import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.client.desktop.DesktopBuiltinAttachment;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.client.input.KeyEvent;
import com.salts_inventory_update.api.client.input.MouseButtonEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import tfar.dankstorage.client.DankKeybinds;
import tfar.dankstorage.client.StackSizeRenderer;
import tfar.dankstorage.utils.CommonUtils;

public final class DankVersion {
    static final ResourceLocation ID = ResourceLocation.tryParse("salts_inventory_compat:dankstorage/windows");

    private DankVersion() {}

    public static void paint(DesktopRenderContext<?, ?> context, ItemStack stack, int x, int y, int seed) {
        var graphics = context.nativeGraphics();
        var font = context.minecraft().font;
        graphics.renderItem(stack, x, y, seed);
        graphics.renderItemDecorations(font, stack, x, y, "");
        StackSizeRenderer.renderSizeLabel(graphics, font, x, y, CommonUtils.formatLargeNumber(stack.getCount()));
    }

    static final class View extends DankClient.Template {
        @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
                                            ResourceLocation channel, byte[] data) {
            if (DankWindows.GHOST_CHANNEL.equals(channel.toString())) receiveGhost(context, data);
        }

    }

    static final class Lock implements DesktopBuiltinAttachment {
        @Override public boolean inventoryKeyPressed(DesktopInputContext<AbstractContainerMenu, Void> context,
                                                     int slot, KeyEvent event) {
            return DankKeybinds.LOCK_SLOT.matches(event.key(), event.scancode()) && DankLock.toggle(context, slot);
        }

        @Override public boolean inventoryMousePressed(DesktopInputContext<AbstractContainerMenu, Void> context,
                                                       int slot, MouseButtonEvent event) {
            return DankKeybinds.LOCK_SLOT.matchesMouse(event.button()) && DankLock.toggle(context, slot);
        }
    }
}
