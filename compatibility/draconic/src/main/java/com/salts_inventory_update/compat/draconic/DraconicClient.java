package com.salts_inventory_update.compat.draconic;

import com.brandon3055.draconicevolution.client.gui.DisenchanterGui;
import com.brandon3055.draconicevolution.client.gui.EnergyTransfuserGui;
import com.brandon3055.draconicevolution.client.gui.FlowGateGui;
import com.brandon3055.draconicevolution.client.gui.GeneratorGui;
import com.brandon3055.draconicevolution.inventory.DisenchanterMenu;
import com.brandon3055.draconicevolution.inventory.FlowGateMenu;
import com.brandon3055.draconicevolution.inventory.GeneratorMenu;
import com.brandon3055.draconicevolution.inventory.TransfuserMenu;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class DraconicClient {
    private DraconicClient() {}

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> {
            DraconicMachines.register();
            DesktopEnvironment.registerIntegration(DraconicMachines.MOD, () -> {
                install(DraconicMachines.FLOW_GATE, 84, (menu, player, title) -> new DraconicWindow<>(
                        (FlowGateMenu) menu, player, title, new FlowGateGui()));
                install(DraconicMachines.GENERATOR, 84, (menu, player, title) -> new DraconicWindow<>(
                        (GeneratorMenu) menu, player, title, new GeneratorGui()));
                install(DraconicMachines.TRANSFUSER, 122, (menu, player, title) -> new DraconicWindow<>(
                        (TransfuserMenu) menu, player, title, new EnergyTransfuserGui()));
                install(DraconicMachines.DISENCHANTER, 87, (menu, player, title) -> new DraconicWindow<>(
                        (DisenchanterMenu) menu, player, title, new DisenchanterGui()));
            });
        });
    }

    private static void install(String key, int height, DesktopClientApi.NativeScreenFactory<AbstractContainerMenu> create) {
        var type = NativeMenuSupport.type(key);
        if (type == null) return;
        DesktopClientApi.registerNativeScreen(type, create);
        NativeWindowPolish.install(DraconicMachines.MOD, key, view -> {
            var image = view.imageBounds();
            return DesktopNativeLayout.builder()
                    .keep("machine", new DesktopWindowBounds(0, 0, image.width(), height), 0, 0)
                    .keep("rim", new DesktopWindowBounds(0, image.height() - 4, image.width(), 4), 0, height)
                    .build();
        }, true, 0);
    }
}
