package com.salts_inventory_update.compat.corgi;

import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.ModList;

public final class CorgiWidgets {
    private CorgiWidgets() {}

    public static void register() {
        if (!ModList.get().isLoaded("corgilib")) return;
        var notice = new DesktopNotice(DesktopNotice.LEGACY);
        var bus = MinecraftForge.EVENT_BUS;
        bus.addListener((ScreenEvent.Render.Pre event) -> notice.render(event.getScreen(), event.getGuiGraphics(),
                event.getMouseX(), event.getMouseY(), event.getPartialTick()));
        bus.addListener((ScreenEvent.MouseButtonPressed.Pre event) -> {
            if (notice.consume(event.getScreen(), event.getMouseX(), event.getMouseY(), event.getButton()))
                event.setCanceled(true);
        });
        bus.addListener((ScreenEvent.MouseScrolled.Pre event) -> {
            if (notice.consume(event.getScreen(), event.getMouseX(), event.getMouseY(), -1))
                event.setCanceled(true);
        });
    }
}
