package com.salts_inventory_update.compat.neural;

import dev.shadowsoffire.hostilenetworks.gui.LootFabMenu;
import dev.shadowsoffire.hostilenetworks.item.DataModelItem;
import dev.shadowsoffire.hostilenetworks.util.FabSelection.ProductionMode;

/** Activate the queue region only while the machine is actually showing it. */
public final class NeuralClient {
    private NeuralClient() {}

    public static void initializeClient() {
        NeuralWindow.install(true, menu -> {
            var model = DataModelItem.getStoredModel(menu.getSlot(0).getItem());
            if (!model.isBound()) return NeuralWindow.Fabricator.EMPTY;
            var selection = ((LootFabMenu) menu).getSelection(model.get());
            return selection.mode() == ProductionMode.QUEUE
                    ? NeuralWindow.Fabricator.QUEUE : NeuralWindow.Fabricator.FIXED;
        });
    }
}
