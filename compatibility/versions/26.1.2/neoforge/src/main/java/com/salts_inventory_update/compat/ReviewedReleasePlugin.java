package com.salts_inventory_update.compat;

import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.FMLLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** Gate the affected invocations before Mixin resolves the publisher's methods. */
public final class ReviewedReleasePlugin implements IMixinConfigPlugin {
    private static boolean release(String id, String version) {
        var mods = FMLLoader.getCurrent().getLoadingModList();
        var file = mods == null ? null : mods.getModFileById(id);
        return file != null && file.getMods().stream().anyMatch(mod ->
                mod.getModId().equals(id) && mod.getVersion().toString().equals(version));
    }

    @Override public boolean shouldApplyMixin(String target, String mixin) {
        if (mixin.endsWith(".DireFuelGaugeMixin") || mixin.endsWith(".DirePotionGaugeMixin")
                || mixin.endsWith(".DireFuelSlotMixin")) return release("justdirethings", "1.6.11");
        if (mixin.endsWith(".PollenSieveEntryMixin") || mixin.endsWith(".TreeGuideModelMixin"))
            return release("productivetrees", "26.1.2-1.3.1") && release("patchouli", "26.1-94");
        if (mixin.endsWith(".KubeStackMixin")) return release("kubejs", "26.1.2-8.0.9");
        if (mixin.endsWith(".LabelTextMixin")) return release("transfer_labels", "0.2.0");
        if (mixin.endsWith(".TankBucketMixin")) return release("titanium", "4.0.19");
        if (mixin.endsWith(".SushiBarrelMixin") || mixin.endsWith(".SushiCookerMixin") || mixin.endsWith(".SushiRollerMixin"))
            return !Boolean.getBoolean("salts_inventory_compat.disableSushiAccounting")
                    && release("titanium", "4.0.19") && release("sushigocrafting", "0.6.7");
        return true;
    }

    @Override public void onLoad(String name) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode node, String name, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String name, IMixinInfo info) {}
}

