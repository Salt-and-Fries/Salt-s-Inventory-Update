package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Forge normally saves the form in Screen.onClose. Closing a single desktop window
 * calls removed instead. Submit edits on input, as the newer publisher build does. */
@Pseudo
@Mixin(targets = "com.github.minecraftschurlimods.arsmagicalegacy.client.gui.inscriptiontable.InscriptionTableScreen",
        remap = false)
abstract class MagicaInscriptionMixin {
    @Shadow private EditBox nameBar;
    @Shadow private void sync() { throw new AssertionError(); }

    @Inject(method = {"init", "m_7856_"}, at = @At("RETURN"), require = 1)
    private void siu$listenForName(CallbackInfo ci) {
        // The upstream responder belongs to searchBar. nameBar has none in 1.5.0.
        nameBar.setResponder(value -> siu$saveInscription());
    }

    @Inject(method = {"mouseReleased", "m_6348_"}, at = @At(value = "INVOKE", target =
        "Lcom/github/minecraftschurlimods/arsmagicalegacy/client/gui/inscriptiontable/InscriptionTableScreen;" +
        "setDragged(Lcom/github/minecraftschurlimods/arsmagicalegacy/client/gui/inscriptiontable/SpellPartDraggable;)V"),
        require = 1)
    private void siu$dropped(CallbackInfoReturnable<Boolean> ci) {
        siu$saveInscription();
    }

    @Unique private void siu$saveInscription() {
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        if (DesktopClientApi.currentNativeMenu() == menu
                && DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu) sync();
    }
}
