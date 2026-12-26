package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import de.maxhenkel.easyvillagers.gui.AutoTraderContainer;
import java.util.List;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.MenuType;

public final class VillagerMenus {
    private static final RegistrationSet<MenuType<?>> INSTALLED = RegistrationSet.identity();
    static final String MOD = "easy_villagers";
    static final String AUTO = MOD + ":auto_trader";
    static final String VIEWER = MOD + ":inventory_viewer";
    static final String OUTPUT = MOD + ":output";
    static final List<String> PROCESSORS = List.of(MOD + ":breeder", MOD + ":converter", MOD + ":incubator");

    private VillagerMenus() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> CompatibilityRegistrations.register(MOD, VillagerMenus::install));
    }

    static synchronized void install() {
        for (var id : PROCESSORS) bind(id);
        bind(VIEWER);
        bind(OUTPUT);
        bind(AUTO);
        if (!INSTALLED.add(MenuType.MERCHANT)) return;
        // The publisher looks up the vanilla menu on the player. Scope that lookup
        // to this exact session, including the corresponding offers response.
        DesktopServerApi.registerPayload(MenuType.MERCHANT, VillagerVersion.CYCLE, context -> {
            var menu = context.menu();
            if (!context.visible() || context.player().isSpectator() || context.data().length != 0
                    || menu.getTraderXp() > 0 || menu.getSlot(2).hasItem()) return;
            DesktopSessions.withSessionTransition(context.player(), context.sessionId(),
                    () -> VillagerVersion.cycle(context.player()));
            context.broadcastChanges();
        });
    }

    private static void bind(String id) {
        var type = NativeMenuSupport.type(id);
        if (type == null || !INSTALLED.add(type)) return;
        if (AUTO.equals(id)) {
            NativeMenuSupport.bindNative(type, false, new DesktopMenuBindings.SlotAccess() {
                @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }

                @Override public int clientDataValue(AbstractContainerMenu menu, int index, DataSlot slot) {
                    // FIELDS.get(0) requires the server trader. FIELDS.set(0, value)
                    // synchronizes the client lock as value == 0.
                    if (index == 0 && menu instanceof AutoTraderContainer trader) return trader.isLocked() ? 0 : 1;
                    return slot.get();
                }
            }, null);
        } else NativeMenuSupport.bindNative(type, VIEWER.equals(id));
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        if (!AUTO.equals(id)) return;
        DesktopServerApi.registerNativePayload(type, VillagerVersion.SELECT, context -> {
            if (!context.visible() || context.player().isSpectator()
                    || !(context.menu() instanceof AutoTraderContainer menu)) return;
            var trader = menu.getTrader();
            byte[] data = context.data();
            if (trader == null || data.length != 1) return;
            switch (data[0]) {
                case 0 -> trader.prevTrade();
                case 1 -> trader.nextTrade();
                default -> { return; }
            }
            context.broadcastChanges();
        });
    }
}
