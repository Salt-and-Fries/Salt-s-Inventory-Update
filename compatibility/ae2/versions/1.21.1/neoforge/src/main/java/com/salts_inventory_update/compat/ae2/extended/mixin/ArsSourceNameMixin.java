package com.salts_inventory_update.compat.ae2.extended.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Ars Nouveau 5 renamed the category, while Ars Énergistique 2 still uses the older key. */
@Pseudo
@Mixin(targets = "gripe._90.arseng.client.SourceRenderer", remap = false)
public abstract class ArsSourceNameMixin {
    @ModifyReturnValue(method = "getDisplayName(Lgripe/_90/arseng/me/key/SourceKey;)Lnet/minecraft/network/chat/Component;",
            at = @At("RETURN"))
    private Component siu$sourceName(Component name) {
        if (name.getContents() instanceof TranslatableContents text && text.getKey().equals("ars_nouveau.category.source")) {
            var language = Language.getInstance();
            if (!language.has(text.getKey()) && language.has("ars_nouveau.section.source")) {
                return Component.translatable("ars_nouveau.section.source").withStyle(name.getStyle());
            }
        }
        return name;
    }
}
