package com.salts_inventory_update.compat.modmenu;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.Screen;

public final class SaltsInventoryModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return DesktopClientApi::createConfigScreen;
    }

    @Override
    public Map<String, ConfigScreenFactory<?>> getProvidedConfigScreenFactories() {
        // On Fabric 1.21.11 ExoConfig 0.3.0 only logs Sky Aesthetics' registration.
        // Newer releases populate Mod Menu themselves.
        if (loaded("sky_aesthetics", "2.0.16-alpha") && loaded("exoconfig", "0.3.0")
                && loaded("minecraft", "1.21.11")) {
            return Map.of("salts_inventory_update", DesktopClientApi::createConfigScreen,
                    "sky_aesthetics", SaltsInventoryModMenu::skySettings);
        }
        return Map.of("salts_inventory_update", DesktopClientApi::createConfigScreen);
    }

    private static boolean loaded(String id, String version) {
        return FabricLoader.getInstance().getModContainer(id)
                .map(mod -> mod.getMetadata().getVersion().getFriendlyString().equals(version))
                .orElse(false);
    }

    private static Screen skySettings(Screen parent) {
        try {
            Object config = Class.forName("fr.tathan.SkyAesthetics").getField("CONFIG").get(null);
            return (Screen) Class.forName("fr.tathan.exoconfig.client.screen.ConfigScreen")
                    .getConstructor(Screen.class, Object.class).newInstance(parent, config);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot open Sky Aesthetics settings", failure);
        }
    }
}
