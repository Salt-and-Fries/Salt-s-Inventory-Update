package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Resonance changes size when the supporting structure expands. Follow the
 * native screen's actual dimensions, including its animated recipe preview. */
record AstralWindows(String path, ResourceLocation texture) implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    private static final ResourceLocation EXPANDED = texture("altar_resonance_expanded");

    static void install() {
        DesktopClientApi.onClientStarted(client -> AstralMenus.register());
        register(AstralMenus.PAPERS);
        AstralMenus.ALTARS.forEach(AstralWindows::register);
    }

    private static void register(String menu) {
        String path = ResourceLocation.parse(menu).getPath();
        NativeWindowPolish.installTemplate(AstralMenus.MOD, menu, () -> new AstralWindows(path, texture(path)));
    }

    private static ResourceLocation texture(String path) {
        return ResourceLocation.fromNamespaceAndPath(AstralMenus.MOD, "textures/screen/container/" + path + ".png");
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        var title = context.originalTitle();
        if (!title.getString().equals("screen.astralsorcery." + path)) return title;
        return Component.translatable(path.equals("tome_papers")
                ? "item.astralsorcery.constellation_paper" : "block.astralsorcery." + path);
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        if (path.equals("tome_papers")) return DesktopNativeLayout.builder()
                .keep("papers", new DesktopWindowBounds(0, 4, 176, 71), 0, 0).build();
        var image = context.nativeView().imageBounds();
        int height = image.height() - 90;
        return DesktopNativeLayout.builder().canvas(image.width(), height + 3)
                .keep("altar", new DesktopWindowBounds(0, 0, image.width(), height), 0, 0)
                .build();
    }

    @Override public void render(DesktopRenderContext<AbstractContainerMenu, Void> context) {
        if (path.equals("tome_papers")) return;
        var image = ((DesktopNativeContext<?, ?>) context).nativeView().imageBounds();
        int w = image.width(), h = image.height();
        var art = w == 256 && path.equals("altar_resonance") ? EXPANDED : texture;
        // The native player tray overlaps the lower bevel. Close the cut using
        // both original corners and the unobscured horizontal edge between them.
        int x = context.contentX(), y = context.contentY() + h - 90;
        context.texture(art, x, y, 0, h - 78, 3, 3, 3, 3, w, h);
        context.texture(art, x + 3, y, 3, h - 78, w - 6, 3, 1, 3, w, h);
        context.texture(art, x + w - 3, y, w - 3, h - 78, 3, 3, 3, 3, w, h);
    }
}
