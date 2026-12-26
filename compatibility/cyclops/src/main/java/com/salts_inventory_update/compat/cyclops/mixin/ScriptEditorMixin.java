package com.salts_inventory_update.compat.cyclops.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** The editor normally flushes unsent changes in onClose. A desktop close
 * removes the native view while its own session still accepts updates. */
@Pseudo
@Mixin(targets = "org.cyclops.integratedscripting.client.gui.container.ContainerScreenTerminalScripting", remap = false)
abstract class ScriptEditorMixin extends AbstractContainerScreen<AbstractContainerMenu> {
    protected ScriptEditorMixin(AbstractContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Shadow protected abstract void syncDirtyScripts();

    @Override public void removed() {
        try {
            if (DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu)
                syncDirtyScripts();
        } finally {
            super.removed();
        }
    }
}
