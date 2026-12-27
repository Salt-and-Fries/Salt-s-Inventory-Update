package com.salts_inventory_update.compat.nativewindows.mixin;

import static org.junit.jupiter.api.Assertions.*;
import static org.objectweb.asm.Opcodes.*;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.tree.*;

class BatPatchGuardTest {
    private static final String PATCH = "net/minecraft/core/component/DataComponentPatch";
    private static final String PARAMETER = "(Lnet/minecraft/core/component/DataComponentType;)";
    private static final String MIXIN = "com.salts_inventory_update.compat.nativewindows.mixin.BatPatchGuardMixin";

    private static ClassNode handler() {
        var node = new ClassNode();
        node.name = "dev/latvian/mods/betteradvancedtooltips/BATClientEventHandler";
        var method = new MethodNode(ACC_PUBLIC | ACC_STATIC, "onItemTooltip",
                "(Lnet/neoforged/neoforge/event/entity/player/ItemTooltipEvent;)V", null, null);
        var code = method.instructions;
        var end = new LabelNode();
        code.add(read());
        code.add(new VarInsnNode(ASTORE, 11));
        code.add(new MethodInsnNode(INVOKEVIRTUAL, "net/minecraft/world/item/ItemStack", "getPrototype",
                "()Lnet/minecraft/core/component/DataComponentMap;", false));
        code.add(read());
        code.add(new JumpInsnNode(IFNONNULL, end));
        code.add(end);
        node.methods.add(method);
        return node;
    }

    private static MethodInsnNode read() {
        return new MethodInsnNode(INVOKEVIRTUAL, PATCH, "getPatch", PARAMETER + "Ljava/lang/Object;", false);
    }

    @Test void onlyReplacesMembershipCheckInsideThePrototypeLoop() {
        var node = handler();
        var code = node.methods.getFirst().instructions;
        var plugin = new NativeWindowsMixinPlugin();
        plugin.preApply(node.name, node, MIXIN, null);
        plugin.preApply(node.name, node, MIXIN, null);
        var value = assertInstanceOf(MethodInsnNode.class, code.get(0));
        assertEquals("getPatch", value.name);
        assertEquals(PARAMETER + "Ljava/lang/Object;", value.desc);
        var check = assertInstanceOf(MethodInsnNode.class, code.get(3));
        assertEquals("isPatched", check.name);
        assertEquals(PARAMETER + "Z", check.desc);
        var branch = assertInstanceOf(JumpInsnNode.class, check.getNext());
        assertEquals(IFNE, branch.getOpcode());
        assertSame(code.getLast(), branch.label);
    }

    @Test void respectsUpstreamFixesAndUnrelatedReads() {
        var plugin = new NativeWindowsMixinPlugin();
        var node = handler();
        var code = node.methods.getFirst().instructions;
        var predicate = (MethodInsnNode) code.get(3);
        var branch = (JumpInsnNode) code.get(4);
        var prototype = (MethodInsnNode) code.get(2);
        plugin.preApply(node.name, node, "other.Mixin", null);
        assertEquals(IFNONNULL, branch.getOpcode());
        prototype.name = "other";
        plugin.preApply(node.name, node, MIXIN, null);
        assertEquals(IFNONNULL, branch.getOpcode());
        prototype.name = "getPrototype";
        branch.setOpcode(IFNULL);
        plugin.preApply(node.name, node, MIXIN, null);
        assertEquals(IFNULL, branch.getOpcode());
        branch.setOpcode(IFNONNULL);
        code.insertBefore(predicate, new MethodInsnNode(INVOKEVIRTUAL, PATCH, "isPatched", PARAMETER + "Z", false));
        plugin.preApply(node.name, node, MIXIN, null);
        assertEquals("getPatch", predicate.name);
        assertEquals(IFNONNULL, branch.getOpcode());
    }
}
