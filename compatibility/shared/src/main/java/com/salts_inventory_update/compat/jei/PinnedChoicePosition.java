package com.salts_inventory_update.compat.jei;

import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import org.joml.Vector2i;

/** Keep the hovered ingredient's own description clear of the clickable grid. */
record PinnedChoicePosition(int x, int y, int width, int height) implements ClientTooltipPositioner {
    private static final int MARGIN = 6;

    @Override
    public Vector2i positionTooltip(int screenWidth, int screenHeight, int mouseX, int mouseY, int w, int h) {
        int right = x + width + MARGIN, left = x - MARGIN - w;
        int below = y + height + MARGIN, above = y - MARGIN - h;
        int top = clamp(mouseY - 12, screenHeight - h);
        if (right + w <= screenWidth - MARGIN) return new Vector2i(right, top);
        if (left >= MARGIN) return new Vector2i(left, top);
        int side = clamp(mouseX - w / 2, screenWidth - w);
        if (below + h <= screenHeight - MARGIN) return new Vector2i(side, below);
        if (above >= MARGIN) return new Vector2i(side, above);
        // On a very small GUI put the description on the side furthest from the cursor.
        return new Vector2i(side, mouseY < screenHeight / 2 ? Math.max(MARGIN, screenHeight - h - MARGIN) : MARGIN);
    }

    private static int clamp(int value, int available) {
        return Math.max(MARGIN, Math.min(value, available - MARGIN));
    }
}
