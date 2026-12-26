package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRegion;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopSlotContext;
import com.salts_inventory_update.api.client.desktop.DesktopSlotHit;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MerchantMenu;

/** Keep the publisher's live offers, costs and card tooltips. The player grid
 * is a separate window. Merchant packets and menu buttons use Core's native host. */
record WitcheryTradeWindow(WitcheryTraders trader) implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    private static final DesktopNativeLayout FOUR = hobgoblin(4), SEVEN = hobgoblin(7);
    private static final DesktopNativeLayout IMP = DesktopNativeLayout.builder()
            .keep("trade", new DesktopWindowBounds(7, 15, 160, 61), 0, 0).build();
    private static final DesktopNativeLayout CONTRACT = DesktopNativeLayout.builder()
            .keep("trade", new DesktopWindowBounds(6, 18, 164, 80), 0, 0).build();
    private static final DesktopWindowBounds HOB_RESULT = new DesktopWindowBounds(215, 17, 26, 26);
    private static final DesktopWindowBounds IMP_RESULT = new DesktopWindowBounds(141, 35, 26, 26);

    private static DesktopNativeLayout hobgoblin(int rows) {
        // The stock data pack supplies up to four offers. Keep the native
        // seven-row scroller for larger trades contributed by data packs.
        int bottom = 158 - (7 - rows) * 20;
        var layout = DesktopNativeLayout.builder()
                .keep("trade", new DesktopWindowBounds(4, 5, 97, bottom - 5), 0, 0)
                .region(new DesktopNativeRegion("base", new DesktopWindowBounds(4, 158, 97, 1), 0, bottom - 5, false, List.of()));
        int row = (bottom - 5 - 61) / 2;
        return layout.keep("exchange", new DesktopWindowBounds(135, 17, 106, 26), 104, row)
                .keep("hunger", new DesktopWindowBounds(106, 43, 90, 28), 112, row + 33).build();
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> c) {
        var layout = switch (trader) {
            case HOBGOBLIN -> ((MerchantMenu) c.model()).getOffers().size() > 4 ? SEVEN : FOUR;
            case IMP -> IMP;
            case DEMON -> CONTRACT;
        };
        return NativeBatchLayouts.center(layout, c.fontWidth(title(c)) + 64);
    }

    @Override public DesktopSlotHit slotAt(DesktopSlotContext<AbstractContainerMenu, Void> c, double x, double y) {
        if (trader == WitcheryTraders.DEMON || !(c instanceof DesktopNativeContext<?, ?> context)) return null;
        var point = context.nativeSourceAt(x, y).orElse(null);
        boolean imp = trader == WitcheryTraders.IMP;
        var well = imp ? IMP_RESULT : HOB_RESULT;
        if (point == null || !DesktopNativeRegion.contains(well, point.x(), point.y())) return null;
        int result = imp ? 1 : 2;
        var slot = c.model().getSlot(result);
        return DesktopSlotHit.of(result, (int) Math.round(x - point.x()) + slot.x, (int) Math.round(y - point.y()) + slot.y);
    }
}
