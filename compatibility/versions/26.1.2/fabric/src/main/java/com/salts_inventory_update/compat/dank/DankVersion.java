package com.salts_inventory_update.compat.dank;

import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import tfar.dankstorage.client.DankKeybinds;
import tfar.dankstorage.client.StackSizeRenderer;
import tfar.dankstorage.menu.DankMenu;
import tfar.dankstorage.network.client.S2CSendGhostSlotPacket;
import tfar.dankstorage.utils.CommonUtils;

public final class DankVersion {
    static final Identifier ID = Identifier.fromNamespaceAndPath("salts_inventory_compat", "dankstorage/windows");

    private DankVersion() {}

    public static void paint(DesktopRenderContext<?, ?> context, ItemStack stack, int x, int y, int seed) {
        var graphics = context.nativeGraphics();
        var font = context.minecraft().font;
        graphics.item(stack, x, y, seed);
        graphics.itemDecorations(font, stack, x, y, "");
        StackSizeRenderer.renderSizeLabel(graphics, font, x, y, CommonUtils.formatLargeNumber(stack.getCount()));
    }

    static final class View extends DankClient.Template {
        @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
                                            Identifier channel, byte[] data) {
            if (S2CSendGhostSlotPacket.TYPE.id().equals(channel)) receiveGhost(context, data);
        }

        @Override public boolean keyPressed(DesktopInputContext<AbstractContainerMenu, Void> context, KeyEvent event) {
            if (!(context.model() instanceof DankMenu) || !(context instanceof DesktopNativeContext<?, ?> owner)
                    || !DankKeybinds.LOCK_SLOT.matches(event)) return false;
            var handled = new boolean[1];
            owner.runNativeAction(screen -> {
                if (screen.getFocused() instanceof EditBox field && field.isFocused()) return;
                handled[0] = screen.keyPressed(event);
            });
            return handled[0];
        }
    }
}
