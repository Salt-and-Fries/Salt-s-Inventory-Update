package com.salts_inventory_update.compat.cyclops;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import java.util.function.Consumer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import org.cyclops.cyclopscore.inventory.container.ContainerExtended;
import org.cyclops.cyclopscore.inventory.slot.SlotExtended;

public final class CyclopsMenus {
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private CyclopsMenus() {}

    static void bind(String id, boolean openingData, Consumer<MenuType<AbstractContainerMenu>> controls) {
        var type = NativeMenuSupport.type(id);
        if (type == null || !BOUND.add(type)) return;
        NativeMenuSupport.bindNative(type, openingData, new DesktopMenuBindings.SlotAccess() {
            @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
            @Override public boolean allowsNativeGeometry(AbstractContainerMenu menu) {
                // Books and settings can have no machine slots. Readers, writers
                // and terminals also reposition their cells as the page changes.
                return menu instanceof ContainerExtended && switch (id) {
                    case "evilcraft:origins_of_darkness", "integrateddynamics:on_the_dynamics_of_integration",
                         "integrateddynamics:wrench_config", "integratedterminals:part_terminal_storage_item",
                         "integratedcrafting:part_interface_crafting_attuned_recipes",
                         "integratedcrafting:part_interface_crafting_attuned_offsets",
                         "integrateddynamics:part_reader", "integrateddynamics:part_writer",
                         "integrateddynamics:part_settings", "integrateddynamics:part_offset",
                         "integrateddynamics:aspect_settings", "integratedcrafting:part_interface_crafting_settings",
                         "integratedterminals:part_terminal_crafting_jobs", "integratedterminals:part_terminal_storage_part",
                         DynamicsMenus.PART_AMOUNT, DynamicsMenus.ITEM_AMOUNT, DynamicsMenus.PART_PLAN, DynamicsMenus.ITEM_PLAN,
                         "integrateddynamics:logic_programmer", "integrateddynamics:logic_programmer_portable" -> true;
                    default -> false;
                };
            }
            @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) {
                return slot instanceof SlotExtended extended && extended.isPhantom();
            }
        }, null);
        // Variables, cards and processor inputs have assigned positions.
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        CyclopsWire.buttons(type);
        controls.accept(type);
    }

    public static boolean registered(MenuType<?> type) {
        return BOUND.contains(type);
    }
}
