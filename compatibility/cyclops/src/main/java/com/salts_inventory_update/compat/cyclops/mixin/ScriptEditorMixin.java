package com.salts_inventory_update.compat.cyclops.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeModal;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTextInput;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.cyclops.integratedscripting.client.gui.component.input.WidgetDialog;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** The editor normally flushes unsent changes in onClose. A desktop close
 * removes the native view while its own session still accepts updates. */
@Pseudo
@Mixin(targets = "org.cyclops.integratedscripting.client.gui.container.ContainerScreenTerminalScripting", remap = false)
abstract class ScriptEditorMixin extends AbstractContainerScreen<AbstractContainerMenu>
        implements DesktopNativeModal, DesktopNativeTextInput {
    protected ScriptEditorMixin(AbstractContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Shadow protected abstract void syncDirtyScripts();
    @Shadow(aliases = "pendingScriptRemovalDialog") private @Nullable WidgetDialog pendingDialog;

    @Override public @Nullable DesktopWindowBounds desktopNativeModalBounds() {
        var dialog = pendingDialog;
        return dialog == null ? null : new DesktopWindowBounds(dialog.getX() - leftPos,
                dialog.getY() - topPos, dialog.getWidth(), dialog.getHeight());
    }

    @Override public boolean desktopNativeTextInputFocused() {
        // The rename box belongs to the dialog. The screen forwards keys
        // directly, without giving that EditBox vanilla keyboard focus.
        return pendingDialog != null;
    }

    @Override public void removed() {
        try {
            if (DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu)
                syncDirtyScripts();
        } finally {
            super.removed();
        }
    }
}
