package com.salts_inventory_update.compat.cupboard.mixin;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;

public final class CupboardMixinPlugin implements IMixinConfigPlugin {
    @Override public boolean shouldApplyMixin(String target, String mixin) {
        if (!CupboardRelease.affected()) return false;
        try {
            var type = MixinService.getService().getBytecodeProvider().getClassNode(target);
            for (var method : type.methods) {
                if (!method.name.equals("initloadAll") || !method.desc.equals("()V")) continue;
                for (var insn : method.instructions) {
                    if (insn.getOpcode() < 0) continue;
                    return insn instanceof FieldInsnNode read && read.getOpcode() == Opcodes.GETSTATIC
                            && read.owner.equals(type.name) && read.name.equals("initializedALl") && read.desc.equals("Z")
                            && executable(read.getNext()) instanceof JumpInsnNode jump && jump.getOpcode() == Opcodes.IFNE
                            && skipsReturn(jump);
                }
            }
            return false;
        } catch (ClassNotFoundException | IOException error) {
            throw new IllegalStateException("Cannot identify the Cupboard client registration guard", error);
        }
    }

    private static boolean skipsReturn(JumpInsnNode jump) {
        var exit = executable(jump.getNext());
        return exit != null && exit.getOpcode() == Opcodes.RETURN
                && executable(exit.getNext()) == executable(jump.label);
    }

    // The early return has its own line label in the published jars.
    private static AbstractInsnNode executable(AbstractInsnNode node) {
        while (node != null && node.getOpcode() < 0) node = node.getNext();
        return node;
    }

    @Override public void onLoad(String name) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
