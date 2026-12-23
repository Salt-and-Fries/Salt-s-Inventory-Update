package com.salts_inventory_update.compat.draconic;

import com.brandon3055.draconicevolution.inventory.EnergyCoreMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** This release's native wheel signature drives CCL colour sliders. */
final class EnergyCoreWindow extends DraconicWindow<EnergyCoreMenu> {
    EnergyCoreWindow(EnergyCoreMenu menu, Inventory player, Component title) {
        super(menu, player, title, new EnergyCorePalette());
    }

    @Override public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        return withOwner(() -> super.mouseScrolled(x, y, horizontal, vertical));
    }
}
