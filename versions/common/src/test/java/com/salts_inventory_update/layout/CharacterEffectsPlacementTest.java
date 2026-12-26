package com.salts_inventory_update.layout;

import static org.junit.jupiter.api.Assertions.*;

import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;
import org.junit.jupiter.api.Test;

class CharacterEffectsPlacementTest {
    private static final DesktopWindowBounds LOWER_LEFT = new DesktopWindowBounds(8, 340, 176, 102);

    @Test void movesTheSecondRowAboveTheArmorBarButKeepsOneRowAligned() {
        int hud = CharacterEffectsPlacement.hudHeight(true, true, 20);
        var one = CharacterEffectsPlacement.fit(LOWER_LEFT, 356, 1, 640, 450, hud, List.of());
        var two = CharacterEffectsPlacement.fit(LOWER_LEFT, 356, 2, 640, 450, hud, List.of());
        assertEquals(new CharacterEffectsPlacement(188, 356, 1), one);
        assertEquals(2, two.rows());
        assertEquals(one.x(), two.x());
        assertTrue(two.y() + 64 < 450 - 49);
    }

    @Test void noHealthReserveWhenHiddenOrOutsideTheHudColumn() {
        for (int hud : new int[]{CharacterEffectsPlacement.hudHeight(false, true, 40),
                CharacterEffectsPlacement.hudHeight(true, false, 20)}) {
            assertEquals(356, CharacterEffectsPlacement.fit(LOWER_LEFT, 356, 2, 640, 450, hud, List.of()).y());
        }
        int hud = CharacterEffectsPlacement.hudHeight(true, true, 40);
        assertTrue(hud > CharacterEffectsPlacement.hudHeight(true, true, 20));
        assertEquals(356, CharacterEffectsPlacement.fit(LOWER_LEFT, 356, 2, 1000, 450, hud, List.of()).y());
    }

    @Test void followsDraggedOwnerAndAvoidsTheOccupiedSide() {
        var owner = new DesktopWindowBounds(190, 44, 176, 102);
        var companion = new DesktopWindowBounds(370, 60, 90, 80);
        var panel = CharacterEffectsPlacement.fit(owner, 60, 2, 640, 450, 51, List.of(companion));
        assertEquals(new CharacterEffectsPlacement(66, 60, 2), panel);
        var right = new DesktopWindowBounds(456, 44, 176, 102);
        assertEquals(new CharacterEffectsPlacement(332, 60, 2),
                CharacterEffectsPlacement.fit(right, 60, 2, 640, 450, 51, List.of()));
        assertEquals(370, CharacterEffectsPlacement.fit(owner, 60, 2, 640, 450, 51, List.of()).x());
    }

    @Test void shortScaledViewportUsesSpaceAboveWhenNeitherSideFits() {
        var centered = new DesktopWindowBounds(72, 70, 176, 102);
        var panel = CharacterEffectsPlacement.fit(centered, 86, 9, 320, 240, 51, List.of());
        assertEquals(new CharacterEffectsPlacement(100, 2, 2), panel);
        var left = new DesktopWindowBounds(8, 130, 176, 102);
        var overflow = CharacterEffectsPlacement.fit(left, 146, 12, 320, 240, 51, List.of());
        assertEquals(5, overflow.rows());
        assertTrue(overflow.y() >= 2 && overflow.y() + overflow.rows() * 32 <= 240 - 51);
    }
}
