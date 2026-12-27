package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext.CreativeItem;
import com.salts_inventory_update.compat.nativewindows.CreativeTooltipLines.Labels;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.client.ClientTooltipFlag;

final class CatalogPlatform {
    static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "creative/catalog");

    static boolean searchable(CreativeModeTab tab) { return tab.hasSearchBar(); }

    static List<Component> lines(Minecraft mc, CreativeItem hit, TooltipFlag.Default flags) {
        return hit.stack().getTooltipLines(JadeContext.create(mc, hit.tab()), mc.player, ClientTooltipFlag.of(flags));
    }

    static void draw(DesktopRenderContext<?, ?> c, ItemStack stack, Labels labels, int x, int y) {
        c.nativeGraphics().renderTooltip(c.minecraft().font, labels.lines(), stack.getTooltipImage(), stack, x, y);
    }
}
