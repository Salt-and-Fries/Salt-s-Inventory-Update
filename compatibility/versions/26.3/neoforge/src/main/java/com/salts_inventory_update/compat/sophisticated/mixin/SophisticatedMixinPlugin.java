package com.salts_inventory_update.compat.sophisticated.mixin;

import com.salts_inventory_update.compat.sophisticated.SophisticatedSaddleGuard;
import java.util.List;
import java.util.Set;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import net.neoforged.fml.loading.FMLLoader;

/** Keeps the optional mixin set completely dormant when neither Sophisticated mod is installed. */
public final class SophisticatedMixinPlugin implements IMixinConfigPlugin {
    private boolean enabled;
    private boolean backpacksEnabled;
    private boolean storageEnabled;
    private boolean repairSaddle;

    @Override
    public void onLoad(String mixinPackage) {
        var mods = FMLLoader.getCurrent().getLoadingModList();
        this.backpacksEnabled = mods != null && mods.getModFileById("sophisticatedbackpacks") != null;
        this.storageEnabled = mods != null && mods.getModFileById("sophisticatedstorage") != null;
        this.enabled = this.backpacksEnabled || this.storageEnabled;
        var motion = this.storageEnabled ? mods.getModFileById("sophisticatedstorageinmotion") : null;
        this.repairSaddle = motion != null && SophisticatedSaddleGuard.needed(motion.getFile().getContents());
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.endsWith(".MovingSaddleSlotMixin")) {
            return this.repairSaddle;
        }
        if (mixinClassName.endsWith(".SophisticatedEscapeMixin")) {
            if (targetClassName.endsWith(".DecorationTableScreen")) return this.storageEnabled;
            if (targetClassName.endsWith(".BackpackScreen")) return this.backpacksEnabled;
            return this.enabled;
        }
        if (mixinClassName.endsWith(".BackpackContextItemAccessor")
            || mixinClassName.endsWith(".ServerGamePacketListenerItemLockMixin")) {
            return this.backpacksEnabled;
        }
        if (mixinClassName.endsWith(".SophisticatedStorageOpenersMixin")
            || mixinClassName.endsWith(".DecorationTableScreenMixin")
            || mixinClassName.endsWith(".DecorationTablePictureMixin")
            || mixinClassName.endsWith(".StorageBlockPictureMixin")) {
            return this.storageEnabled;
        }
        return this.enabled;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
