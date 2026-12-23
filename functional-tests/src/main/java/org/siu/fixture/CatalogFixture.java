package org.siu.fixture;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** A search for an absent recipe should empty all twelve listings, including
 * those which were visible before the text was entered. */
public final class CatalogFixture {
    private CatalogFixture() {}

    public static void search(Screen screen, String version) {
        CreativeInput.type(screen, "siuqax", version.equals("1.20.1") || version.equals("1.21.1"));
    }

    public static boolean empty(AbstractContainerMenu menu, int first) {
        for (int slot = first; slot < first + 12; slot++) if (menu.getSlot(slot).hasItem()) return false;
        return true;
    }
}
