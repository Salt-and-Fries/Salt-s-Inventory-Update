package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopMenuFactories;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Spell cards, crystals and the extraction page belong to the original station. */
record SpellStationWindow(String path) implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    static void install() {
        if (!DesktopEnvironment.isModLoaded(SpellStations.MOD)) return;
        DesktopClientApi.onClientStarted(client -> DesktopEnvironment.registerIntegration(SpellStations.MOD, () -> {
            var type = NativeMenuSupport.type(SpellStations.menuId("scroll_forge"));
            if (type != null) DesktopMenuFactories.register(type,
                (minecraft, player, id, data) -> SpellStations.open(id, player, data));
        }));
        for (var path : SpellStations.PATHS)
            NativeWindowPolish.installTemplate(SpellStations.MOD, SpellStations.menuId(path),
                () -> new SpellStationWindow(path));
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        return context.originalTitle();
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        return switch (path) {
            case "arcane_anvil" -> {
                var anvil = DesktopNativeLayout.builder()
                    .keep("anvil", new DesktopWindowBounds(3, 3, 170, 67), 0, 0);
                // The right crystal extends into the title row. Erase only the localized label.
                int width = Math.min(125, context.minecraft().font.width(context.originalTitle()));
                if (width > 0) anvil.hide(new DesktopWindowBounds(48, 24, width, 10));
                yield anvil.build();
            }
            case "scroll_forge" -> DesktopNativeLayout.builder()
                .keep("forge", new DesktopWindowBounds(6, 14, 206, 58), 0, 0)
                .scrollable(false).build();
            case "inscription_table" -> DesktopNativeLayout.builder()
                .keep("inscription", new DesktopWindowBounds(7, 14, 161, 59), 0, 0)
                .hide(new DesktopWindowBounds(7, 72, 58, 1))
                .exterior("lore", new DesktopWindowBounds(176, 0, 80, 166), context.windowWidth(), 3)
                .scrollable(false).build();
            default -> throw new IllegalArgumentException(path);
        };
    }
}
