package com.salts_inventory_update.api.client.gui;

import com.salts_inventory_update.mixin.client.WidgetMouseAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.social.EntityPortraitWidget;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.Slot;

/** 26.4 widgets read pointer positions directly from the extractor, including during nested draws. */
public final class WidgetCoordinates {
    private WidgetCoordinates() { }

    public static void at(GuiGraphicsExtractor graphics, int x, int y, Runnable render) {
        var pointer = (WidgetMouseAccessor) (Object) graphics;
        int oldX = pointer.salts$getMouseX(), oldY = pointer.salts$getMouseY();
        pointer.salts$setMouseX(x);
        pointer.salts$setMouseY(y);
        try {
            render.run();
        } finally {
            pointer.salts$setMouseX(oldX);
            pointer.salts$setMouseY(oldY);
        }
    }

    public static SlotWidget slot(Slot slot) {
        var mc = Minecraft.getInstance();
        return new SlotWidget(slot, mc, slot.x, slot.y, 0, SlotWidget.defaultTooltip(mc));
    }

    public static void entity(GuiGraphicsExtractor g, int x, int y, int right, int bottom, float scale,
                       float offset, int mouseX, int mouseY, Entity entity) {
        at(g, mouseX, mouseY, () -> EntityPortraitWidget.extractEntityInInventoryFollowsMouse(
                g, x, y, right, bottom, scale, offset, entity));
    }
}
