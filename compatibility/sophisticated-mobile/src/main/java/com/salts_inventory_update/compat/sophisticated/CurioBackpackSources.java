package com.salts_inventory_update.compat.sophisticated;

import com.salts_inventory_update.api.desktop.DesktopExternalItemSources;
import com.salts_inventory_update.compat.curios.CurioItemSources;
import com.salts_inventory_update.compat.sophisticated.mixin.BackpackContextItemAccessor;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackContainer;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackSettingsContainerMenu;
import net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider;

/** Both the child and settings menus still point to the outer equipped item. */
final class CurioBackpackSources {
    private CurioBackpackSources() {}

    static void register(MenuType<?> backpack, MenuType<?> settings, Function<ItemStack, Optional<UUID>> identity) {
        DesktopExternalItemSources.Resolver resolver = (player, menu) -> {
            var context = menu instanceof BackpackContainer main ? main.getBackpackContext()
                    : ((BackpackSettingsContainerMenu) menu).getBackpackContext();
            if (!(context instanceof BackpackContextItemAccessor item)
                    || !"curios".equals(item.saltsInventoryUpdate$getHandlerName())) return null;
            var provider = PlayerInventoryProvider.get().getPlayerInventoryHandler("curios").orElseThrow();
            String group = item.saltsInventoryUpdate$getIdentifier();
            int index = context.getBackpackSlotIndex();
            ItemStack original = index >= 0 && index < provider.getSlotCount(player, group)
                    ? provider.getStackInSlot(player, group, index) : ItemStack.EMPTY;
            Optional<UUID> id = original.getItem() instanceof BackpackItem ? identity.apply(original) : Optional.empty();
            return CurioItemSources.acquire(player, group, index, () -> {
                if (index < 0 || index >= provider.getSlotCount(player, group)) return false;
                var current = provider.getStackInSlot(player, group, index);
                if (!(current.getItem() instanceof BackpackItem)) return false;
                return id.isPresent() ? id.equals(identity.apply(current)) : current == original;
            });
        };
        DesktopExternalItemSources.register(backpack, resolver);
        DesktopExternalItemSources.register(settings, resolver);
    }
}
