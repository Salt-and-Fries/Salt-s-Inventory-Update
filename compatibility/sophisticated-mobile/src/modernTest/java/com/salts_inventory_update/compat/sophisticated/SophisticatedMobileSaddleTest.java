package com.salts_inventory_update.compat.sophisticated;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

final class SophisticatedMobileSaddleTest {
    @Test void appliesOnlyToBrokenSaddleCheck() {
        ClassNode slot = new ClassNode();
        assertFalse(SophisticatedSaddleGuard.castsSlotToHorse(slot));
        MethodNode method = new MethodNode(Opcodes.ACC_PUBLIC, "mayPlace", "(Lnet/minecraft/world/item/ItemStack;)Z", null, null);
        slot.methods.add(method);
        var source = new VarInsnNode(Opcodes.ALOAD, 0);
        var cast = new TypeInsnNode(Opcodes.CHECKCAST, "net/minecraft/world/entity/animal/equine/AbstractChestedHorse");
        var tag = new FieldInsnNode(Opcodes.GETSTATIC, "net/minecraft/tags/EntityTypeTags", "CAN_EQUIP_SADDLE", "Lnet/minecraft/tags/TagKey;");
        method.instructions.add(source);
        method.instructions.add(cast);
        method.instructions.add(tag);
        assertTrue(SophisticatedSaddleGuard.castsSlotToHorse(slot));
        tag.name = "OTHER_TAG";
        assertFalse(SophisticatedSaddleGuard.castsSlotToHorse(slot));
        tag.name = "CAN_EQUIP_SADDLE";
        source.var = 2;
        assertFalse(SophisticatedSaddleGuard.castsSlotToHorse(slot));
        source.var = 0;
        method.instructions.insertBefore(cast, new FieldInsnNode(Opcodes.GETFIELD, "Slot", "this$0", "LHorse;"));
        assertFalse(SophisticatedSaddleGuard.castsSlotToHorse(slot));
    }
}
