package com.salts_inventory_update.compat.nativewindows.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "com.darkere.crashutils.Screens.PlayerInvScreen", remap = false)
abstract class CrashInventoryLabels extends AbstractContainerScreen<AbstractContainerMenu> {
    protected CrashInventoryLabels(AbstractContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int x, int y) {
        // The two inventories start at (25,-13) and (25,105). The 10.x
        // screen puts both labels 12 pixels above the first row.
        String owner = ((CrashInventoryOwner) menu).salts$otherPlayerName();
        graphics.drawString(font, font.plainSubstrByWidth(owner, 160), 25, -25, 0x404040, false);
        graphics.drawString(font, playerInventoryTitle, 25, 93, 0x404040, false);
    }
}
