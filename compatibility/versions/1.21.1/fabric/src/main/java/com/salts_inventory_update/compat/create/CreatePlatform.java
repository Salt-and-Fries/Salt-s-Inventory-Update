package com.salts_inventory_update.compat.create;

import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

final class CreatePlatform {
    private CreatePlatform() {}

    record Atlas(ResourceLocation id) {
        Atlas(String namespace, String path) { this(CreatePlatform.id(namespace, path)); }
    }

    static ResourceLocation id(String namespace, String path) {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }

    static ItemStack stockTicker() {
        return BuiltInRegistries.ITEM.get(id("create", "stock_ticker")).getDefaultInstance();
    }

    static void resize(Screen screen, Minecraft mc) {
        screen.resize(mc, mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight());
    }

    static void address(DesktopRenderContext<?, ?> c, EditBox box, int x, int y) {
        var g = c.nativeGraphics();
        g.pose().pushPose();
        try {
            g.pose().translate(x - box.getX(), y - box.getY(), 0);
            box.render(g, -10000, -10000, 0);
        } finally {
            g.pose().popPose();
        }
    }
}
