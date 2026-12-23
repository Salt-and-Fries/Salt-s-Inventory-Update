package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.RegistrationSet;
import net.minecraft.world.inventory.MenuType;

/** Legacy spell book and obelisk constructors take no opening buffer. */
enum MagicaMenus {
    RUNES("rune_bag"), BOOK("spell_book"), RIFT("rift"), TABLE("inscription_table"), OBELISK("obelisk");

    static final String MOD = "arsmagicalegacy";
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    final String id;
    MagicaMenus(String path) { id = MOD + ":" + path; }

    static void initialize(boolean legacy) {
        DesktopEnvironment.onServerStarting(server -> register(legacy));
    }

    static void register(boolean legacy) {
        DesktopEnvironment.registerIntegration(MOD, () -> {
            for (var owner : values()) {
                if (!legacy && owner == OBELISK) continue;
                var type = NativeMenuSupport.type(owner.id);
                if (type == null || !BOUND.add(type)) continue;
                NativeMenuSupport.bindNative(type, !legacy || owner != BOOK && owner != OBELISK);
                // Bag cells select a dye and book cells distinguish active spells from reserves.
                if (owner == RIFT || owner == RUNES || owner == BOOK) DesktopMenuBindings.registerStorage(type,
                    (menu, slot) -> owner == RIFT && slot.index >= 0 && slot.index < menu.slots.size() - 36);
            }
        });
    }
}
