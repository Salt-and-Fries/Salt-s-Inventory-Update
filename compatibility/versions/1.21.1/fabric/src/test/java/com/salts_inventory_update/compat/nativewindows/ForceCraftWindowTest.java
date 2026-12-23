package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import io.netty.buffer.Unpooled;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ForceCraftWindowTest {
    private static final DesktopWindowBounds FACE = new DesktopWindowBounds(0, 0, 176, 166);
    private static final DesktopNativeView EMPTY = new DesktopNativeView("test", FACE, FACE, List.of(), List.of());

    @Test void beltAndHandFactoriesDoNotRequireAPayload() {
        assertTrue(ForceCraftMenus.PACK.requiresOpeningData());
        assertTrue(ForceCraftMenus.INFUSER.requiresOpeningData());
        assertFalse(ForceCraftMenus.BELT.requiresOpeningData());
        assertFalse(ForceCraftMenus.CARD.requiresOpeningData());
        assertFalse(ForceCraftMenus.SPOILS.requiresOpeningData());
        assertFalse(ForceCraftMenus.TOOL.requiresOpeningData());
    }

    @Test void topCornerControlsSurviveTheHeadingCrop() {
        var card = new ForceCraftWindow(ForceCraftMenus.CARD, false).layout(EMPTY);
        assertEquals(1, card.placements(new DesktopWindowBounds(150, 7, 20, 20)).size());
        assertEquals(1, card.placements(new DesktopWindowBounds(29, 16, 54, 54)).size());
        assertEquals(1, card.placements(new DesktopWindowBounds(123, 34, 18, 18)).size());
        assertTrue(card.placements(new DesktopWindowBounds(7, 83, 18, 18)).isEmpty());
        var furnace = new ForceCraftWindow(ForceCraftMenus.FURNACE, true).layout(EMPTY);
        assertEquals(1, furnace.placements(new DesktopWindowBounds(11, 11, 18, 18)).size());
        assertEquals(1, furnace.placements(new DesktopWindowBounds(55, 52, 18, 18)).size());
        assertTrue(furnace.placements(new DesktopWindowBounds(46, 4, 92, 10)).isEmpty());
    }

    @Test void guideCanOverhangTheMachineWithoutClippingThePageControls() {
        var panel = new DesktopWindowBounds(-20, 20, 207, 167);
        var guide = new DesktopNativeView.Widget("forcecraft/guide", "editor", Component.empty(), panel, true, true);
        var view = new DesktopNativeView("test", FACE, FACE, List.of(), List.of(guide));
        var window = new ForceCraftWindow(ForceCraftMenus.INFUSER, true);
        assertEquals(panel, window.layout(view).regions().get(0).source());
        assertTrue(window.layout(EMPTY).placements(panel).isEmpty());
        assertEquals(1, window.layout(EMPTY).placements(new DesktopWindowBounds(7, 5, 18, 18)).size());
    }

    @Test void upgradedPackKeepsEveryCellButNoPlayerCells() {
        var first = new DesktopWindowBounds(16, 19, 18, 18);
        var last = new DesktopWindowBounds(142, 73, 18, 18);
        var player = new DesktopWindowBounds(7, 107, 18, 18);
        var view = new DesktopNativeView("test", FACE, FACE, List.of(
                new DesktopNativeView.Slot(0, first, false, true),
                new DesktopNativeView.Slot(31, last, false, true),
                new DesktopNativeView.Slot(32, player, true, true)), List.of());
        var layout = new ForceCraftWindow(ForceCraftMenus.PACK, false).layout(view);
        assertEquals(new DesktopWindowBounds(16, 19, 144, 72), layout.regions().get(0).source());
        assertTrue(layout.placements(player).isEmpty());
    }

    @Test void rejectWrongRecipeLengthBeforeReadingAnyCells() {
        var data = new FriendlyByteBuf(Unpooled.buffer());
        try {
            for (int count : new int[] {-1, 0, 9, 11, Integer.MAX_VALUE}) {
                data.clear().writeInt(count);
                assertThrows(IllegalArgumentException.class, () -> ForceCard.read(data, () -> fail("decoded cell")));
            }
        } finally {
            data.release();
        }
    }
}
