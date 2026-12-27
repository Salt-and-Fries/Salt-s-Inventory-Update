package com.salts_inventory_update.compat.ae2.nativeview;

import appeng.client.gui.AEBaseScreen;
import com.salts_inventory_update.compat.ae2.menu.AdvancedArmorSlots;
import java.util.List;
import net.minecraft.nbt.IntTag;

/** The palette paints menu slots. Advanced AE remembers player inventory indices. */
public interface ArmorPalette {
    void salts$preserveRgb();

    static int selection(AEBaseScreen<?> screen, int selection) {
        if (!screen.isDesktopHosted()) return selection;
        ((ArmorPalette) AddonFields.field(screen, "colorPicker")).salts$preserveRgb();
        var menu = screen.getMenu();
        // On 26.1.2 the server's slot update can arrive after init. The
        // publisher records the same choice locally before changing screens.
        var last = menu.getPlayer().getPersistentData().get("aae$lastSlotIndex");
        int first = -1;
        for (var slot : menu.slots) {
            if (!AdvancedArmorSlots.accepts(menu, List.of(slot.index))) continue;
            if (slot.getContainerSlot() == selection || slot.index == selection) return slot.index;
            if (first < 0 || IntTag.valueOf(slot.getContainerSlot()).equals(last)) first = slot.index;
        }
        return first;
    }
}
