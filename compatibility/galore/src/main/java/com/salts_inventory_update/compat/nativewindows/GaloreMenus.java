package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;

/** Generator Galore generates a menu and block of the same name from
 * each JSON entry. 8x and 64x blocks reuse the entry's base menu. */
final class GaloreMenus {
    static final String MOD = "generatorgalore";

    private GaloreMenus() {}

    static void initialize() {
        if (DesktopEnvironment.isModLoaded(MOD)) DesktopEnvironment.onServerStarting(server -> bind());
    }

    static Set<MenuType<?>> bind() {
        var types = new HashSet<MenuType<?>>();
        for (var menu : BuiltInRegistries.MENU) {
            var id = BuiltInRegistries.MENU.getKey(menu);
            if (id != null && MOD.equals(id.getNamespace()) && id.getPath().endsWith("_generator")
                    && BuiltInRegistries.BLOCK.containsKey(id)) {
                // The original constructor reads the live station's block position.
                NativeMenuSupport.bindNative(menu, true);
                types.add(menu);
            }
        }
        return Set.copyOf(types);
    }
}
