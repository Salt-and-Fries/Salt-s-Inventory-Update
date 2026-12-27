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

final class CatalogPlatform {
    static final ResourceLocation ID = new ResourceLocation("salts_inventory_compat", "creative/catalog");

    private static final java.lang.invoke.VarHandle HIDE = suppression();

    private static java.lang.invoke.VarHandle suppression() {
        try {
            return java.lang.invoke.MethodHandles.publicLookup().findStaticVarHandle(
                    Class.forName("snownee.jade.JadeClient"), "hideModName", boolean.class);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot access Jade's tooltip flag", failure);
        }
    }

    static boolean searchable(CreativeModeTab tab) { return tab.getType() == CreativeModeTab.Type.SEARCH; }

    static List<Component> lines(Minecraft mc, CreativeItem hit, TooltipFlag.Default flags) {
        // FullTextSearchTreeMixin uses the same publisher flag. Scope it to this
        // synchronous tooltip query, preserving the previous value on every exit.
        boolean previous = (boolean) HIDE.get();
        HIDE.set(true);
        try {
            return hit.stack().getTooltipLines(mc.player, flags);
        } finally {
            HIDE.set(previous);
        }
    }

    static void draw(DesktopRenderContext<?, ?> c, ItemStack stack, Labels labels, int x, int y) {
        c.nativeGraphics().renderTooltip(c.minecraft().font, labels.lines(), stack.getTooltipImage(), x, y);
    }
}
