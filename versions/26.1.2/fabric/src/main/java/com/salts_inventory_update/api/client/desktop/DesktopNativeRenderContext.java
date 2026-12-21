package com.salts_inventory_update.api.client.desktop;



import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Native rendering access for reusing existing mod widgets and slot renderers. */
public interface DesktopNativeRenderContext {
    GuiGraphicsExtractor rawGraphics();

}
