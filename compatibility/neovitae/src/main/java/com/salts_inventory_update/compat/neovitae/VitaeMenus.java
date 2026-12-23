package com.salts_inventory_update.compat.neovitae;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import java.util.List;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;

public final class VitaeMenus implements DesktopMenuBindings.SlotAccess,
        DesktopServerWindowHandler<AbstractContainerMenu, Void> {
    static final String MOD = "neovitae";
    static final String ROOT = "com.breakinblocks.neovitae.common.";
    static final List<String> MACHINES = List.of("arc_menu", "hellfire_forge", "teleposer", "tabula_vitae",
            "sanguine_crafter", "routing_node", "master_routing_node", "spirit_cache", "sigil_holding");
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();
    private static final VitaeMenus ACCESS = new VitaeMenus();

    private VitaeMenus() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> bind());
    }

    static void bind() {
        CompatibilityRegistrations.register(MOD, () -> {
            for (String name : MACHINES) {
                var type = NativeMenuSupport.type(MOD + ":" + name);
                if (type == null || !BOUND.add(type)) continue;
                NativeMenuSupport.bindNative(type, true, ACCESS, null);
                DesktopMenuBindings.registerStorage(type, (menu, slot) -> name.equals("spirit_cache") && slot.index < 27);
                DesktopServerApi.registerWindow(type, ACCESS);
                VitaeActions.install(type, name);
            }
        });
    }

    @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
    @Override public boolean usesNativeOpening() { return true; }
    @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }

    @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) {
        String type = slot.getClass().getName();
        return type.equals(ROOT + "menu.AbstractGhostMenu$GhostSlot")
                || type.equals(ROOT + "menu.RoutingNodeMenu$GhostSlot");
    }
}
