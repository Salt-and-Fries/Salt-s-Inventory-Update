package com.salts_inventory_update.compat.nativewindows.mixin;
import java.io.IOException;
import java.util.*;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;
import org.spongepowered.asm.mixin.extensibility.*;
import org.spongepowered.asm.service.MixinService;
public final class NativeWindowsMixinPlugin implements IMixinConfigPlugin {
    private static final String FTB = "dev/ftb/mods/ftbxmodcompat/ftbquests/jei/";
    private static final String TYPE = "Lmezz/jei/api/recipe/types/IRecipeType;";

    @Override public boolean shouldApplyMixin(String target,String mixin){
        if (mixin.endsWith(".EnchantmentTooltipMixin") || mixin.endsWith(".EnchantmentHoverMixin"))
            return usesContainerHover(inspect("net.darkhax.enchdesc.common.impl.EnchantmentDescriptionsMod"));
        if (mixin.endsWith(".FtbQuestClickMixin"))
            return present("mezz.jei.api.gui.inputs.IJeiUserInput") && present(target);
        if (mixin.endsWith(".FtbRecipeTypeMixin")) {
            if (!present("mezz.jei.api.recipe.types.IRecipeType") || !present(target)) return false;
            var types = inspect("dev.ftb.mods.ftbxmodcompat.ftbquests.jei.JEIRecipeTypes");
            String field = target.endsWith(".QuestRecipeManagerPlugin") ? "QUEST" : "LOOT_CRATE";
            return types != null && types.fields.stream().anyMatch(f -> f.name.equals(field) && f.desc.equals(TYPE)
                    && (f.access & (Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC)) == (Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC));
        }
        if (mixin.endsWith(".ShrinkScaleMixin"))
            return present("net.gigabit101.shrink.network.packets.PacketShrinkUpdate")
                    && present("dev.architectury.networking.NetworkManager") && localScaleOnly(inspect(target));
        if (mixin.endsWith(".TrinketChiselMixin") && !present("com.supermartijn642.rechiseled.screen.ChiselContainer"))
            return false;
        return present(target);
    }

    // Both affected files report a placeholder version. Their button handler calls
    // only Minecraft.getInstance and hasShiftDown, then writes SCALE. A fixed build
    // that sends or delegates the update must keep sole ownership of that click.
    private static boolean localScaleOnly(ClassNode screen) {
        if (screen == null) return false;
        for (var method : screen.methods) {
            if (!method.name.equals("onButtonPress") || !method.desc.equals("(Z)V")) continue;
            boolean writesScale = false;
            String client = null;
            boolean checkedShift = false;
            for (var instruction : method.instructions) {
                if (instruction.getOpcode() == Opcodes.INVOKEDYNAMIC) return false;
                if (instruction instanceof MethodInsnNode call) {
                    if (call.getOpcode() == Opcodes.INVOKESTATIC && call.desc.equals("()L" + call.owner + ";"))
                        client = call.owner;
                    else if (call.owner.equals(client) && call.desc.equals("()Z")) checkedShift = true;
                    else return false;
                }
                if (instruction instanceof FieldInsnNode field && field.getOpcode() == Opcodes.PUTFIELD
                        && field.name.equals("SCALE") && field.desc.equals("D")) writesScale = true;
            }
            return writesScale && checkedShift;
        }
        return false;
    }

    static boolean usesContainerHover(ClassNode provider) {
        if (provider == null) return false;
        for (var method : provider.methods) {
            if (!method.name.equals("getHoveredStack") || (method.access & Opcodes.ACC_STATIC) == 0
                    || !method.desc.startsWith("()L")) continue;
            for (var instruction : method.instructions) {
                if (instruction instanceof MethodInsnNode call && call.getOpcode() == Opcodes.INVOKEINTERFACE
                        && call.owner.equals("net/darkhax/enchdesc/common/mixin/patch/AccessorAbstractContainerScreen")
                        && call.name.equals("enchdesc$hoveredSlot")) return true;
            }
        }
        return false;
    }

    private static boolean present(String target) {
        return inspect(target) != null;
    }
    private static ClassNode inspect(String target) {
        try { return MixinService.getService().getBytecodeProvider().getClassNode(target); }
        catch (ClassNotFoundException | IOException absent) { return null; }
    }
    @Override public void onLoad(String name){}
    @Override public String getRefMapperConfig(){return null;}
    @Override public void acceptTargets(Set<String> mine,Set<String> others){}
    @Override public List<String> getMixins(){return null;}
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {
        if (!mixin.endsWith(".FtbRecipeTypeMixin")) return;
        switch (node.name) {
            case FTB + "QuestRecipeManagerPlugin" -> repairTypeGuard(node, "QuestCategory", "QUEST");
            case FTB + "LootCrateRecipeManagerPlugin" -> repairTypeGuard(node, "LootCrateCategory", "LOOT_CRATE");
        }
    }

    // XMod 21.11.0 tests the incoming IRecipeType against a UI category in both
    // overloads. Replace only that leading predicate. JEI types and filters, the
    // publisher's cache and the negative branch all stay under publisher control.
    private static void repairTypeGuard(ClassNode node, String category, String field) {
        for (var method : node.methods) {
            if (!method.name.equals("getRecipes") || (method.access & Opcodes.ACC_STATIC) != 0
                    || !(method.desc.equals("(" + TYPE + ")Ljava/util/List;")
                    || method.desc.equals("(" + TYPE + "Lmezz/jei/api/recipe/IFocus;)Ljava/util/List;"))) continue;
            var first = method.instructions.getFirst();
            while (first != null && first.getOpcode() < 0) first = first.getNext();
            if (!(first instanceof VarInsnNode input) || input.getOpcode() != Opcodes.ALOAD || input.var != 1
                    || !(input.getNext() instanceof TypeInsnNode test) || test.getOpcode() != Opcodes.INSTANCEOF
                    || !test.desc.equals(FTB + category) || test.getNext() == null
                    || test.getNext().getOpcode() != Opcodes.IFEQ) continue;
            method.instructions.insertBefore(test, new FieldInsnNode(Opcodes.GETSTATIC, FTB + "JEIRecipeTypes", field, TYPE));
            method.instructions.set(test, new MethodInsnNode(Opcodes.INVOKESTATIC, "java/util/Objects", "equals",
                    "(Ljava/lang/Object;Ljava/lang/Object;)Z", false));
            method.maxStack = Math.max(method.maxStack, 2);
        }
    }
    @Override public void postApply(String t,ClassNode n,String m,IMixinInfo i){}
}
