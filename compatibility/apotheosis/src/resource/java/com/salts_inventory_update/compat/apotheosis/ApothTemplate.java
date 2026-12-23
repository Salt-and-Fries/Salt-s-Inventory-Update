package com.salts_inventory_update.compat.apotheosis;

import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.api.client.desktop.DesktopThemeAssets;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Use the approved Zenith frame palette around the publisher's matching panel. */
final class ApothTemplate extends ApothWindows {
    private static final ResourceLocation CONTROLS = ResourceLocation.tryBuild(
        "salts_inventory_update", "textures/gui/window_controls.png");
    private final ResourceLocation texture;

    ApothTemplate(ApothMenus route) {
        super(route);
        var palette = route == ApothMenus.GEM_CASE ? "augmenting" : route.path;
        texture = route.bodyHeight == 0 ? DesktopThemeAssets.WINDOW :
            ResourceLocation.tryBuild("salts_inventory_compat", "textures/gui/zenith/" + palette + "_window.png");
    }

    @Override void frame(DesktopRenderContext<AbstractContainerMenu, Void> context) {
        context.windowNineSlice(texture, context.windowX(), context.windowY(), context.windowWidth(), context.windowHeight());
    }

    @Override void control(DesktopRenderContext<AbstractContainerMenu, Void> context, int x, int y, int column, int row) {
        context.texture(CONTROLS, x, y, column * 11, row * 11, 11, 11, 11, 11, 132, 33);
    }

    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context, ResourceLocation channel, byte[] data) {
        receive(context, channel, data);
    }
}
