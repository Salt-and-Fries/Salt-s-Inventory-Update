package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopBuiltinAttachment;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.api.client.desktop.DesktopWorkspaceWindow;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext.CreativeItem;
import java.util.function.BooleanSupplier;
import com.salts_inventory_update.compat.nativewindows.CreativeTooltipLines.Banner;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.client.ClientTooltipFlag;

/** Use the same event, creative flag and stack-aware tooltip renderer as the native catalog. */
public final class AdvancedTooltips implements DesktopBuiltinAttachment {
    private final BooleanSupplier hideTabs;

    private AdvancedTooltips(BooleanSupplier hideTabs) { this.hideTabs = hideTabs; }

    public static void initialize() {
        var hideTabs = CreativeTooltipLines.hideTabs();
        DesktopClientApi.registerBuiltinAttachment(
            Identifier.fromNamespaceAndPath("salts_inventory_compat", "betteradvancedtooltips/catalog"),
            DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY, () -> new AdvancedTooltips(hideTabs));
    }

    @Override public boolean appendTooltip(DesktopRenderContext<AbstractContainerMenu, Void> c, int x, int y) {
        return show(c, x, y, c.creativeItemAt(x, y), hideTabs.getAsBoolean(), null);
    }

    static boolean show(DesktopRenderContext<AbstractContainerMenu, Void> c, int x, int y, CreativeItem hit,
                        boolean hideTabs, Banner banner) {
        var mc = c.minecraft();
        if (hit == null || mc.player == null || mc.level == null) return false;
        var stack = hit.stack();
        var flags = mc.options.advancedItemTooltips ? TooltipFlag.Default.ADVANCED : TooltipFlag.Default.NORMAL;
        var original = stack.getTooltipLines(Item.TooltipContext.of(mc.level, mc.player), mc.player,
            ClientTooltipFlag.of(flags.asCreative()));
        var labels = CreativeTooltipLines.decorate(hit, original, CreativeModeTab::hasSearchBar,
            hideTabs, banner, stack.tags());
        labels.render(lines -> c.nativeGraphics().setTooltipForNextFrame(mc.font, lines, stack.getTooltipImage(), stack,
            x, y, stack.get(net.minecraft.core.component.DataComponents.TOOLTIP_STYLE)));
        return true;
    }
}
