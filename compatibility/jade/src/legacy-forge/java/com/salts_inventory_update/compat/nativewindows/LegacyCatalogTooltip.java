package com.salts_inventory_update.compat.nativewindows;

import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

final class LegacyCatalogTooltip {
    static void draw(GuiGraphics graphics, Font font, List<Component> lines, ItemStack stack, int x, int y) {
        // Forge publishes this stack to tooltip component providers such as AppleSkin.
        graphics.renderTooltip(font, lines, stack.getTooltipImage(), stack, x, y);
    }
}
