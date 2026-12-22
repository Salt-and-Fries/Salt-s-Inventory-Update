package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopMenuFactories;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Keep the server's preview when the result packet precedes the fuel counter. */
final class TransmogResult extends Slot {
    private static final String MENU = "com.hidoni.transmog.inventory.TransmogMenu";
    private static final int OUTPUT = 3;
    private final Slot original;

    static void register(MenuType<?> type) {
        DesktopMenuFactories.register(type, (minecraft, player, id, data) -> {
            var menu = type.create(id, player.getInventory());
            if (menu.getClass().getName().equals(MENU) && menu.slots.size() > OUTPUT) {
                Slot slot = menu.getSlot(OUTPUT);
                if (slot.index == OUTPUT && slot.container instanceof ResultContainer
                        && slot.container.getClass().getName().equals(MENU + "$2")
                        && slot.getClass().getName().equals(MENU + "$5")) {
                    menu.slots.set(OUTPUT, new TransmogResult(slot));
                }
            }
            return menu;
        });
    }

    private TransmogResult(Slot original) {
        super(original.container, original.getContainerSlot(), original.x, original.y);
        this.original = original;
        index = original.index;
    }

    @Override public boolean mayPlace(ItemStack stack) { return original.mayPlace(stack); }
    @Override public boolean mayPickup(Player player) { return original.mayPickup(player); }
    @Override public void onTake(Player player, ItemStack stack) { original.onTake(player, stack); }

    @Override public void set(ItemStack stack) {
        // Slot.set also calls setChanged, which asks Transmog to recalculate with
        // stale fuel and clears the result. Only this reconstructed client slot
        // applies the authoritative snapshot without that local crafting callback.
        container.setItem(getContainerSlot(), stack);
    }
}
