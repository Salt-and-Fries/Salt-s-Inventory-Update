package com.salts_inventory_update.compat.sophisticated.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.DesktopBuiltinAttachment;
import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.client.input.KeyEvent;
import com.salts_inventory_update.api.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.AbstractContainerMenu;

record BackpackKeys(BackpackShortcuts shortcuts)
        implements DesktopBuiltinAttachment {
    @Override
    public boolean inventoryKeyPressed(DesktopInputContext<AbstractContainerMenu, Void> context, int slotId, KeyEvent event) {
        return shortcuts.handle(context, slotId, key(event));
    }

    @Override
    public boolean inventoryMousePressed(DesktopInputContext<AbstractContainerMenu, Void> context, int slotId, MouseButtonEvent event) {
        return shortcuts.handle(context, slotId, InputConstants.Type.MOUSE.getOrCreate(event.button()));
    }

    static InputConstants.Key key(KeyEvent event) {
        return InputConstants.getKey(event.key(), event.scancode());
    }
}
