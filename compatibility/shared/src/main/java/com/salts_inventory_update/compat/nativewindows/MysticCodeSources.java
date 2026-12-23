package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.RegistrationSet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

/** The native menu binds its three spell slots to a specific held stack. Its own stillValid only
 * checks for any Mystic Code in either hand, so it cannot protect the backing item by itself. */
final class MysticCodeSources {
    static final String MOD = "mahoutsukai";
    static final String MENU = MOD + ":mystic_code_inventory";
    private static final RegistrationSet<MenuType<?>> REGISTERED = RegistrationSet.identity();

    private MysticCodeSources() {}

    static void initialize() {
        if (DesktopEnvironment.isModLoaded(MOD))
            DesktopEnvironment.onServerStarting(server -> DesktopEnvironment.registerIntegration(MOD, MysticCodeSources::install));
    }

    static synchronized void install() {
        var type = NativeMenuSupport.type(MENU);
        if (type == null || !REGISTERED.add(type)) return;
        DesktopItemSources.register(type, (player, menu) -> {
            ItemStack source;
            try {
                var field = menu.getClass().getDeclaredField("mcode");
                field.setAccessible(true);
                source = (ItemStack) field.get(menu);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot identify Mystic Code backing item", failure);
            }
            var inventory = player.getInventory();
            boolean authoritative = player instanceof ServerPlayer;
            if (source != null && !source.isEmpty()) {
                var item = source.getItem();
                // initializeContents replaces the client's hotbar stack after the menu bound
                // mcode but before the source lease is acquired. Follow the native constructor's
                // main-hand preference for snapshots, keeping server validation by identity.
                var held = !authoritative && player.getMainHandItem().is(item) ? player.getMainHandItem() : source;
                if (held == player.getMainHandItem() || held == player.getOffhandItem()) {
                    for (int index = 0; index < inventory.getContainerSize(); index++) {
                        if (inventory.getItem(index) == held)
                            return new DesktopItemSources.Source(index, MENU + "/" + index, held,
                                candidate -> authoritative ? candidate == source : candidate.is(item));
                    }
                }
            }
            throw new IllegalStateException("Mystic Code is no longer held");
        });
    }
}
