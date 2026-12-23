package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopBuiltinAttachment;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.api.client.desktop.DesktopWorkspaceWindow;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext.CreativeItem;
import java.util.function.BooleanSupplier;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.nativewindows.CreativeTooltipLines.Banner;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.client.ClientTooltipFlag;

/** Use the same event, creative flag and stack-aware tooltip renderer as the native catalog. */
public final class AdvancedTooltips implements DesktopBuiltinAttachment {
    private final BooleanSupplier hideTabs;
    private static final java.lang.reflect.Method HIDE_JADE = jadeSuppression();

    // Jade deliberately omits its mod-name line in non-category creative tabs on this release.
    // Scope its public opt-out to the newly allocated tooltip context, never a player or level.
    private static java.lang.reflect.Method jadeSuppression() {
        if (!DesktopEnvironment.isModLoaded("jade")) return null;
        try {
            return java.util.Arrays.stream(Class.forName("snownee.jade.JadeClient").getMethods())
                .filter(m -> m.getName().equals("hideModNameIn") && m.getParameterCount() == 1
                    && m.getParameterTypes()[0] == Item.TooltipContext.class).findFirst().orElse(null);
        } catch (ClassNotFoundException failure) {
            throw new IllegalStateException("Missing Jade client", failure);
        }
    }

    private AdvancedTooltips(BooleanSupplier hideTabs) { this.hideTabs = hideTabs; }

    public static void initialize() {
        var hideTabs = CreativeTooltipLines.hideTabs();
        DesktopClientApi.registerBuiltinAttachment(
            ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "betteradvancedtooltips/catalog"),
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
        var context = Item.TooltipContext.of(mc.level);
        if (HIDE_JADE != null && hit.tab().getType() != CreativeModeTab.Type.CATEGORY) {
            try {
                HIDE_JADE.invoke(null, context);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot set Jade tooltip context", failure);
            }
        }
        var original = stack.getTooltipLines(context, mc.player, ClientTooltipFlag.of(flags.asCreative()));
        var lines = CreativeTooltipLines.decorate(hit, original, CreativeModeTab::hasSearchBar,
            hideTabs, banner, stack.getTags()).lines();
        c.nativeGraphics().renderTooltip(mc.font, lines, stack.getTooltipImage(), stack, x, y);
        return true;
    }
}
