package com.salts_inventory_update.compat.modular.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.compat.modular.RouterRelease;
import java.util.ArrayList;
import java.util.List;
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
        return RouterRelease.IMMUTABLE_PATTERNS ? new ArrayList<>(source) : source;
    }
}
