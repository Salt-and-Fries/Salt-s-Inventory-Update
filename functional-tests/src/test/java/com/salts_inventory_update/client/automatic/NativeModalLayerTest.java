package com.salts_inventory_update.client.automatic;

import com.salts_inventory_update.api.client.desktop.DesktopNativeModal;
import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotDecorations;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NativeModalLayerTest {
    private final List<String> calls = new ArrayList<>();
    private final DesktopRenderContext<?, ?> context = (DesktopRenderContext<?, ?>) Proxy.newProxyInstance(
        getClass().getClassLoader(), new Class<?>[] { DesktopRenderContext.class }, (proxy, method, args) -> {
            if (method.getName().equals("withClip")) {
                calls.add("clip " + args[0] + "," + args[1] + " " + args[2] + "x" + args[3]);
                ((Runnable) args[4]).run();
            } else calls.add(method.getName() + " " + args[0] + " " + args[1] + "," + args[2]);
            return null;
        });
    private final DesktopNativeView.Slot input = new DesktopNativeView.Slot(10,
        new DesktopWindowBounds(99, 106, 18, 18), false, true);

    @Test void optInCannotCaptureRealItemsOrUnrelatedEmptyCells() {
        assertTrue(NativeSlotDecorations.accepts(index -> index == 1, 1, false));
        assertFalse(NativeSlotDecorations.accepts(index -> index == 1, 12, false));
        assertFalse(NativeSlotDecorations.accepts(index -> fail("Occupied slot was queried"), 1, true));
        assertFalse(NativeSlotDecorations.capture(new Object(), null));
    }

    @Test void onlyUncoveredRowsArePaintedUsingTheOriginalItemOrigin() {
        DesktopNativeModal picker = () -> new DesktopWindowBounds(63, 23, 124, 94);
        NativeModalLayer.slot(context, input, 301, 201, true, NativeModalLayer.bounds(picker));
        assertEquals(List.of("clip 300,211 18x7", "texturelessSlot 10 301,201"), calls);
    }

    @Test void occupiedPaintIsLocalToItsScreenAndUsesTheNativeItemOrigin() {
        DesktopNativeSlotDecorations custom = new DesktopNativeSlotDecorations() {
            @Override public boolean desktopDecorateEmptySlot(int id) { return fail("Empty decoration was queried"); }

            @Override public boolean desktopRenderOccupiedSlot(DesktopRenderContext<?, ?> draw, int id, int x, int y) {
                assertSame(context, draw);
                if (id != 10) return false;
                calls.add("paint " + id + " " + x + "," + y);
                return true;
            }
        };
        DesktopNativeSlotDecorations placeholder = id -> true;
        assertFalse(NativeSlotDecorations.renderOccupied(new Object(), context, 10, 301, 201));
        assertFalse(NativeSlotDecorations.paint(new Object(), context, 10, 301, 201));
        assertFalse(NativeSlotDecorations.paint(placeholder, context, 10, 301, 201));
        assertFalse(NativeSlotDecorations.paint(custom, context, 11, 302, 201));
        assertTrue(NativeSlotDecorations.paint(custom, context, 10, 301, 201));
        assertEquals(List.of("paint 10 301,201"), calls);
    }

    @Test void coveredCellsCannotPaintAboveThePicker() {
        NativeModalLayer.slot(context, input, 301, 201, false, input.bounds());
        assertTrue(calls.isEmpty());
    }

    @Test void aClosedOrDistantOverlayDoesNotChangeNormalSlotRendering() {
        assertNull(NativeModalLayer.bounds(new Object()));
        NativeModalLayer.slot(context, input, 301, 201, false, null);
        NativeModalLayer.slot(context, input, 301, 201, true, new DesktopWindowBounds(117, 106, 8, 8));
        assertEquals(List.of("slot 10 301,201", "texturelessSlot 10 301,201"), calls);
    }
}
