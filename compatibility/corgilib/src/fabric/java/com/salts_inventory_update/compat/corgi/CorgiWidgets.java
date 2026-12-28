package com.salts_inventory_update.compat.corgi;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.components.AbstractWidget;

public final class CorgiWidgets {
    private CorgiWidgets() {}

    public static void registerLegacy() {
        if (FabricLoader.getInstance().isModLoaded("corgilib")) register(DesktopNotice.LEGACY);
    }

    public static void register(Predicate<AbstractWidget> matches) {
        var notice = new DesktopNotice(matches);
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            var workspace = DesktopClientApi.currentWorkspace().orElse(null);
            if (workspace == null || !workspace.isNativeScreenActive() || client.screen != screen) return;
            ScreenEvents.beforeRender(screen).register(notice::render);
            ScreenMouseEvents.allowMouseClick(screen).register((owner, x, y, button) ->
                    !notice.consume(owner, x, y, button));
            ScreenMouseEvents.allowMouseScroll(screen).register((owner, x, y, dx, dy) ->
                    !notice.consume(owner, x, y, -1));
        });
    }
}
