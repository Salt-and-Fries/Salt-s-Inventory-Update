package com.salts_inventory_update.compat;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;

final class CorgiNotice {
    private CorgiNotice() {}

    static void register() {
        if (FabricLoader.getInstance().getModContainer("corgilib")
                .filter(mod -> mod.getMetadata().getVersion().getFriendlyString().equals("5.0.0.10")).isPresent()) {
            ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> layoutNotice(screen, client.font));
            com.salts_inventory_update.compat.corgi.CorgiWidgets.register(widget ->
                    widget instanceof SpriteIconButton && widget.getMessage().getString().equals("Help Corgi Taco"));
        }
    }

    // CorgiLib builds two fixed 150px buttons below a variable-width link. On
    // narrow displays the first hit target dismisses the notice even over Back.
    private static void layoutNotice(Screen screen, Font font) {
        if (!screen.getClass().getName().equals("corgitaco.corgilib.client.screen.widget.EmergencyAnnouncementScreen"))
            return;
        var widgets = screen.children();
        if (widgets.size() < 3 || !(widgets.get(0) instanceof Button link)
                || !(widgets.get(1) instanceof Button dismiss) || !(widgets.get(2) instanceof Button back)
                || back.getY() != dismiss.getY() || link.getY() >= back.getY()
                || back.getX() != link.getX() || dismiss.getRight() != link.getRight()
                || back.getRight() <= dismiss.getX()) return;

        int available = link.getWidth() - 4;
        if (available < 40) return;
        int backMinimum = Math.max(20, font.width(back.getMessage()) + 8);
        int dismissMinimum = Math.max(20, font.width(dismiss.getMessage()) + 8);
        int left = Math.min(available - 20, Math.max(backMinimum, Math.min(available / 2, available - dismissMinimum)));
        fit(back, link.getX(), left, font);
        fit(dismiss, back.getRight() + 4, available - left, font);
    }

    private static void fit(Button button, int x, int width, Font font) {
        button.setX(x);
        button.setWidth(width);
        if (width < font.width(button.getMessage()) + 8 && button.getTooltip() == null)
            button.setTooltip(Tooltip.create(button.getMessage()));
    }
}
