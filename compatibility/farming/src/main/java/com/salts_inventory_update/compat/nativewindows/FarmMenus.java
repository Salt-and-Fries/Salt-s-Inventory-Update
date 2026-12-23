package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import java.util.List;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;

public final class FarmMenus {
    private static final RegistrationSet<MenuType<?>> INSTALLED = RegistrationSet.identity();
    static final String MOD = "farmingforblockheads";
    static final String MARKET = MOD + ":market";
    static final String BIN = MOD + ":shipping_bin";
    static final String BARREL = MOD + ":fishing_barrel";

    private FarmMenus() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> CompatibilityRegistrations.register(MOD, FarmMenus::install));
    }

    static synchronized void install() {
        for (String id : List.of(BIN, BARREL)) {
            var type = NativeMenuSupport.type(id);
            if (type == null || !INSTALLED.add(type)) continue;
            NativeMenuSupport.bindNative(type, false);
            DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        }
        var market = NativeMenuSupport.type(MARKET);
        if (market == null || !INSTALLED.add(market)) return;
        NativeMenuSupport.bindNative(market, true, new DesktopMenuBindings.SlotAccess() {
            @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }

            @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) {
                return listing(slot.index);
            }
        }, null);
        DesktopMenuBindings.registerStorage(market, (menu, slot) -> false);
        MarketSessions.bind(market);
    }

    public static boolean listing(int index) { return index >= 2 && index < 14; }
}
