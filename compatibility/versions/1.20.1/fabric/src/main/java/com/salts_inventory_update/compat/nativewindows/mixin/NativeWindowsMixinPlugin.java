package com.salts_inventory_update.compat.nativewindows.mixin;
import java.io.IOException;
import java.util.*;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.*;
import org.spongepowered.asm.service.MixinService;
public final class NativeWindowsMixinPlugin implements IMixinConfigPlugin {
    private static final String WRITER = "net.caffeinemc.mods.sodium.api.vertex.buffer.VertexBufferWriter";
    private static final String PUSH = "(Lorg/lwjgl/system/MemoryStack;JILnet/caffeinemc/mods/sodium/api/vertex/format/VertexFormatDescription;)V";

    @Override public boolean shouldApplyMixin(String target,String mixin){
        if (mixin.endsWith(".FluidSourcelinkArrowMixin")) {
            try {
                var classes = MixinService.getService().getBytecodeProvider();
                var owner = classes.getClassNode("alexthw.starbunclemania.jei.FluidLinkRecipeCategory");
                if (!present(target) || !present("mezz.jei.api.helpers.IGuiHelper")) return false;
                for (var method : owner.methods) {
                    if (!method.name.equals("<clinit>")) continue;
                    for (var op : method.instructions) {
                        if (op instanceof org.objectweb.asm.tree.LdcInsnNode value
                                && "textures/jei/gui/gui_vanilla.png".equals(value.cst)) return true;
                    }
                }
                return false;
            } catch (ClassNotFoundException | IOException absent) { return false; }
        }
        if (mixin.endsWith(".ModelFixMenuMixin")) {
            var loader = net.fabricmc.loader.api.FabricLoader.getInstance();
            return loader.isModLoaded("modmenu") && loader.isModLoaded("yet_another_config_lib_v3")
                    && !loader.isModLoaded("yet-another-config-lib") && loader.getModContainer("modelfix")
                    .map(mod -> mod.getMetadata().getVersion().getFriendlyString().equals("1.15")).orElse(false);
        }
        if (mixin.endsWith(".IrisPackListMixin")) {
            var loader = net.fabricmc.loader.api.FabricLoader.getInstance();
            return loader.getModContainer("iris_search")
                    .map(mod -> mod.getMetadata().getVersion().getFriendlyString().equals("1.9.0-fabric"))
                    .orElse(false) && loader.getModContainer("iris")
                    .map(mod -> mod.getMetadata().getVersion().getFriendlyString().equals("1.7.6+mc1.20.1"))
                    .orElse(false) && present(target);
        }
        if (mixin.endsWith(".MemorySettingsReloadMixin")) {
            return net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer("memorysettings")
                    .map(mod -> mod.getMetadata().getVersion().getFriendlyString().equals("1.20.1-6.0"))
                    .orElse(false);
        }
        if (mixin.endsWith(".SculkMenuMixin") || mixin.endsWith(".SculkTransmitterMixin"))
            return com.salts_inventory_update.compat.nativewindows.TransmitterRelease.affected()
                    && present("com.kyanite.deeperdarker.content.items.SculkTransmitterItem");
        if (mixin.endsWith(".TrinketChiselMixin") && !present("com.supermartijn642.rechiseled.screen.ChiselContainer")
                && !present("de.mari_023.ae2wtlib.trinket.TrinketLocator"))
            return false;
        if (mixin.endsWith(".SmartFilterDraftMixin")) {
            // Match the old cached getter on either loader. Skip versions already using parseRaw.
            try {
                var item = MixinService.getService().getBytecodeProvider().getClassNode(target);
                for (var method : item.methods) {
                    if (!method.name.equals("getFilter")) continue;
                    for (var instruction : method.instructions) {
                        if (instruction instanceof org.objectweb.asm.tree.MethodInsnNode call
                                && call.owner.equals("dev/ftb/mods/ftbfiltersystem/util/FilterParser")
                                && call.name.equals("parse")
                                && call.desc.equals("(Ljava/lang/String;)Ldev/ftb/mods/ftbfiltersystem/api/filter/SmartFilter;"))
                            return true;
                    }
                }
                return false;
            } catch (ClassNotFoundException | IOException absent) { return false; }
        }
        if (mixin.endsWith(".AccessoriesVertexConsumerMixin")) {
            return present(target) && present("io.wispforest.accessories.fabric.client.AccessoriesClientFabric")
                && !present(WRITER);
        }
        if (mixin.endsWith(".CraftingTweaksMatrixMixin")) {
            try { MixinService.getService().getBytecodeProvider().getClassNode("appeng.menu.me.items.CraftingTermMenu"); }
            catch (ClassNotFoundException | IOException absent) { return false; }
        }
        if (mixin.endsWith(".CraftingTweaksRecipeMixin")) {
            try { MixinService.getService().getBytecodeProvider().getClassNode("net.blay09.mods.craftingtweaks.CraftingTweaksProviderManager"); }
            catch (ClassNotFoundException | IOException absent) { return false; }
        }
        if (mixin.endsWith(".CraftingTweaksButtonMixin")
                && !present("com.breakinblocks.justenoughcraftingtables.menu.StationMenu")
                && !present("com.blakebr0.extendedcrafting.container.BasicTableContainer")) return false;
        if (mixin.contains(".draconic.")) {
            try { MixinService.getService().getBytecodeProvider().getClassNode("com.brandon3055.draconicevolution.init.DEContent"); }
            catch (ClassNotFoundException | IOException absent) { return false; }
        }
        if(mixin.endsWith(".LibzPageScissorMixin") || mixin.endsWith(".LibzPageBackgroundMixin")){
            for(String owner:List.of("net.libz.LibzClient","net.nutritionz.screen.NutritionScreen")) {
                try{MixinService.getService().getBytecodeProvider().getClassNode(owner);return true;}
                catch(ClassNotFoundException|IOException absent){ }
            }
            return false;
        }
        if(mixin.endsWith(".GeckoLibStackSyncMixin")){
            try{return MixinService.getService().getBytecodeProvider()
                .getClassNode("software.bernie.geckolib.mixins.fabric.AbstractContainerMenuMixin")
                .methods.stream().anyMatch(method->method.name.equals("geckolib$xnorGeckolibStackIds"));}
            catch(ClassNotFoundException|IOException absent){return false;}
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
    @Override public void postApply(String target,ClassNode node,String mixin,IMixinInfo info) {
        if (!mixin.endsWith(".AccessoriesVertexConsumerMixin")) return;
        // Fabric beta49 ships an optional Sodium adapter but its mixin JSON omits
        // AccessoriesFabricMixinPlugin. Without Sodium the JVM cannot define the
        // consumer at all. Keep every vanilla VertexConsumer method intact.
        String writer = WRITER.replace('.', '/');
        if (node.interfaces.contains(writer) && node.methods.removeIf(m -> m.name.equals("push") && m.desc.equals(PUSH))) {
            node.interfaces.remove(writer);
        }
    }
}
