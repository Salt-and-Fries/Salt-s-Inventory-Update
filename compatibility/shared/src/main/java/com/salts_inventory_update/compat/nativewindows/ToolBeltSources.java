package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.RegistrationSet;
import net.minecraft.world.inventory.MenuType;

/** The item may be in either hand. Newer Tool Belt releases open from a copy and replace
 * the backing stack when its contents change, so identity inference alone cannot lock it. */
final class ToolBeltSources {
    static final String MOD = "toolbelt";
    static final String STORAGE = "toolbelt:belt_container";
    private static final RegistrationSet<MenuType<?>> REGISTERED = RegistrationSet.identity();

    private ToolBeltSources() { }

    static void initialize() {
        if (!DesktopEnvironment.isModLoaded(MOD)) return;
        DesktopEnvironment.onServerStarting(server -> DesktopEnvironment.registerIntegration(MOD, ToolBeltSources::install));
    }

    static synchronized void install() {
        var type = NativeMenuSupport.type(STORAGE);
        if (type == null || !REGISTERED.add(type)) return;
        try {
            var container = Class.forName("dev.gigaherz.toolbelt.common.BeltContainer", false,
                ToolBeltSources.class.getClassLoader());
            var blocked = container.getDeclaredField("blockedSlot");
            blocked.setAccessible(true);
            DesktopItemSources.register(type, (player, menu) -> {
                if (!container.isInstance(menu)) return null;
                int index;
                try {
                    index = blocked.getInt(menu);
                } catch (IllegalAccessException failure) {
                    throw new IllegalStateException("Cannot identify Tool Belt source", failure);
                }
                if (index < 0) return null;
                var stack = player.getInventory().getItem(index);
                if (stack.isEmpty()) throw new IllegalStateException("Missing Tool Belt source at " + index);
                var belt = stack.getItem();
                return new DesktopItemSources.Source(index, "toolbelt:" + player.getUUID() + ":" + index,
                    stack, candidate -> candidate.is(belt));
            });
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unsupported Tool Belt container", failure);
        }
    }
}
