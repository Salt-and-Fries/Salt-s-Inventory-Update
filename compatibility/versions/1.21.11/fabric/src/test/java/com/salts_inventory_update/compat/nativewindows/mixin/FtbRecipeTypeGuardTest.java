package com.salts_inventory_update.compat.nativewindows.mixin;

import static org.junit.jupiter.api.Assertions.*;
import static org.objectweb.asm.Opcodes.*;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.tree.*;

class FtbRecipeTypeGuardTest {
    private static final String PLUGIN = "dev/ftb/mods/ftbxmodcompat/ftbquests/jei/";
    private static final String MIXIN = "com.salts_inventory_update.compat.nativewindows.mixin.FtbRecipeTypeMixin";
    private static final String TYPE = "Lmezz/jei/api/recipe/types/IRecipeType;";

    private static ClassNode provider(String name, String category, String type) {
        var node = new ClassNode();
        node.name = PLUGIN + name + "RecipeManagerPlugin";
        for (var focus : new String[] {"", "Lmezz/jei/api/recipe/IFocus;"}) {
            var m = new MethodNode(ACC_PUBLIC, "getRecipes", "(" + type + focus + ")Ljava/util/List;", null, null);
            var skip = new LabelNode();
            m.instructions.add(new LabelNode());
            m.instructions.add(new VarInsnNode(ALOAD, 1));
            m.instructions.add(new TypeInsnNode(INSTANCEOF, PLUGIN + category));
            m.instructions.add(new JumpInsnNode(IFEQ, skip));
            m.instructions.add(new VarInsnNode(ALOAD, 0));
            m.instructions.add(new MethodInsnNode(INVOKEVIRTUAL, node.name, "cached", "()Ljava/util/List;", false));
            m.instructions.add(new InsnNode(ARETURN));
            m.instructions.add(skip);
            m.instructions.add(new MethodInsnNode(INVOKESTATIC, "java/util/List", "of", "()Ljava/util/List;", true));
            m.instructions.add(new InsnNode(ARETURN));
            m.maxStack = 1;
            node.methods.add(m);
        }
        return node;
    }

    @Test void usesEachRegisteredRecipeTypeAndPreservesThePublisherBranches() {
        for (var name : new String[] {"Quest", "LootCrate"}) {
            var node = provider(name, name + "Category", TYPE);
            var plugin = new NativeWindowsMixinPlugin();
            var branches = node.methods.stream().map(m -> m.instructions.get(3)).toList();
            plugin.preApply(node.name, node, MIXIN, null);
            for (var method : node.methods) {
                var field = assertInstanceOf(FieldInsnNode.class, method.instructions.get(2));
                assertEquals(GETSTATIC, field.getOpcode());
                assertEquals(PLUGIN + "JEIRecipeTypes", field.owner);
                assertEquals(TYPE, field.desc);
                assertEquals(name.equals("Quest") ? "QUEST" : "LOOT_CRATE", field.name);
                var predicate = assertInstanceOf(MethodInsnNode.class, method.instructions.get(3));
                assertEquals(INVOKESTATIC, predicate.getOpcode());
                assertEquals("java/util/Objects", predicate.owner);
                assertEquals("equals", predicate.name);
                assertSame(branches.get(node.methods.indexOf(method)), predicate.getNext());
                assertEquals(2, method.maxStack);
            }
            unchanged(node, MIXIN);
        }
    }

    @Test void ignoresOtherVersionsCategoriesAndMixinEntries() {
        unchanged(provider("Quest", "LootCrateCategory", TYPE), MIXIN);
        unchanged(provider("Quest", "QuestCategory", "Lmezz/jei/api/recipe/category/IRecipeCategory;"), MIXIN);
        unchanged(provider("Quest", "QuestCategory", TYPE), "another.ClientMixin");
        unchanged(provider("Unrelated", "QuestCategory", TYPE), MIXIN);
    }

    private static void unchanged(ClassNode node, String mixin) {
        var before = node.methods.stream().map(m -> m.instructions.toArray()).toList();
        new NativeWindowsMixinPlugin().preApply(node.name, node, mixin, null);
        for (int i = 0; i < node.methods.size(); ++i) assertArrayEquals(before.get(i), node.methods.get(i).instructions.toArray());
    }
}
