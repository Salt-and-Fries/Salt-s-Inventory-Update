package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext.CreativeItem;
import com.salts_inventory_update.compat.nativewindows.CreativeTooltipLines.Labels;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.client.ClientTooltipFlag;

final class CatalogPlatform {
    static final Identifier ID = Identifier.fromNamespaceAndPath("salts_inventory_compat", "creative/catalog");

    static boolean searchable(CreativeModeTab tab) { return tab.hasSearchBar(); }

    static List<Component> lines(Minecraft mc, CreativeItem hit, TooltipFlag.Default flags) {
        return hit.stack().getTooltipLines(CatalogContext.create(mc), mc.player, ClientTooltipFlag.of(flags));
    }

    static void draw(DesktopRenderContext<?, ?> c, ItemStack stack, Labels labels, int x, int y) {
        labels.render(lines -> c.nativeGraphics().setTooltipForNextFrame(c.minecraft().font, lines,
                stack.getTooltipImage(), stack, x, y, stack.get(net.minecraft.core.component.DataComponents.TOOLTIP_STYLE)));
    }
}
