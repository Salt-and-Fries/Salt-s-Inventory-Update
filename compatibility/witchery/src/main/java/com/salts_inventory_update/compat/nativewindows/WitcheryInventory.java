package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopBuiltinAttachment;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import dev.sterner.witchery.Config;
import dev.sterner.witchery.client.creative_tab.TabBanner;
import dev.sterner.witchery.client.creative_tab.WitcheryCreativeTab;
import dev.sterner.witchery.feature.inventory_lock.InventoryLockPlayerAttachment;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.lang.reflect.Method;
import java.util.function.BooleanSupplier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

/** The upstream attachment and banner builder remain the authorities for positions and labels. */
final class WitcheryInventory implements DesktopBuiltinAttachment {
    private final Object2IntMap<?> rows;
    private final Method drawLabel;
    private final BooleanSupplier hideTabs;

    WitcheryInventory(Class<?> graphics) throws ReflectiveOperationException {
        // The renderer needs a CreativeModeInventoryScreen. Read its live row map and reuse
        // its gradient-label painter without creating a second screen or mutating its scroll.
        var field = WitcheryCreativeTab.class.getDeclaredField("bannerStartRows");
        field.setAccessible(true);
        rows = (Object2IntMap<?>) field.get(null);
        drawLabel = WitcheryCreativeTab.class.getDeclaredMethod("drawBannerLabel", graphics,
            Component.class, int.class, int.class, int.class, int.class);
        drawLabel.setAccessible(true);
        hideTabs = DesktopEnvironment.isModLoaded("betteradvancedtooltips") ? CreativeTooltipLines.hideTabs() : () -> false;
    }

    private static int slotId(int index) {
        if (index < 0 || index > 40) return -1;
        if (index < 9) return 36 + index;
        if (index < 36) return index;
        return index == 40 ? 45 : 44 - index;
    }

    @Override public void render(DesktopRenderContext<AbstractContainerMenu, Void> c) {
        var player = c.minecraft().player;
        if (player == null) return;
        for (int index : InventoryLockPlayerAttachment.getData(player).getLockedSlots()) {
            int id = slotId(index);
            if (id < 0) continue;
            var bounds = c.builtinSlotBounds(id).orElse(null);
            if (bounds != null) c.texture(WitcheryGraphics.LOCK, bounds.x(), bounds.y(), 0, 0, 16, 16, 16, 16, 16, 16);
        }
        var grid = c.creativeGrid();
        if (grid == null || grid.columns() != 9 || grid.tab() != WitcheryCreativeTab.INSTANCE.getCreativeTab()
                || !Config.INSTANCE.getENABLE_CREATIVE_TAB_BANNERS().get()) return;
        var banners = WitcheryGraphics.banners();
        if (banners.size() < 2) return;
        for (TabBanner banner : banners) {
            int relative = rows.getInt(banner.getId()) - grid.firstRow();
            if (relative < 0 || relative >= grid.visibleRows()) continue;
            int x = grid.x() - 1;
            int y = grid.y() - 1 + relative * 18;
            c.sprite(banner.sprite(), x, y, 162, 18);
            try {
                drawLabel.invoke(WitcheryCreativeTab.INSTANCE, c.nativeGraphics(), banner.label(),
                    banner.labelColor(), banner.labelColorSecondary(), x + 5, y + 5);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot draw Witchery tab banner " + banner.getId(), failure);
            }
        }
    }

    @Override public boolean appendTooltip(DesktopRenderContext<AbstractContainerMenu, Void> c, int x, int y) {
        var hit = c.creativeItemAt(x, y);
        if (hit == null || hit.tab().getType() == CreativeModeTab.Type.CATEGORY) return false;
        var banner = WitcheryCreativeTab.INSTANCE.tooltipBannerFor(hit.stack().getItem());
        if (banner == null) return false;
        boolean suppressTabs = hideTabs.getAsBoolean();
        // Witchery replaces the usual component-aware set with a LinkedHashSet. An API
        // snapshot is a copy, so use value equality here without exposing the live entry.
        var tab = WitcheryCreativeTab.INSTANCE.getCreativeTab();
        boolean member = !suppressTabs && tab.getSearchTabDisplayItems().stream()
            .anyMatch(stack -> ItemStack.isSameItemSameComponents(stack, hit.stack()));
        return AdvancedTooltips.show(c, x, y, hit, suppressTabs,
            new CreativeTooltipLines.Banner(banner.label(), member ? tab : null));
    }
}
