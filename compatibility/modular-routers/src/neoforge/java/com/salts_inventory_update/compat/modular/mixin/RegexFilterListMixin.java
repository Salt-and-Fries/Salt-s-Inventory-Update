package com.salts_inventory_update.compat.modular.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.ArrayList;
import java.util.List;
import net.neoforged.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** The editor clears and repopulates its list on the server's reply.
 * Both the empty default and a populated data component belong to the stack. */
@Pseudo
@Mixin(targets = "me.desht.modularrouters.client.gui.filter.RegexFilterScreen", remap = false)
abstract class RegexFilterListMixin {
    @ModifyExpressionValue(method = "<init>", at = @At(value = "INVOKE", target =
            "Lme/desht/modularrouters/item/smartfilter/RegexFilter;getRegexList(Lnet/minecraft/world/item/ItemStack;)Ljava/util/List;"),
            require = 0)
    private static List<String> siu$editorList(List<String> source) {
        var version = ModList.get().getModContainerById("modularrouters").orElseThrow().getModInfo().getVersion().toString();
        return switch (version) {
            case "13.2.7", "26.1.2.2", "26.2.0.1" -> new ArrayList<>(source);
            default -> source;
        };
    }
}
