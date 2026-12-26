package com.salts_inventory_update.layout;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import org.junit.jupiter.api.Test;

class RecipeBookPositionTest {
    private static final DesktopWindowBounds POT = new DesktopWindowBounds(242, 85, 156, 89);
    private static final DesktopWindowBounds INVENTORY = new DesktopWindowBounds(231, 182, 178, 86);

    @Test void widerInventoryBelowThePotGetsTheSameFourPixelGap() {
        var book = RecipeBookPosition.fit(POT, 242, 85, 640, 450, INVENTORY, null);
        assertEquals(INVENTORY.x() - 4, book.x() + RecipeBookPosition.WIDTH);
        assertEquals(85, book.y());
    }

    @Test void clearAndExternalPositionsStayAttachedToTheOwner() {
        var below = new DesktopWindowBounds(231, 251, 178, 86);
        assertEquals(new RecipeBookPosition(91, 85), RecipeBookPosition.fit(POT, 242, 85, 640, 450, below, null));
        assertEquals(RecipeBookPosition.external(242, 85), RecipeBookPosition.fit(POT, 242, 85, 640, 450, null, null));
        assertEquals(new RecipeBookPosition(-141, 10), RecipeBookPosition.external(10, 10));
    }

    @Test void leftCategoryTabsCannotSlideThroughTheViewportEdge() {
        var owner = new DesktopWindowBounds(185, 75, 156, 80);
        var below = new DesktopWindowBounds(173, 160, 178, 86);
        var book = RecipeBookPosition.fit(owner, 185, 75, 575, 250, below, null);
        assertEquals(new RecipeBookPosition(385, 75), book);
    }

    @Test void aSlideCannotCoverBrowserTabsOnTheOppositeSide() {
        var browser = new DesktopWindowBounds(0, 0, 60, 450);
        assertEquals(new RecipeBookPosition(443, 85), RecipeBookPosition.fit(POT, 242, 85, 640, 450, INVENTORY, browser));
        var right = new DesktopWindowBounds(454, 0, 180, 450);
        assertEquals(new RecipeBookPosition(80, 85), RecipeBookPosition.fit(POT, 242, 85, 640, 450, INVENTORY, right));
    }

    @Test void narrowViewportFitsAboveTheExteriorOrClampsTheOriginalFallback() {
        var owner = new DesktopWindowBounds(80, 182, 156, 90);
        assertEquals(new RecipeBookPosition(110, 12), RecipeBookPosition.fit(owner, 80, 182, 320, 450, null, null));
        assertEquals(new RecipeBookPosition(30, 0), RecipeBookPosition.fit(owner, 80, 182, 160, 150, null, null));
    }
}
