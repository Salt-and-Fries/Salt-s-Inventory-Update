package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeTextInput;
import com.salts_inventory_update.compat.nativewindows.OccultStorageWindow;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The original screen anchors its search and listing *above* topPos, by the configured row count. */
@Pseudo
@Mixin(targets = "com.klikli_dev.occultism.client.gui.storage.StorageControllerGuiBase", remap = false)
abstract class OccultScreenMixin implements DesktopNativeTextInput {
    @Unique private EditBox siu$search;
    @Shadow(remap = false) protected int rows;

    // Not a child of the screen's focus path. Both releases forward keys and
    // characters to this field themselves, including inventory-bound letters.
    @Override public boolean desktopNativeTextInputFocused() {
        if (siu$search == null) siu$search = OccultStorageWindow.search(this);
        return siu$search.isFocused();
    }

    @Inject(method = {"init", "m_7856_"}, at = @At("RETURN"), remap = false)
    private void siu$measure(CallbackInfo ci) {
        siu$search = null;
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        ((OccultStorageWindow.Target) menu).siu$rows(rows);
    }
}
