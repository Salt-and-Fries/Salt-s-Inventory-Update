package com.salts_inventory_update.compat.sophisticated.client;

import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.world.inventory.Slot;

/** Sophisticated owns both the hovered slot and the widgets used in its drag preview. */
public interface StorageWidgets {
    void salts$hover(Slot slot);
    SlotWidget salts$widget(Slot slot);
}
