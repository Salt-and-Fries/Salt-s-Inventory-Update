package com.salts_inventory_update.compat.mekanism.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import mekanism.client.gui.GuiMekanism;
import mekanism.client.gui.element.text.GuiTextField;
import mekanism.common.config.MekanismConfig;
import mekanism.common.inventory.container.QIOItemViewerContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "mekanism.client.gui.qio.GuiQIOItemViewer", remap = false)
abstract class QioScreenMixin extends GuiMekanism<QIOItemViewerContainer> {
    @Shadow(remap = false) private GuiTextField searchField;

    protected QioScreenMixin(QIOItemViewerContainer menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Unique private boolean siu$hosted() {
        return DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu;
    }

    @Override protected void addSlots() {
        // The dashboard body has only player slots. The crafting panels render
        // their own virtual cells. Never paint stale player rows over an expanded grid.
        if (!siu$hosted()) super.addSlots();
    }

    @Inject(method = "recreateViewer", at = @At("HEAD"), cancellable = true)
    private void siu$resize(CallbackInfo callback) {
        if (!siu$hosted()) return;
        // A standalone viewer replaces both Minecraft.screen and player.containerMenu.
        // Preserve the desktop's session, grid cache and active crafting panels instead.
        String query = searchField.getText();
        int labelInset = imageHeight - inventoryLabelY;
        imageWidth = 34 + MekanismConfig.client.qioItemViewerSlotsX.get() * 18;
        imageHeight = QIOItemViewerContainer.SLOTS_START_Y + MekanismConfig.client.qioItemViewerSlotsY.get() * 18 + 96;
        inventoryLabelY = imageHeight - labelInset;
        rebuildWidgets();
        // Like recreateViewer, carry the user's query over to the replacement field.
        // A retained menu can still be filtered even when its new widget looks empty.
        if (!query.equals(searchField.getText())) searchField.setText(query);
        callback.cancel();
    }
}
