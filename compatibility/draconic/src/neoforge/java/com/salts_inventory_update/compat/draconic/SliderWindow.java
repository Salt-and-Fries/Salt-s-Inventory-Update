package com.salts_inventory_update.compat.draconic;

import codechicken.lib.gui.modular.lib.container.ContainerGuiProvider;
import com.brandon3055.draconicevolution.inventory.DETileMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** This release's native wheel signature drives CCL colour sliders. */
final class SliderWindow<T extends DETileMenu<?>> extends DraconicWindow<T> {
    SliderWindow(T menu, Inventory player, Component title, ContainerGuiProvider<T> provider) {
        super(menu, player, title, provider);
    }

    @Override public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        return withOwner(() -> super.mouseScrolled(x, y, horizontal, vertical));
    }
}
