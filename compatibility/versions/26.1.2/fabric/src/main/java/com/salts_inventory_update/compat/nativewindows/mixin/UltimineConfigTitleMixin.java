package com.salts_inventory_update.compat.nativewindows.mixin;

import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Ultimine 26.1.2.7 sends a missing key to the Library config chooser.
 * Use the key from 26.1.2.8 only when the player's resources need it. */
@Pseudo
@Mixin(targets = "dev.ftb.mods.ftblibrary.client.config.gui.ChooseConfigScreen", remap = false)
public abstract class UltimineConfigTitleMixin {
    @ModifyArg(method = "addWidgets", index = 0, require = 0, at = @At(value = "INVOKE",
        target = "Ldev/ftb/mods/ftblibrary/client/gui/widget/TextField;setText(Lnet/minecraft/network/chat/Component;)Ldev/ftb/mods/ftblibrary/client/gui/widget/TextField;"))
    private Component salts$localizedUltimineConfig(Component title) {
        if (!(title.getContents() instanceof TranslatableContents text)
                || !text.getKey().equals("key.ftbultimine")) return title;
        Language language = Language.getInstance();
        if (language.has(text.getKey()) || !language.has("ftbultimine.config")) return title;
        return Component.translatable("ftbultimine.config").withStyle(title.getStyle());
    }
}
