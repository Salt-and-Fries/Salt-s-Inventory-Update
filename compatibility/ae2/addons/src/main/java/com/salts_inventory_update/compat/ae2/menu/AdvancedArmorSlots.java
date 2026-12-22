package com.salts_inventory_update.compat.ae2.menu;

import appeng.menu.AEBaseMenu;
import java.util.List;

/** The native handler indexes each supplied slot before checking the stack. */
public final class AdvancedArmorSlots {
    private AdvancedArmorSlots() {}

    public static boolean accepts(AEBaseMenu menu, Object value) {
        if (!(value instanceof List<?> slots) || slots.isEmpty() || slots.size() > 4) return false;
        for (int i = 0; i < slots.size(); i++) {
            if (!(slots.get(i) instanceof Integer index) || index < 0 || index >= menu.slots.size()
                    || slots.indexOf(index) != i) return false;
            var slot = menu.getSlot(index);
            var semantic = menu.getSlotSemantic(slot);
            if (semantic == null || !"AAE_ARMOR".equals(semantic.id()) || !slot.hasItem()
                    || !AdvancedAeProtocol.owns(slot.getItem().getItem(), AdvancedAeProtocol.ADDON + "common.items.armors.QuantumArmorBase"))
                return false;
        }
        return true;
    }
}
