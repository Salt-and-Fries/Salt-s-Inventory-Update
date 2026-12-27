package com.salts_inventory_update.compat.nativewindows.mixin;
import java.io.IOException;
import java.util.*;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.*;
import org.spongepowered.asm.service.MixinService;
public final class NativeWindowsMixinPlugin implements IMixinConfigPlugin {
    @Override public boolean shouldApplyMixin(String target,String mixin){
        if (mixin.endsWith(".SculkMenuMixin") || mixin.endsWith(".SculkTransmitterMixin") || mixin.endsWith(".SculkFlagMixin"))
            return com.salts_inventory_update.compat.nativewindows.TransmitterRelease.affected()
                    && present("com.kyanite.deeperdarker.content.items.SculkTransmitterItem")
                    && (!mixin.endsWith(".SculkFlagMixin") || present("com.kyanite.deeperdarker.content.DDDataAttachments"));
        if (mixin.endsWith(".TrinketChiselMixin") && !present("com.supermartijn642.rechiseled.screen.ChiselContainer"))
            return false;
        if (mixin.endsWith(".CraftingTweaksMatrixMixin")) {
            try { MixinService.getService().getBytecodeProvider().getClassNode("appeng.menu.me.items.CraftingTermMenu"); }
            catch (ClassNotFoundException | IOException absent) { return false; }
        }
        if (mixin.endsWith(".CraftingTweaksButtonMixin")
                && !present("com.breakinblocks.justenoughcraftingtables.menu.StationMenu")
                && !present("com.blakebr0.extendedcrafting.container.BasicTableContainer")) return false;
        if (mixin.contains(".draconic.")) {
            try { MixinService.getService().getBytecodeProvider().getClassNode("com.brandon3055.draconicevolution.init.DEContent"); }
            catch (ClassNotFoundException | IOException absent) { return false; }
        }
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
    @Override public void preApply(String t,ClassNode n,String m,IMixinInfo i){}
    @Override public void postApply(String t,ClassNode n,String m,IMixinInfo i){}
}
