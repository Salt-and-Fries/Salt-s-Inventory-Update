package com.salts_inventory_update.compat.crashutilities.mixin;

import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.FMLLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class CrashUtilitiesPlugin implements IMixinConfigPlugin {
    @Override public boolean shouldApplyMixin(String target, String mixin) {
        var mods = FMLLoader.getCurrent().getLoadingModList();
        if (mods == null) return false;
        boolean curios = mods.getModFileById("curios") != null;
        if (curios != mixin.endsWith(".InventoryRequestMixin")) return false;
        var file = mods.getModFileById("crashutilities");
        return file != null && file.getMods().stream().anyMatch(mod ->
                "crashutilities".equals(mod.getModId()) && "10.0.1".equals(mod.getVersion().toString()));
    }

    @Override public void onLoad(String name) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> targets, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode node, String name, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String name, IMixinInfo info) {}
}
