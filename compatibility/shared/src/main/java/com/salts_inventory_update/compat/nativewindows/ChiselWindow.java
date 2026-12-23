package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRegion;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopSlotContext;
import com.salts_inventory_update.api.client.desktop.DesktopSlotHit;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Retain the connected palette, search, preview and shape controls above the player tray. */
public final class ChiselWindow implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    /** Resolve once per screen. Read the current field on every query because
     * Core Lib can rebuild its child widgets on resize. */
    public static java.util.function.BooleanSupplier searchFocus(Object screen) {
        try {
            var widget = screen.getClass().getMethod("getWidget").invoke(screen);
            Class<?> type = widget.getClass();
            while (type != null && !type.getName().equals(
                    "com.supermartijn642.rechiseled.screen.BaseChiselingContainerScreen"))
                type = type.getSuperclass();
            if (type == null) return () -> false;
            var search = type.getDeclaredField("searchField");
            search.setAccessible(true);
            var canWrite = search.getType().getMethod("canWrite");
            return () -> {
                try {
                    var input = search.get(widget);
                    return input != null && Boolean.TRUE.equals(canWrite.invoke(input));
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException("Cannot read Rechiseled search focus", failure);
                }
            };
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot bind Core Lib search", failure);
        }
    }

    public interface RecipeSource {
        void siu$refreshRecipe();
    }

    private static final DesktopWindowBounds WELL = new DesktopWindowBounds(180, 107, 26, 26);
    private static final DesktopWindowBounds CELL = new DesktopWindowBounds(WELL.x() + 4, WELL.y() + 4, 18, 18);

    private net.minecraft.world.item.Item lastItem;

    @Override public void tick(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        if (!(context.model() instanceof RecipeSource source)) return;
        var item = context.model().getSlot(0).getItem().getItem();
        if (lastItem != item) {
            source.siu$refreshRecipe();
            lastItem = item;
        }
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        return Component.translatable("rechiseled.item.chisel");
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        var body = new DesktopWindowBounds(5, 17, context.nativeView().imageBounds().width() - 10, 131);
        var layout = DesktopNativeLayout.builder().keep("machine", body, 0, 0).build();
        return NativeBatchLayouts.center(layout, context.fontWidth(title(context)) + 72);
    }

    @Override public DesktopWindowBounds nativeSlotBounds(int index, DesktopWindowBounds cell) {
        return index == 0 ? CELL : cell;
    }

    @Override public DesktopSlotHit slotAt(DesktopSlotContext<AbstractContainerMenu, Void> c, double x, double y) {
        if (!(c instanceof DesktopNativeContext<?, ?> context)) return null;
        var point = context.nativeSourceAt(x, y).orElse(null);
        // Core Lib's custom input is a 26-pixel square. The vanilla Slot only
        // exposes its origin. Include the entire well in the drag and click target.
        if (point == null || !DesktopNativeRegion.contains(WELL, point.x(), point.y())) return null;
        return DesktopSlotHit.of(0, (int) Math.round(x - point.x()) + CELL.x() + 1,
                (int) Math.round(y - point.y()) + CELL.y() + 1);
    }
}
