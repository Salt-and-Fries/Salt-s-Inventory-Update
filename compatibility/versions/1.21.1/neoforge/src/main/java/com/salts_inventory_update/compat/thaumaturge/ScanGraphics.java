package com.salts_inventory_update.compat.thaumaturge;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ScreenEvent;

final class ScanGraphics {
    private ScanGraphics() {}

    static double mouseX(Minecraft mc) {
        return mc.mouseHandler.xpos() * mc.getWindow().getGuiScaledWidth() / mc.getWindow().getScreenWidth();
    }

    static double mouseY(Minecraft mc) {
        return mc.mouseHandler.ypos() * mc.getWindow().getGuiScaledHeight() / mc.getWindow().getScreenHeight();
    }

    static void begin(ScreenEvent.Render.Post event, Minecraft mc, ItemStack target) {
        var graphics = event.getGuiGraphics();
        // Relics and other foreground contributors can leave native item depth here.
        graphics.flush();
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 300);
    }

    static void label(ScreenEvent.Render.Post event, Minecraft mc, Component text, int color) {
        event.getGuiGraphics().drawString(mc.font, text,
            event.getMouseX() - mc.font.width(text) / 2, event.getMouseY() - 20, color, true);
    }

    static void end(ScreenEvent.Render.Post event) {
        event.getGuiGraphics().pose().popPose();
        event.getGuiGraphics().flush();
    }
}
