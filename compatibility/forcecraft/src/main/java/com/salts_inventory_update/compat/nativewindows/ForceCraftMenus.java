package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import java.util.function.Consumer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;

/** The two pack generations use different opening buffers, always decoded by the publisher. */
enum ForceCraftMenus implements DesktopMenuBindings.SlotAccess {
    INFUSER("infuser"), ENGINE("force_engine"), FURNACE("force_furnace"),
    PACK("force_pack"), BELT("force_belt"), SPOILS("spoils_bag"), CARD("item_card"), TOOL("force");

    static final String MOD = "forcecraft";
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();
    final String id;

    ForceCraftMenus(String path) { id = MOD + ":" + path; }

    static void initialize(@Nullable Consumer<MenuType<AbstractContainerMenu>> card) {
        if (DesktopEnvironment.isModLoaded(MOD)) DesktopEnvironment.onServerStarting(server -> bind(card));
    }

    static void bind(@Nullable Consumer<MenuType<AbstractContainerMenu>> card) {
        CompatibilityRegistrations.register(MOD, () -> {
            for (var kind : values()) {
                var type = NativeMenuSupport.type(kind.id);
                if (type == null || !BOUND.add(type)) continue;
                NativeMenuSupport.bindNative(type, kind.requiresOpeningData(), kind, null);
                if (kind == CARD && card != null) card.accept(type);
            }
        });
    }

    // All factories accept an optional buffer. Only machines read a position
    // and the pack reads a row count. Forge still supplies an empty belt writer.
    boolean requiresOpeningData() {
        return this == INFUSER || this == ENGINE || this == FURNACE || this == PACK;
    }

    @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }

    @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) {
        return this == CARD && !(slot.container instanceof Inventory);
    }
}
