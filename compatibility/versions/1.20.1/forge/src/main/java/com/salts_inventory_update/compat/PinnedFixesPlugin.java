package com.salts_inventory_update.compat;

import java.util.List;
import java.util.Set;
import net.minecraftforge.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** Apply upstream corrections only on releases that reproduce the defect. */
public final class PinnedFixesPlugin implements IMixinConfigPlugin {
    @Override public boolean shouldApplyMixin(String target, String mixin) {
        var mods = LoadingModList.get();
        if (mixin.endsWith(".GlassBootsTextMixin")) return mods != null
                && mods.getMods().stream().anyMatch(mod -> "restrictions".equals(mod.getModId())
                && "1.20-6.0.3".equals(mod.getVersion().toString()));
        if (mixin.endsWith(".BorderlessScreenMixin"))
            return target.equals("de.nekeras.borderless.client.gui.ConfigScreen") && mods != null
                    && mods.getMods().stream().anyMatch(mod -> "borderlesswindow".equals(mod.getModId())
                    && "1.20-1.6.0".equals(mod.getVersion().toString()));
        return mixin.endsWith(".FluxNameMixin") && mods != null
                && mods.getMods().stream().anyMatch(mod -> "fluxnetworks".equals(mod.getModId())
                && "7.2.1.15".equals(mod.getVersion().toString()));
    }
    @Override public void onLoad(String name) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
