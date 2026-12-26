package com.salts_inventory_update.compat.create;

import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

final class CreatePlatform {
    private CreatePlatform() {}

    record Atlas(Identifier id) {
        Atlas(String namespace, String path) { this(CreatePlatform.id(namespace, path)); }
    }

    static Identifier id(String namespace, String path) {
        return Identifier.fromNamespaceAndPath(namespace, path);
    }

    static ItemStack stockTicker() {
        return BuiltInRegistries.ITEM.getValue(id("create", "stock_ticker")).getDefaultInstance();
    }

    static void resize(Screen screen, Minecraft mc) {
        screen.resize(mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight());
    }

    static void address(DesktopRenderContext<?, ?> c, EditBox box, int x, int y) {
        var g = c.nativeGraphics();
        g.pose().pushMatrix();
        try {
            g.pose().translate(x - box.getX(), y - box.getY());
            box.extractRenderState(g, -10000, -10000, 0);
        } finally {
            g.pose().popMatrix();
        }
    }
}
