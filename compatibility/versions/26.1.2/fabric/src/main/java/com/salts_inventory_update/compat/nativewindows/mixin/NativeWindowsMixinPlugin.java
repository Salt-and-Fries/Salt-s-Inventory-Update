package com.salts_inventory_update.compat.nativewindows.mixin;
import java.io.IOException;
import java.util.*;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.*;
import org.spongepowered.asm.service.MixinService;
public final class NativeWindowsMixinPlugin implements IMixinConfigPlugin {
    @Override public boolean shouldApplyMixin(String target,String mixin){
        if (mixin.endsWith(".RegionsBoatMixin"))
            return com.salts_inventory_update.compat.regions.RegionsRelease.affected() && present(target);
        if (mixin.endsWith(".DungeonBackdropMixin"))
            return present("net.aurelj.dungeons_arise.neoforge.DungeonsAriseNeoForge");
        if (mixin.endsWith(".TrinketChiselMixin") && !present("com.supermartijn642.rechiseled.screen.ChiselContainer"))
            return false;
        // The network debit also applies to inventory devices without Curios.
        if (mixin.endsWith(".RefinedEnergyMixin")
                && !present("com.refinedmods.refinedstorage.curios.CuriosPlayerSlotReference")) return false;
        if (mixin.endsWith(".CraftingTweaksButtonMixin")
                && !present("com.breakinblocks.justenoughcraftingtables.menu.StationMenu")
                && !present("com.blakebr0.extendedcrafting.container.BasicTableContainer")) return false;
        if (mixin.endsWith(".CraftingTweaksDimensionsMixin")
                && !present("com.blakebr0.extendedcrafting.container.BasicTableContainer")) return false;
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
    @Override public void preApply(String t,ClassNode n,String m,IMixinInfo i){}
    @Override public void postApply(String t,ClassNode n,String m,IMixinInfo i){}
}
