package com.salts_inventory_update.compat.jewelry;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import io.redspace.ironsjewelry.block.jewelcrafting_station.JewelcraftingStationMenu;
import io.redspace.ironsjewelry.network.packets.SetJewelcraftingStationPattern;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Keep the publisher's recipe registry, unlocks, costs, workspace and result handling. */
public final class JewelryMenu {
    static final String MOD = "irons_jewelry";
    static final String MENU = MOD + ":jewelcrafting_station_menu";
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private JewelryMenu() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> register());
    }

    static synchronized void register() {
        DesktopEnvironment.registerIntegration(MOD, () -> {
            var type = NativeMenuSupport.type(MENU);
            if (type == null || !BOUND.add(type)) return;
            NativeMenuSupport.support(type, JewelcraftingStationMenu.class.getName(), false);
            DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
            DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> select = JewelryMenu::select;
            DesktopServerApi.registerNativePayload(type, SetJewelcraftingStationPattern.TYPE.id(), select);
        });
    }

    private static void select(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var player = context.player();
        if (!(context.menu() instanceof JewelcraftingStationMenu menu) || !context.visible()
                || player.isSpectator() || menu.containerId != context.sessionId()
                || DesktopSessions.activeNetworkMenu(player).orElse(null) != menu || !menu.stillValid(player)) return;
        var request = DesktopPayloadCodecs.decode(player.registryAccess(), SetJewelcraftingStationPattern.STREAM_CODEC,
            context.data());
        var pattern = request.patternDefinition();
        if (request.containerId() != menu.containerId || !pattern.isBound() || pattern.unwrapKey().isEmpty()) return;
        int parts = pattern.value().partTemplate().size();
        if (parts == 0 || parts > menu.workspaceSlots.size()) return;
        ((JewelryStation) menu).siu$selectPattern(context, pattern);
    }
}
