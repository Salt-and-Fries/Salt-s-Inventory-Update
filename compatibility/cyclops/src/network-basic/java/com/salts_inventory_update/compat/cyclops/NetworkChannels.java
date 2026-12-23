package com.salts_inventory_update.compat.cyclops;

import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** The 1.21.11 protocol predates attuned recipes, slot click acknowledgements,
 * pending outputs and the Notify checkbox on the preview. */
public final class NetworkChannels {
    public static final int TAB_UPDATES = 4;
    static final Map<String, Consumer<MenuType<AbstractContainerMenu>>> ADDITIONAL = Map.of();

    private NetworkChannels() {}
}
