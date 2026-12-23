package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.RegistrationSet;
import java.util.List;
import net.minecraft.world.inventory.MenuType;

/** Only the binder uses positional equipment slots. The bags and altar are storage grids. */
record ArsMenus(String mod, String path) {
    static final String ELEMENTAL = "ars_elemental";
    static final String GLYPHS = "not_enough_glyphs";
    static final String OCULTAS = "ars_ocultas";
    static final List<ArsMenus> TYPES = List.of(
        new ArsMenus(ELEMENTAL, "curio_holder"),
        new ArsMenus(ELEMENTAL, "caster_holder"),
        new ArsMenus(GLYPHS, "spell_holder"),
        new ArsMenus(OCULTAS, "spirit_wrapper"),
        new ArsMenus(OCULTAS, "spirit_transport_wrapper"),
        new ArsMenus(OCULTAS, "altar"));
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    String id() { return mod + ":" + path; }

    static void initialize() {
        ArsLectern.initialize();
        for (var type : TYPES) if (DesktopEnvironment.isModLoaded(type.mod))
            DesktopEnvironment.onServerStarting(server -> type.register());
    }

    void register() {
        DesktopEnvironment.registerIntegration(mod, () -> {
            var type = NativeMenuSupport.type(id());
            if (type == null || !BOUND.add(type)) return;
            if (path.equals("spirit_transport_wrapper")) {
                LegacySpiritFilters.bind(type);
                return;
            }
            NativeMenuSupport.bindNative(type, true);
            DesktopMenuBindings.registerStorage(type, (owner, slot) -> !mod.equals(GLYPHS)
                    && (path.equals("spirit_wrapper") ? slot.index == 36
                            : slot.index >= 0 && slot.index < owner.slots.size() - 36));
        });
    }
}
