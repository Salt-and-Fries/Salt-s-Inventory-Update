package com.salts_inventory_update.compat.steves;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import vswe.stevescarts.containers.ContainerBase;
import vswe.stevescarts.containers.slots.SlotFake;

public final class SteveMenus implements DesktopServerWindowHandler<AbstractContainerMenu, Void> {
    static final String MOD = "stevescarts";
    static final List<String> MENUS = List.of("cart_assembler", "cargo_manager", "cargo_liquid", "upgrade", "minecart");
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private SteveMenus() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> bind());
    }

    static void bind() {
        CompatibilityRegistrations.register(MOD, () -> {
            for (var name : MENUS) {
                var type = NativeMenuSupport.type(MOD + ":" + name);
                if (type == null || !BOUND.add(type)) continue;
                // Each factory reads either block coordinates or a vehicle ID.
                NativeMenuSupport.bindNative(type, true, new DesktopMenuBindings.SlotAccess() {
                    @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
                    @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) {
                        return slot instanceof SlotFake;
                    }
                }, null);
                DesktopServerApi.registerWindow(type, new SteveMenus());
            }
        });
    }

    @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
        return menu instanceof ContainerBase;
    }

    @Override public boolean usesNativeOpening() { return true; }
    @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }
}
