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

final class CatalogPlatform {
    static final Identifier ID = Identifier.fromNamespaceAndPath("salts_inventory_compat", "creative/catalog");

    private static final java.lang.reflect.Method OWNER = owner();

    private static java.lang.reflect.Method owner() {
        try {
            return Class.forName("snownee.jade.JadeClient").getMethod("appendModName", ItemStack.class);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Jade tooltip provider", failure);
        }
    }

    static boolean searchable(CreativeModeTab tab) { return tab.getType() == CreativeModeTab.Type.SEARCH; }

    static List<Component> lines(Minecraft mc, CreativeItem hit, TooltipFlag.Default flags) {
        return hit.stack().getTooltipLines(net.minecraft.world.item.Item.TooltipContext.of(mc.level), mc.player, flags);
    }

    static void draw(DesktopRenderContext<?, ?> c, ItemStack stack, Labels labels, int x, int y) {
        // Fabric's item-only hook runs after all the extra detail lines. Render
        // the search list directly using Jade's own configured owner component.
        if (labels.afterTabs() < labels.lines().size()) {
            try {
                var owner = (Component) OWNER.invoke(null, stack);
                if (labels.needsOwner(owner)) labels.lines().add(labels.afterTabs(), owner);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot obtain Jade's tooltip owner", failure);
            }
        }
        c.nativeGraphics().setTooltipForNextFrame(c.minecraft().font, labels.lines(), stack.getTooltipImage(),
                x, y, stack.get(net.minecraft.core.component.DataComponents.TOOLTIP_STYLE));
    }
}
