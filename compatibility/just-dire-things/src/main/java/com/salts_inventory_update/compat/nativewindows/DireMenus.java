package com.salts_inventory_update.compat.nativewindows;

import com.direwolf20.justdirethings.common.containers.slots.FilterBasicSlot;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.SaltsInventoryCompatibilityNeoForge;
import java.util.List;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;

/** Renderer-free menu and slot bindings for both pack releases. */
public final class DireMenus {
    static final String MOD = "justdirethings";
    static final List<String> BLOCKS = List.of("blockbreakert1", "blockbreakert2", "blockplacert1", "blockplacert2",
            "blockswappert1", "blockswappert2", "clickert1", "clickert2", "droppert1", "droppert2", "energytransmitter",
            "experienceholder", "fluidcollectort1", "fluidcollectort2", "fluidplacert1", "fluidplacert2", "generatort1",
            "generatorfluidt1", "inventory_holder", "itemcollector", "paradoxmachine", "playeraccessor", "sensort1", "sensort2");
    static final List<String> ITEMS = List.of("fuel_canister", "pocket_generator", "potion_canister", "tool_settings");
    private static final RegistrationSet<MenuType<?>> INSTALLED = RegistrationSet.identity();

    private DireMenus() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> install());
    }

    static String id(String key) {
        return MOD + ":" + switch (key) {
            case "fuel_canister", "pocket_generator" -> key.replace("_", "");
            case "tool_settings" -> key;
            case "itemcollector" -> "item_collector_container";
            default -> key.replace("_", "") + "_container";
        };
    }

    static void install() {
        CompatibilityRegistrations.register(MOD, () -> {
            for (String key : BLOCKS) bind(key);
            for (String key : ITEMS) bind(key);
        });
    }

    private static synchronized void bind(String key) {
        var type = NativeMenuSupport.type(id(key));
        if (type == null || !INSTALLED.add(type)) return;
        var slots = new Slots(SaltsInventoryCompatibilityNeoForge.ITEM_SLOTS);
        DesktopMenuBindings.register(type, slots, !key.equals("tool_settings"), null, null, slots.owners());
        // No bulk sorting. Even Inventory Holder binds each cell to a physical player slot.
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        DireMessages.bind(key, type);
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
