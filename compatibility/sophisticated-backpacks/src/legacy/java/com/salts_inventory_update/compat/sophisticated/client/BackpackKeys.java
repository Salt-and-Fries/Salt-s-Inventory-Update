package com.salts_inventory_update.compat.sophisticated.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.DesktopBuiltinAttachment;
import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.client.input.KeyEvent;
import com.salts_inventory_update.api.client.input.MouseButtonEvent;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.world.inventory.AbstractContainerMenu;

record BackpackKeys(Predicate<InputConstants.Key> binding, BiConsumer<Integer, String> open)
        implements DesktopBuiltinAttachment {
    @Override
    public boolean inventoryKeyPressed(DesktopInputContext<AbstractContainerMenu, Void> context, int slotId, KeyEvent event) {
        return BackpackShortcuts.inventory(context, slotId, key(event), binding, open);
    }

    @Override
    public boolean inventoryMousePressed(DesktopInputContext<AbstractContainerMenu, Void> context, int slotId, MouseButtonEvent event) {
        return BackpackShortcuts.inventory(context, slotId, InputConstants.Type.MOUSE.getOrCreate(event.button()), binding, open);
    }

    static InputConstants.Key key(KeyEvent event) {
        return InputConstants.getKey(event.key(), event.scancode());
    }
}
