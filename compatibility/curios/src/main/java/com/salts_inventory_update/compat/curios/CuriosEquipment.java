package com.salts_inventory_update.compat.curios;

import com.salts_inventory_update.api.desktop.DesktopExternalItemSources;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import com.salts_inventory_update.compat.nativewindows.PortableStationSources;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

/** Reserve the exact equipped item. Matching copies in other groups are independent. */
public final class CuriosEquipment {
    private CuriosEquipment() {}

    /** Native menus may send only a hand or bag kind. Authenticate the exact equipment on the server. */
    static void register(String mod, String... paths) {
        if (!DesktopEnvironment.isModLoaded(mod)) return;
        DesktopEnvironment.registerIntegration(mod, () -> {
            for (var path : paths) {
                var type = NativeMenuSupport.type(mod + ":" + path);
                if (type != null) DesktopExternalItemSources.register(type, CuriosEquipment::lease);
            }
        });
    }

    private static DesktopExternalItemSources.Lease lease(Player player, AbstractContainerMenu menu) {
        if (!(player instanceof ServerPlayer owner) || DesktopMenuBindings.itemSourceSlot(menu) >= 0) return null;
        return acquire(player, ((DesktopNativeItemSource) menu).desktopSourceItem(owner));
    }

    static DesktopExternalItemSources.Lease acquire(Player player, ItemStack source) {
        var lease = acquireIfEquipped(player, source);
        if (lease == null) throw new IllegalStateException("Source item is no longer equipped");
        return lease;
    }

    /** Some menu locators can also address non-Curios inventories. Claim only an exact match. */
    public static DesktopExternalItemSources.Lease acquireIfEquipped(Player player, ItemStack source) {
        var slot = find(player, source);
        if (slot == null) return null;
        return CurioItemSources.acquire(player, slot.group(), slot.index(),
                () -> slot.valid().getAsBoolean() && slot.current().get() == source && !source.isEmpty());
    }

    static void registerStations() {
        if (DesktopEnvironment.isModLoaded("crafting_on_a_stick")) {
            DesktopEnvironment.registerIntegration("crafting_on_a_stick",
                    () -> PortableStationSources.install(CuriosEquipment::find));
        }
    }

    private static CurioItemSources.Slot find(Player player, ItemStack source) {
        if (source.isEmpty()) return null;
        var groups = CuriosApi.getCuriosInventory(player).map(inv -> inv.getCurios()).orElse(Map.of());
        for (var group : groups.values()) {
            var handler = group.getStacks();
            for (int i = 0; i < handler.getSlots(); i++) {
                if (handler.getStackInSlot(i) != source) continue;
                int index = i;
                String key = group.getIdentifier();
                return new CurioItemSources.Slot(key, index, () -> handler.getStackInSlot(index), () -> {
                    var active = CuriosDesktopMenu.group(player, key);
                    return active != null && active.getStacks() == handler && index < handler.getSlots();
                });
            }
        }
        return null;
    }
}
