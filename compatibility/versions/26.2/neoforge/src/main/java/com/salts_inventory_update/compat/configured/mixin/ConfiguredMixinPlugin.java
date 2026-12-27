package com.salts_inventory_update.compat.configured.mixin;

import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.FMLLoader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** NeoForge moved its mod list and replaced its public constructor with a factory during 26.2. */
public final class ConfiguredMixinPlugin implements IMixinConfigPlugin {
    private static final String GUI = "net/neoforged/neoforge/client/gui/";
    private static final String OLD = GUI + "ModListScreen";
    private static final String CURRENT = GUI + "modlist/ModListScreen";
    private static final String SCREEN_ARG = "(Lnet/minecraft/client/gui/screens/Screen;)";

    @Override public boolean shouldApplyMixin(String target, String mixin) {
        var mods = FMLLoader.getCurrent().getLoadingModList();
        var file = mods == null ? null : mods.getModFileById("configured");
        return file != null && file.getMods().stream().anyMatch(mod ->
                mod.getModId().equals("configured") && mod.getVersion().toString().equals("2.7.5"));
    }

    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {
        // A constructor redirect would still need the removed type as its return value.
        // Replace only new ModListScreen(parent) immediately passed to Gui.setScreen.
        for (var method : node.methods) {
            if (!method.name.equals("onKeyPress")
                    || !method.desc.equals("(Lnet/neoforged/neoforge/client/event/InputEvent$Key;)V")) continue;
            var code = method.instructions;
            for (var instruction : code) {
                if (!(instruction instanceof TypeInsnNode create) || create.getOpcode() != Opcodes.NEW
                        || !create.desc.equals(OLD)
                        || !(create.getNext() instanceof InsnNode dup) || dup.getOpcode() != Opcodes.DUP
                        || !(dup.getNext() instanceof VarInsnNode parent) || parent.getOpcode() != Opcodes.ALOAD
                        || !(parent.getNext() instanceof MethodInsnNode init) || init.getOpcode() != Opcodes.INVOKESPECIAL
                        || !init.owner.equals(OLD) || !init.name.equals("<init>") || !init.desc.equals(SCREEN_ARG + "V")
                        || !(init.getNext() instanceof MethodInsnNode set) || set.getOpcode() != Opcodes.INVOKEVIRTUAL
                        || !set.owner.equals("net/minecraft/client/gui/Gui")
                        || !set.name.equals("setScreen") || !set.desc.equals(SCREEN_ARG + "V")) continue;
                code.remove(create);
                code.remove(dup);
                code.set(init, new MethodInsnNode(Opcodes.INVOKESTATIC, CURRENT, "create",
                        SCREEN_ARG + "L" + CURRENT + ";", false));
                return;
            }
        }
    }

    @Override public void onLoad(String name) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
