package com.salts_inventory_update.compat.jei.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.salts_inventory_update.compat.jei.FtbQuestJei;
import java.util.List;
import mezz.jei.api.IModPlugin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Let JEI run the publisher's entire plugin lifecycle, including subtype registration. */
@Pseudo
@Mixin(targets = "mezz.jei.fabric.startup.FabricPluginFinder", remap = false)
abstract class FtbQuestJeiMixin {
    @ModifyReturnValue(method = "getModPlugins()Ljava/util/List;", at = @At("RETURN"), require = 0)
    private static List<IModPlugin> salts$discoverQuests(List<IModPlugin> plugins) {
        return FtbQuestJei.discover(plugins);
    }
}
