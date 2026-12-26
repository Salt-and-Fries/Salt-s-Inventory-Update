package com.salts_inventory_update.compat.toolbelt.mixin;

import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.FMLLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** The cache and write path below are specific to the 2.11.0 implementation. */
public final class ToolBeltMixinPlugin implements IMixinConfigPlugin {
    @Override public boolean shouldApplyMixin(String target, String mixin) {
        var mods = FMLLoader.getCurrent().getLoadingModList();
        var file = mods == null ? null : mods.getModFileById("toolbelt");
        return file != null && file.getMods().stream().anyMatch(mod ->
            mod.getModId().equals("toolbelt") && mod.getVersion().toString().equals("2.11.0"));
    }

    @Override public void onLoad(String name) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode node, String name, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String name, IMixinInfo info) {}
}

