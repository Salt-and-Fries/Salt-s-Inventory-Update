package com.salts_inventory_update.client;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;

/** The client menu registry is frozen. Leave its constructors intact for native views. */
public final class DesktopMenuScreens {
    private DesktopMenuScreens() {}

    public static final Map<MenuType<?>, MenuScreens.ScreenConstructor<?, ?>> overrides = new ConcurrentHashMap<>();

    static MenuScreens.ScreenConstructor<?, ?> original(MenuType<?> type) {
        var key = BuiltInRegistries.MENU.getKey(type);
        return key == null ? null : BuiltInClientRegistries.MENU_SCREEN.getValue(key);
    }
}
