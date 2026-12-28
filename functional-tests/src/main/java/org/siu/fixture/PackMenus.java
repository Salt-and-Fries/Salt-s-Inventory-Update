package org.siu.fixture;

import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;

/** Snapshot the actual post-registration menu table, including script-added
 * types and factories registered by a mod other than the menu's owner.
 * Never invoke a constructor with invented opening data. */
public final class PackMenus {
    private PackMenus() { }

    public static void record(Path directory, String version) {
        var menus = new TreeMap<String, String>();
        for (var menu : BuiltInRegistries.MENU)
            menus.put(BuiltInRegistries.MENU.getKey(menu).toString(), "");
        try {
            var environment = Class.forName("net.neoforged.fml.loading.FMLEnvironment");
            boolean production = version.equals("1.21.1") ? environment.getField("production").getBoolean(null)
                    : (boolean) environment.getMethod("isProduction").invoke(null);
            if (!production) throw new IllegalStateException("Full packs require the production NeoForge client");
            System.out.println("SIU_PACK NeoForge production=true");
            for (var field : MenuScreens.class.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers()) || !Map.class.isAssignableFrom(field.getType())) continue;
                field.setAccessible(true);
                if (!(field.get(null) instanceof Map<?, ?> registrations)) continue;
                registrations.forEach((key, factory) -> {
                    if (!(key instanceof MenuType<?> menu) || factory == null) return;
                    var id = BuiltInRegistries.MENU.getKey(menu);
                    // Lambda class names contain a per-process address. Its nest host
                    // identifies the registering class deterministically in both runs.
                    if (id != null) menus.put(id.toString(), factory.getClass().getNestHost().getName());
                });
            }
            if (menus.getOrDefault("minecraft:furnace", "").isEmpty())
                throw new IllegalStateException("No vanilla furnace screen in menu registry");
            Files.createDirectories(directory);
            Files.writeString(directory.resolve("pack-menus.json"), new GsonBuilder().setPrettyPrinting().create().toJson(menus));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Minecraft menu registry", failure);
        } catch (IOException failure) {
            throw new UncheckedIOException(failure);
        }
    }
}
