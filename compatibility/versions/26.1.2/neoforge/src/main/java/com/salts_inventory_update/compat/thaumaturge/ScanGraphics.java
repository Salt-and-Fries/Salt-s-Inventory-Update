package com.salts_inventory_update.compat.thaumaturge;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ScreenEvent;

final class ScanGraphics {
    private ScanGraphics() {}

    static double mouseX(Minecraft mc) {
        return mc.mouseHandler.getScaledXPos(mc.getWindow());
    }

    static double mouseY(Minecraft mc) {
        return mc.mouseHandler.getScaledYPos(mc.getWindow());
    }

    static void begin(ScreenEvent.Render.Post event, Minecraft mc, ItemStack target) {
        var graphics = event.getGuiGraphics();
        graphics.nextStratum();
        if (!target.isEmpty()) graphics.setTooltipForNextFrame(mc.font, target, event.getMouseX(), event.getMouseY());
    }

    static void label(ScreenEvent.Render.Post event, Minecraft mc, Component text, int color) {
        event.getGuiGraphics().text(mc.font, text,
            event.getMouseX() - mc.font.width(text) / 2, event.getMouseY() - 20, color, true);
    }

    static void end(ScreenEvent.Render.Post event) {
        // Strata are append-only. No pose stack was changed.
    }
}
