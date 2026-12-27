package com.salts_inventory_update.compat.nativewindows.mixin;
import java.io.IOException;
import java.util.*;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.spongepowered.asm.mixin.extensibility.*;
import org.spongepowered.asm.service.MixinService;
public final class NativeWindowsMixinPlugin implements IMixinConfigPlugin {
    private static final String PATCH = "net/minecraft/core/component/DataComponentPatch";
    private static final String PARAMETER = "(Lnet/minecraft/core/component/DataComponentType;)";

    @Override public boolean shouldApplyMixin(String target,String mixin){
        if (mixin.endsWith(".ForbiddenBoatNamesMixin"))
            return present("com.stal111.forbidden_arcanus.ForbiddenArcanus");
        if (mixin.endsWith(".BatPatchGuardMixin")) {
            if (!present(target)) return false;
            try {
                var patch = MixinService.getService().getBytecodeProvider().getClassNode(PATCH.replace('/', '.'));
                return patch.methods.stream().anyMatch(method -> method.name.equals("isPatched")
                        && method.desc.equals(PARAMETER + "Z")
                        && (method.access & (Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC)) == Opcodes.ACC_PUBLIC);
            } catch (ClassNotFoundException | IOException absent) { return false; }
        }
        if (mixin.endsWith(".TrinketChiselMixin") && !present("com.supermartijn642.rechiseled.screen.ChiselContainer"))
            return false;
        if (mixin.endsWith(".CraftingTweaksButtonMixin") && !present(
                "com.breakinblocks.justenoughcraftingtables.menu.StationMenu")) return false;
        if (mixin.contains(".LibzPage")) {
            for (String owner : List.of("net.libz.LibzClient", "net.nutritionz.screen.NutritionScreen")) {
                try { MixinService.getService().getBytecodeProvider().getClassNode(owner); return true; }
                catch (ClassNotFoundException | IOException absent) { }
            }
            return false;
        }
        return present(target);
    }
    private static boolean present(String target) {
        try { MixinService.getService().getBytecodeProvider().getClassNode(target); return true; }
        catch (ClassNotFoundException | IOException absent) { return false; }
    }
    @Override public void onLoad(String name){}
    @Override public String getRefMapperConfig(){return null;}
    @Override public void acceptTargets(Set<String> mine,Set<String> others){}
    @Override public List<String> getMixins(){return null;}
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {
        if (!mixin.endsWith(".BatPatchGuardMixin") ||
                !node.name.equals("dev/latvian/mods/betteradvancedtooltips/BATClientEventHandler")) return;
        for (var method : node.methods) {
            if (!method.name.equals("onItemTooltip") || (method.access & Opcodes.ACC_STATIC) == 0 ||
                    !method.desc.equals("(Lnet/neoforged/neoforge/event/entity/player/ItemTooltipEvent;)V")) continue;
            // BAT 2603.1.1-build.13 reads known patch values first, then loops over the
            // prototype. NeoForge's getPatch throws for absent entries and returns null
            // for removals. Only the latter loop wants membership, including removals.
            boolean prototype = false;
            MethodInsnNode predicate = null;
            int reads = 0;
            for (var instruction : method.instructions) {
                if (!(instruction instanceof MethodInsnNode call) || call.getOpcode() != Opcodes.INVOKEVIRTUAL) continue;
                if (call.owner.equals("net/minecraft/world/item/ItemStack") && call.name.equals("getPrototype")
                        && call.desc.equals("()Lnet/minecraft/core/component/DataComponentMap;")) prototype = true;
                if (call.owner.equals(PATCH) && call.name.equals("isPatched")) return;
                if (!call.owner.equals(PATCH) || !call.name.equals("getPatch")
                        || !call.desc.equals(PARAMETER + "Ljava/lang/Object;")) continue;
                if (++reads == 1 && (prototype || call.getNext() == null
                        || call.getNext().getOpcode() != Opcodes.ASTORE)) return;
                if (reads == 2 && prototype) predicate = call;
            }
            if (reads != 2 || predicate == null || !(predicate.getNext() instanceof JumpInsnNode branch)
                    || branch.getOpcode() != Opcodes.IFNONNULL) return;
            predicate.name = "isPatched";
            predicate.desc = PARAMETER + "Z";
            branch.setOpcode(Opcodes.IFNE);
        }
    }
    @Override public void postApply(String t,ClassNode n,String m,IMixinInfo i){}
}
