package com.salts_inventory_update.compat.fieldnet;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import com.salts_inventory_update.compat.nativewindows.WrappedInventorySlots;
import dev.su5ed.mffs.menu.FortronMenu;
import dev.su5ed.mffs.network.SetItemInSlotPacket;
import dev.su5ed.mffs.network.ToggleModePacket;
import dev.su5ed.mffs.util.inventory.SlotInventoryFilter;
import java.util.List;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

/** Only the five consoles use FortronMenu's inventory, filter and advancement contract. */
public final class FieldMenus {
    static final List<String> IDS = List.of("mffs:coercion_deriver", "mffs:fortron_capacitor",
            "mffs:projector", "mffs:biometric_identifier", "mffs:interdiction_matrix");

    private FieldMenus() {}

    public static void bind(WrappedInventorySlots owners) {
        var slots = new DesktopMenuBindings.SlotAccess() {
            @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
            @Override public boolean isPlayerInventorySlot(AbstractContainerMenu menu, Slot slot, Inventory inventory) {
                return owners.isPlayerInventorySlot(menu, slot, inventory);
            }
            @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) {
                return slot instanceof SlotInventoryFilter;
            }
        };
        for (String id : IDS) {
            var type = NativeMenuSupport.type(id);
            if (type == null) continue;
            DesktopMenuBindings.register(type, slots, true, null, null, owners);
            DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
            FieldWire.install(type);
        }
    }

    static void handle(DesktopServerPayloadContext<AbstractContainerMenu> context, Object packet) {
        var player = context.player();
        if (!context.visible() || player.isSpectator() || !(context.menu() instanceof FortronMenu<?> menu)
                || !menu.stillValid(player)) return;
        if (packet instanceof ToggleModePacket toggle && menu.blockEntity.getBlockPos().equals(toggle.pos())) {
            // The normal handler also awards the advancement via player.containerMenu.
            menu.blockEntity.setActive(toggle.active());
            menu.triggerMenuAdvancement();
        } else if (packet instanceof SetItemInSlotPacket sample && !sample.stack().isEmpty()
                && sample.slot() >= 0 && sample.slot() < menu.slots.size()
                && menu.getSlot(sample.slot()) instanceof SlotInventoryFilter filter && filter.isActive()) {
            filter.set(sample.stack().copyWithCount(1));
        } else {
            context.reject("Invalid MFFS console action");
            return;
        }
        context.broadcastChanges();
    }
}
