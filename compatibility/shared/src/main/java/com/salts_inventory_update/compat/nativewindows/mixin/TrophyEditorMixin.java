package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.TrophyPreview;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Only the two editor generations which mutate a live preview and offer a separate Cancel action. */
@Pseudo
@Mixin(targets = "cy.jdkdigital.trophymanager.client.gui.TrophyScreen", remap = false)
abstract class TrophyEditorMixin extends Screen {
    @Unique private TrophyPreview siu$subject;

    protected TrophyEditorMixin(Component title) { super(title); }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void siu$preview(CallbackInfo callback) {
        siu$subject = TrophyPreview.subject(this);
        if (siu$subject != null) siu$subject.siu$beginTrophyPreview();
    }

    @Inject(method = "save", at = @At(value = "INVOKE", target =
            "Lcy/jdkdigital/trophymanager/client/gui/TrophyScreen;close()V"))
    private static void siu$sent(@Coerce Object editor, CallbackInfo callback) {
        TrophyPreview.subject(editor).siu$finishTrophyPreview(true);
    }

    @Override public void removed() {
        if (siu$subject != null) siu$subject.siu$finishTrophyPreview(false);
        super.removed();
    }
}
