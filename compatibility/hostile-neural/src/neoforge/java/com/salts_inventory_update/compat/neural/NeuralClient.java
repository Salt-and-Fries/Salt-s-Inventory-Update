package com.salts_inventory_update.compat.neural;

import dev.shadowsoffire.hostilenetworks.gui.DataCenterMenu;
import dev.shadowsoffire.hostilenetworks.gui.LootFabMenu;
import dev.shadowsoffire.hostilenetworks.item.DataModelItem;
import dev.shadowsoffire.hostilenetworks.util.FabSelection.ProductionMode;

/** Activate the queue region only while the machine is actually showing it. */
public final class NeuralClient {
    private NeuralClient() {}

    public static void initializeClient() {
        NeuralWindow.install(true, menu -> {
            if (menu instanceof DataCenterMenu center && !center.isShellValid()) return NeuralWindow.Mode.INVALID_SHELL;
            if (!(menu instanceof LootFabMenu fabricator)) return NeuralWindow.Mode.EMPTY;
            var model = DataModelItem.getStoredModel(menu.getSlot(0).getItem());
            if (!model.isBound()) return NeuralWindow.Mode.EMPTY;
            var selection = fabricator.getSelection(model.get());
            return selection.mode() == ProductionMode.QUEUE
                    ? NeuralWindow.Mode.QUEUE : NeuralWindow.Mode.FIXED;
        });
    }
}
