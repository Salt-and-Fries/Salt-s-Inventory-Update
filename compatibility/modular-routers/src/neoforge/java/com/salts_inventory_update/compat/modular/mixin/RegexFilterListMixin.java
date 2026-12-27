package com.salts_inventory_update.compat.modular.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.compat.modular.RouterRelease;
import java.util.ArrayList;
import java.util.List;
import me.desht.modularrouters.item.smartfilter.RegexFilter;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The editor clears and repopulates its list on the server's reply.
 * Both the empty default and a populated data component belong to the stack. */
@Pseudo
@Mixin(targets = "me.desht.modularrouters.client.gui.filter.RegexFilterScreen", remap = false)
abstract class RegexFilterListMixin {
    @Shadow @Final private List<String> regexList;

    // Enter in the publisher's edit box bypasses the Add button.
    @Inject(method = "addRegex", at = @At("HEAD"), cancellable = true)
    private void siu$limitKeyboardAdd(CallbackInfo ci) {
        if (RouterRelease.COMPONENT_FILTERS && regexList.size() >= RegexFilter.MAX_SIZE) ci.cancel();
    }

    @ModifyExpressionValue(method = "<init>", at = @At(value = "INVOKE", target =
            "Lme/desht/modularrouters/item/smartfilter/RegexFilter;getRegexList(Lnet/minecraft/world/item/ItemStack;)Ljava/util/List;"),
            require = 0)
    private static List<String> siu$editorList(List<String> source) {
        return RouterRelease.COMPONENT_FILTERS ? new ArrayList<>(source) : source;
    }
}
