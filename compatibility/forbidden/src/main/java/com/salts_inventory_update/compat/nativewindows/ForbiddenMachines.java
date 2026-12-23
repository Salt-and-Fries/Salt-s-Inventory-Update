package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.RegistrationSet;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;

/** Loaded only by the Forge/NeoForge entry points after Forbidden & Arcanus. */
public final class ForbiddenMachines {
    static final String MOD = "forbidden_arcanus";
    static final String FORGE = MOD + ":hephaestus_forge";
    static final String CLIBANO = MOD + ":clibano";
    static final String WAND = MOD + ":wand_desk";
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private ForbiddenMachines() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> register());
    }

    static void register() {
        DesktopEnvironment.registerIntegration(MOD, ForbiddenVersion::register);
    }

    static MenuType<AbstractContainerMenu> bind(String id, boolean opening, WrappedInventorySlots wrapped) {
        var type = NativeMenuSupport.type(id);
        if (type == null || !BOUND.add(type)) return null;
        if (wrapped == null) NativeMenuSupport.bindNative(type, opening);
        else DesktopMenuBindings.register(type, ValhelsiaPlayerSlots.INSTANCE, opening, null, null, wrapped);
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        return type;
    }

    // Through 1.21.1 Valhelsia supplies a combined PlayerInvWrapper, not
    // the Inventory instance. These two machines append an ordered 27+9
    // block. Check both the index in the menu and its inventory mapping.
    private enum ValhelsiaPlayerSlots implements DesktopMenuBindings.SlotAccess {
        INSTANCE;
        @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
        @Override public boolean isPlayerInventorySlot(AbstractContainerMenu menu, Slot slot, Inventory player) {
            int rowIndex = slot.index - (menu.slots.size() - 36);
            return rowIndex >= 0 && rowIndex < 36 && slot.getContainerSlot() == (rowIndex + 9) % 36;
        }
    }
}
