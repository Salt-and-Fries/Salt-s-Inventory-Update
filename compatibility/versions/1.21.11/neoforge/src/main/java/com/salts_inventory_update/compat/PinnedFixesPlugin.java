package com.salts_inventory_update.compat;

import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.FMLLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class PinnedFixesPlugin implements IMixinConfigPlugin {
    @Override public boolean shouldApplyMixin(String target, String mixin) {
        if (!target.equals("de.nekeras.borderless.neoforge.client.gui.ConfigScreen")
                || !mixin.endsWith(".BorderlessScreenMixin")) return false;
        var mods = FMLLoader.getCurrent().getLoadingModList();
        var file = mods == null ? null : mods.getModFileById("borderlesswindow");
        return file != null && file.getMods().stream().anyMatch(mod ->
                "borderlesswindow".equals(mod.getModId()) && "1.21.11-1.7.6".equals(mod.getVersion().toString()));
    }
    @Override public void onLoad(String name) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
