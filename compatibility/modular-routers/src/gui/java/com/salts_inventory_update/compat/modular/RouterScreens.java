package com.salts_inventory_update.compat.modular;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

final class RouterScreens {
    private RouterScreens() {}

    static void open(Minecraft client, Screen editor) {
        client.gui.setScreen(editor);
    }
}
