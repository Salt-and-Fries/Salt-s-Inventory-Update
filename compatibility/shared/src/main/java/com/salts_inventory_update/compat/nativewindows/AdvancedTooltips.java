package com.salts_inventory_update.compat.nativewindows;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.DesktopBuiltinAttachment;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopMouseFocus;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.api.client.desktop.DesktopWorkspaceWindow;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext.CreativeItem;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.nativewindows.CreativeTooltipLines.Banner;
import java.util.function.BooleanSupplier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.TooltipFlag;

/** One catalog owner for Jade, Better Advanced Tooltips, or both. */
public final class AdvancedTooltips implements DesktopBuiltinAttachment {
    private static final boolean BAT = DesktopEnvironment.isModLoaded("betteradvancedtooltips");
    private final BooleanSupplier hideTabs;

    private AdvancedTooltips(BooleanSupplier hideTabs) { this.hideTabs = hideTabs; }

    public static void initialize() {
        BooleanSupplier hideTabs = BAT ? CreativeTooltipLines.hideTabs() : () -> false;
        if (BAT) {
            var components = CreativeTooltipLines.batOption("componentTooltip");
            // Alt shows patched entries. Shift may be pressed afterwards to include
            // defaults, even on a pristine stack. Core calls this only over an item.
            DesktopMouseFocus.register((code, mouse, stack) -> !mouse
                    && (code == InputConstants.KEY_LALT || code == InputConstants.KEY_RALT)
                    && net.minecraft.client.Minecraft.getInstance().options.advancedItemTooltips
                    && components.getAsBoolean());
        }
        DesktopClientApi.registerBuiltinAttachment(CatalogPlatform.ID,
                DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY, () -> new AdvancedTooltips(hideTabs));
    }

    @Override public boolean appendTooltip(DesktopRenderContext<AbstractContainerMenu, Void> c, int x, int y) {
        var hit = c.creativeItemAt(x, y);
        // With Jade alone the ordinary item renderer already owns category hovers.
        if (hit == null || (!BAT && hit.tab().getType() == CreativeModeTab.Type.CATEGORY)) return false;
        return show(c, x, y, hit, hideTabs.getAsBoolean(), null);
    }

    static boolean show(DesktopRenderContext<AbstractContainerMenu, Void> c, int x, int y, CreativeItem hit,
                        boolean hideTabs, Banner banner) {
        var mc = c.minecraft();
        if (hit == null || mc.player == null || mc.level == null) return false;
        var flags = mc.options.advancedItemTooltips ? TooltipFlag.Default.ADVANCED : TooltipFlag.Default.NORMAL;
        var original = CatalogPlatform.lines(mc, hit, flags.asCreative());
        var labels = CreativeTooltipLines.decorate(hit, original, CatalogPlatform::searchable, hideTabs, banner);
        CatalogPlatform.draw(c, hit.stack(), labels, x, y);
        return true;
    }
}
