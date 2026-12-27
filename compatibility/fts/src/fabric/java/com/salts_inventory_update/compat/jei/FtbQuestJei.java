package com.salts_inventory_update.compat.jei;

import com.salts_inventory_update.compat.ResourceIds;
import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.IModPlugin;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.ResourceLocation;

/** Fabric XMod 2.1.3 ships the plugin but declares only its REI entrypoint. */
public final class FtbQuestJei {
    private static final String MOD = "ftbxmodcompat";
    private static final String PLUGIN = "dev.ftb.mods.ftbxmodcompat.ftbquests.jei.FTBQuestsJEIIntegration";
    private static final ResourceLocation UID = ResourceIds.of(MOD, "ftbquests_jei");

    private FtbQuestJei() {}

    public static List<IModPlugin> discover(List<IModPlugin> plugins) {
        var loader = FabricLoader.getInstance();
        var mod = loader.getModContainer(MOD).orElse(null);
        if (mod == null || !loader.isModLoaded("ftbquests")
                || !"2.1.3".equals(mod.getMetadata().getVersion().getFriendlyString())
                || mod.findPath(PLUGIN.replace('.', '/') + ".class").isEmpty()) return plugins;
        if (loader.getEntrypointContainers("jei_mod_plugin", IModPlugin.class).stream()
                .anyMatch(entry -> MOD.equals(entry.getProvider().getMetadata().getId()))) return plugins;
        try {
            var provider = Class.forName(PLUGIN, false, FtbQuestJei.class.getClassLoader());
            return appendMissing(plugins, provider.asSubclass(IModPlugin.class));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot register XMod 2.1.3's FTB Quests JEI plugin", failure);
        }
    }

    static List<IModPlugin> appendMissing(List<IModPlugin> plugins, Class<? extends IModPlugin> provider)
            throws ReflectiveOperationException {
        if (plugins.stream().anyMatch(plugin -> provider.isInstance(plugin) || UID.equals(plugin.getPluginUid())))
            return plugins;
        var publisher = provider.getConstructor().newInstance();
        if (!UID.equals(publisher.getPluginUid())) return plugins;
        var result = new ArrayList<>(plugins);
        result.add(publisher);
        return result;
    }
}
