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
        // Model Fix 1.21-1.6 bundles its YACL 3 screen, but the metadata
        // omits Mod Menu and its factory still tests for the YACL 2 id.
        if (loaded("minecraft", "1.21.1") && loaded("modelfix", "1.21-1.6")
                && FabricLoader.getInstance().isModLoaded("yet_another_config_lib_v3")) {
            return Map.of("salts_inventory_update", DesktopClientApi::createConfigScreen,
                    "modelfix", SaltsInventoryModMenu::modelSettings);
        }
        return Map.of("salts_inventory_update", DesktopClientApi::createConfigScreen);
    }

    private static boolean loaded(String id, String version) {
        return FabricLoader.getInstance().getModContainer(id)
                .map(mod -> mod.getMetadata().getVersion().getFriendlyString().equals(version))
                .orElse(false);
    }

    private static Screen modelSettings(Screen parent) {
        String pkg = "net.mehvahdjukaar.modelfix.";
        try {
            Object spec = Class.forName(pkg + "ModelFix").getField("config").get(null);
            return (Screen) Class.forName(pkg + "moonlight_configs.yacl.YACLCompat")
                    .getMethod("makeScreen", Screen.class, Class.forName(pkg + "moonlight_configs.fabric.FabricConfigSpec"))
                    .invoke(null, parent, spec);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot open Model Fix settings", failure);
        }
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
