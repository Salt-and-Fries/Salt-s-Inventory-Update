package com.salts_inventory_update.compat.sophisticated;

import java.io.IOException;
import net.neoforged.fml.jarcontents.JarContents;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

/** Inspect the original mixin before its anonymous slot is relocated by Mixin. */
public final class SophisticatedSaddleGuard {
    private static final String SLOT = "net/p3pp3rf1y/sophisticatedstorageinmotion/mixin/MixinAbstractChestedHorse$2.class";

    private SophisticatedSaddleGuard() {}

    public static boolean needed(JarContents contents) {
        if (!contents.containsFile(SLOT)) return false;
        try (var in = contents.openFile(SLOT)) {
            ClassNode slot = new ClassNode();
            new ClassReader(in).accept(slot, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
            return castsSlotToHorse(slot);
        } catch (IOException failure) {
            throw new IllegalStateException("Cannot inspect In Motion saddle equipment slot", failure);
        }
    }

    static boolean castsSlotToHorse(ClassNode slot) {
        for (var method : slot.methods) {
            if (!"mayPlace".equals(method.name) || !"(Lnet/minecraft/world/item/ItemStack;)Z".equals(method.desc)) continue;
            for (var op : method.instructions) {
                if (op instanceof TypeInsnNode cast && op.getOpcode() == Opcodes.CHECKCAST
                        && "net/minecraft/world/entity/animal/equine/AbstractChestedHorse".equals(cast.desc)
                        && op.getPrevious() instanceof VarInsnNode source && source.getOpcode() == Opcodes.ALOAD && source.var == 0
                        && op.getNext() instanceof FieldInsnNode tag && tag.getOpcode() == Opcodes.GETSTATIC
                        && "net/minecraft/tags/EntityTypeTags".equals(tag.owner) && "CAN_EQUIP_SADDLE".equals(tag.name)) {
                    return true;
                }
            }
        }
        return false;
    }
}
