package com.salts_inventory_update.compat.advancedperipherals.mixin;

import java.util.List;
import java.util.Set;
import net.minecraftforge.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** 0.7.48r lacks the owner update and clear paths present in the 1.21.1 release. */
public final class ManagerSyncPlugin implements IMixinConfigPlugin {
    static final String MANAGER = "de.srendi.advancedperipherals.common.blocks.blockentities.InventoryManagerEntity";
    static final String CLEARED = "siu:owner_cleared";

    @Override public boolean shouldApplyMixin(String target, String mixin) {
        var mods = LoadingModList.get();
        return mods != null && mods.getMods().stream().anyMatch(mod -> "advancedperipherals".equals(mod.getModId())
                && "0.7.48r".equals(mod.getVersion().toString()));
    }
    @Override public void onLoad(String name) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
