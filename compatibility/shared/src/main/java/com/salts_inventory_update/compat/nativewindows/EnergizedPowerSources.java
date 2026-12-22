package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;

/** Both use handlers open the selected main-hand item. Their SimpleContainer
 * copies write back to that stack, which the menu itself does not expose. */
final class EnergizedPowerSources {
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private EnergizedPowerSources() {}

    static void initialize() {
        if (DesktopEnvironment.isModLoaded("energizedpower"))
            DesktopEnvironment.onServerStarting(server ->
                    CompatibilityRegistrations.register("energizedpower", EnergizedPowerSources::install));
    }

    static void install() {
        register("energizedpower:inventory_charger");
        register("energizedpower:inventory_teleporter");
    }

    private static void register(String id) {
        var type = NativeMenuSupport.type(id);
        if (type == null || !BOUND.add(type)) return;
        DesktopItemSources.register(type, (player, menu) -> {
            var stack = player.getMainHandItem();
            var item = stack.getItem();
            if (!stack.isEmpty() && id.equals(BuiltInRegistries.ITEM.getKey(item).toString())) {
                for (int slot = 0; slot < 9; slot++) {
                    if (player.getInventory().getItem(slot) == stack)
                        return new DesktopItemSources.Source(slot, id + "/" + slot, stack, candidate -> candidate.is(item));
                }
            }
            throw new IllegalStateException("Missing held source for " + id);
        });
    }
}
