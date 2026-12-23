package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.compat.RegistrationSet;
import java.util.function.BiFunction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Two unrelated publishers use "chisel". Resolve the actual registered menu
 * before touching any implementation classes or deciding which hand to lock. */
final class CarvingControls {
    static final String MOD = "chisel";
    static final String REBORN = "chisel:chisel_screen_handler";
    static final String TEAM = "chisel:chisel";
    static final String AUTO = "chisel:auto_chisel";
    private static final RegistrationSet<MenuType<?>> REGISTERED = RegistrationSet.identity();

    private CarvingControls() {}

    static void bindReborn() {
        var type = NativeMenuSupport.type(REBORN);
        if (type != null && REGISTERED.add(type)) lock(type, REBORN, (player, menu) -> InteractionHand.MAIN_HAND);
    }

    static void lock(MenuType<?> type, String key, BiFunction<Player, AbstractContainerMenu, InteractionHand> source) {
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        DesktopItemSources.register(type, (player, menu) -> {
            var hand = source.apply(player, menu);
            var original = player.getItemInHand(hand);
            var inventory = player.getInventory();
            for (int index = 0; index < inventory.getContainerSize(); index++) {
                if (original.isEmpty() || inventory.getItem(index) != original) continue;
                var item = original.getItem();
                return new DesktopItemSources.Source(index, key + "/" + index, original, current ->
                        player instanceof ServerPlayer ? current == original && player.getItemInHand(hand) == original
                                : current.is(item));
            }
            throw new IllegalStateException("Missing " + key + " in " + hand);
        });
    }
}
