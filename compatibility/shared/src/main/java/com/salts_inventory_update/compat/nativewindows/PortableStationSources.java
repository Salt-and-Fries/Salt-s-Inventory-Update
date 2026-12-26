package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopExternalItemSources;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.curios.CurioItemSources;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** A wheel action may carry an equipment reference instead of a hand or inventory slot. */
public final class PortableStationSources {
    private static volatile BiFunction<ServerPlayer, ItemStack, CurioItemSources.Slot> equipped;

    private PortableStationSources() {}

    public static void install(BiFunction<ServerPlayer, ItemStack, CurioItemSources.Slot> lookup) {
        equipped = lookup;
        DesktopEnvironment.onRegistrationRollback(() -> equipped = null);
    }

    public static <T> T open(Player player, ItemStack stack, T locked, Supplier<T> opener) {
        var lookup = equipped;
        if (lookup != null && player instanceof ServerPlayer owner && owner.getMainHandItem() != stack
                && owner.getOffhandItem() != stack) {
            var slot = lookup.apply(owner, stack);
            if (slot != null) {
                if (CurioItemSources.locked(owner, slot.group(), slot.index())) return locked;
                String key = "curios:" + slot.group() + ":" + slot.index();
                return DesktopExternalItemSources.open(owner, key, slot.current(),
                        CurioItemSources.acquire(owner, slot.group(), slot.index(), slot.valid()), opener);
            }
        }
        return DesktopMenuBindings.openFromItem(player, stack, locked, opener);
    }
}
