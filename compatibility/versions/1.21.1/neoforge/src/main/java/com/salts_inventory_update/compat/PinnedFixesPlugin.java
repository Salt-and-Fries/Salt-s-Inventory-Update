package com.salts_inventory_update.compat;

import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** Apply upstream corrections only on releases that reproduce the defect. */
public final class PinnedFixesPlugin implements IMixinConfigPlugin {
    @Override public boolean shouldApplyMixin(String target, String mixin) {
        if (mixin.endsWith(".GlassBootsTextMixin")) return installed("restrictions", "1.21-7.0.3");
        if (mixin.endsWith(".BorderlessScreenMixin"))
            return target.equals("de.nekeras.borderless.neoforge.client.gui.ConfigScreen")
                    && installed("borderlesswindow", "1.21.1-1.7.5_1");
        if (mixin.endsWith(".ReactorSnapshotMixin")) return installed("modern_industrialization", "2.5.14");
        if (mixin.endsWith(".DireFuelGaugeMixin") || mixin.endsWith(".DirePotionGaugeMixin"))
            return installed("justdirethings", "1.5.7");
        if (mixin.endsWith(".InfusingCategoryMixin")) return installed("undergarden", "0.9.7")
                && LoadingModList.get().getModFileById("jei") != null;
        if (mixin.endsWith(".FluxNameMixin")) return installed("fluxnetworks", "8.0.0");
        if (mixin.endsWith(".NiardRangeMixin")) return installed("enderio", "8.2.15-beta");
        if (mixin.endsWith(".InventoryRequestMixin")) return installed("crashutilities", "9.0.4")
                && LoadingModList.get().getModFileById("curios") != null;
        if (mixin.endsWith(".OfflineInventoryMixin")) return installed("crashutilities", "9.0.4")
                && LoadingModList.get().getModFileById("curios") == null;
        return true;
    }

    private static boolean installed(String id, String version) {
        var mods = LoadingModList.get();
        if (mods == null) return false;
        var file = mods.getModFileById(id);
        return file != null && file.getMods().stream().anyMatch(mod ->
                id.equals(mod.getModId()) && version.equals(mod.getVersion().toString()));
    }

    @Override public void onLoad(String name) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> targets, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode node, String name, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String name, IMixinInfo info) {}
}
