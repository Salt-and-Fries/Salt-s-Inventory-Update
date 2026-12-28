package com.salts_inventory_update.compat.nativewindows.fabric;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;

/** Only packaged on Fabric. Forge also compiles the shared native window plugin. */
public final class FabricWindowPlugin implements IMixinConfigPlugin {
    private static boolean release(String id, String version) {
        return FabricLoader.getInstance().getModContainer(id)
                .map(mod -> version.equals(mod.getMetadata().getVersion().getFriendlyString()))
                .orElse(false);
    }

    @Override public boolean shouldApplyMixin(String target, String mixin) {
        if (mixin.endsWith(".ModelFixMenuMixin")) {
            var loader = FabricLoader.getInstance();
            return loader.isModLoaded("modmenu") && loader.isModLoaded("yet_another_config_lib_v3")
                    && !loader.isModLoaded("yet-another-config-lib") && release("modelfix", "1.15");
        }
        if (mixin.endsWith(".IrisPackListMixin")) {
            if (!release("iris_search", "1.9.0-fabric") || !release("iris", "1.7.6+mc1.20.1")) return false;
            try {
                MixinService.getService().getBytecodeProvider().getClassNode(target);
                return true;
            } catch (ClassNotFoundException | IOException absent) {
                return false;
            }
        }
        return mixin.endsWith(".MemorySettingsReloadMixin") && release("memorysettings", "1.20.1-6.0");
    }

    @Override public void onLoad(String name) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
