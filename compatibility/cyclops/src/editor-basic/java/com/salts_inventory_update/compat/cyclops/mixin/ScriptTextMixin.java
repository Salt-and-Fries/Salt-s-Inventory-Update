package com.salts_inventory_update.compat.cyclops.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.cyclops.integratedscripting.client.gui.component.input.WidgetTextArea;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Basic editors try the inherited one-line EditBox before their own script
 * helper. The former accepts text into an unused buffer. Leave all editing
 * to the multiline helper as in the publisher's newer scripting releases. */
@Pseudo
@Mixin(targets = "org.cyclops.integratedscripting.client.gui.container.ContainerScreenTerminalScripting", remap = false)
abstract class ScriptTextMixin extends AbstractContainerScreen<AbstractContainerMenu> {
    @Shadow private WidgetTextArea textArea;

    protected ScriptTextMixin(AbstractContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Inject(method = {"init", "m_7856_", "onActiveScriptSelected"}, at = @At("TAIL"))
    private void siu$scriptInput(CallbackInfo ci) {
        if (DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu)
            textArea.setEditable(false);
    }
}
