package com.salts_inventory_update.compat.nativewindows;

import com.direwolf20.laserio.common.containers.customslot.FilterBasicSlot;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import java.util.List;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;

/** The mod filter and basic filter share an editor. The chemical card is optional. */
public final class LaserMenus {
    static final String MOD = "laserio";
    static final List<String> EDITORS = List.of("laser_node", "card_item", "card_fluid", "card_chemical",
            "card_energy", "card_redstone", "filter_basic", "filter_count", "filter_nbt", "filter_tag", "card_holder");
    private static final RegistrationSet<MenuType<?>> INSTALLED = RegistrationSet.identity();

    private LaserMenus() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> install());
    }

    static String id(String name) { return MOD + ":" + name.replace("_", ""); }

    static void install() { CompatibilityRegistrations.register(MOD, LaserMenus::bind); }

    private static synchronized void bind() {
        var slots = new Slots(LaserMessages.inventory());
        for (String name : EDITORS) {
            var type = NativeMenuSupport.type(id(name));
            if (type == null || !INSTALLED.add(type)) continue;
            DesktopMenuBindings.register(type, slots, true, null, null, slots.owners());
            DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
            LaserMessages.bind(name, type);
        }
    }

    private record Slots(WrappedInventorySlots owners) implements DesktopMenuBindings.SlotAccess {
        @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
        @Override public boolean isPlayerInventorySlot(AbstractContainerMenu menu, Slot slot, Inventory player) {
            return owners.isPlayerInventorySlot(menu, slot, player);
        }
        @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) {
            return slot instanceof FilterBasicSlot;
        }
    }
}
